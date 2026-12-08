// Builds the project report PDF: docs/report/Project_Report_MT2026006.pdf
// Usage (from the project root):  node docs/report/build-report.mjs
// Inputs: report.html (text), assets/ (diagrams, screenshots), db/*.sql (Appendix A),
//         docs/db-design/template.html (the class diagram SVG, shared with the DB design PDF),
//         pages.json (page numbers printed in the index; check them after layout changes).
import { readFileSync, writeFileSync, existsSync } from 'node:fs';
import { execFileSync } from 'node:child_process';
import { mkdtempSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { join, dirname, resolve } from 'node:path';
import { fileURLToPath, pathToFileURL } from 'node:url';

const here = dirname(fileURLToPath(import.meta.url));
const root = resolve(here, '..', '..');
const escape = (s) => s.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;');
const sql = (name) => escape(readFileSync(join(root, 'db', name), 'utf8').replace(/\r\n/g, '\n').trimEnd());

const dbTemplate = readFileSync(join(root, 'docs', 'db-design', 'template.html'), 'utf8');
const svgStart = dbTemplate.indexOf('<svg class="diagram"');
const svgEnd = dbTemplate.indexOf('</svg>', svgStart) + '</svg>'.length;
if (svgStart < 0) throw new Error('class diagram SVG not found in docs/db-design/template.html');
const classDiagram = dbTemplate.slice(svgStart, svgEnd).replace('class="diagram"', 'class="diagram" style="width:100%; max-height:150mm"');

const pages = JSON.parse(readFileSync(join(here, 'pages.json'), 'utf8'));
let html = readFileSync(join(here, 'report.html'), 'utf8')
  .replace('{{DATE}}', new Date().toLocaleDateString('en-GB', { month: 'long', year: 'numeric' }))
  .replace('{{CLASS_DIAGRAM}}', () => classDiagram)
  .replace('{{CREATE_SQL}}', () => sql('create_tables.sql'))
  .replace('{{ALTER_SQL}}', () => sql('alter_tables.sql'))
  .replace('{{INSERT_SQL}}', () => sql('insert_data.sql'));
html = html.replace(/\{\{([PFT][0-9A-Z]+)\}\}/g, (_, key) => String(pages[key] ?? '?'));

// The HTML is written next to report.html so the relative assets/ paths resolve.
const built = join(here, '.report-build.html');
writeFileSync(built, html);

const chrome = [process.env.CHROME_PATH,
  'C:/Program Files/Google/Chrome/Application/chrome.exe',
  'C:/Program Files (x86)/Microsoft/Edge/Application/msedge.exe',
  '/Applications/Google Chrome.app/Contents/MacOS/Google Chrome',
  '/usr/bin/google-chrome'].filter(Boolean).find((p) => existsSync(p));
if (!chrome) throw new Error('Chrome not found; set CHROME_PATH');

const out = join(here, 'Project_Report_MT2026006.pdf');
execFileSync(chrome, ['--headless=new', '--disable-gpu', '--no-pdf-header-footer',
  `--user-data-dir=${mkdtempSync(join(tmpdir(), 'report-'))}`,
  `--print-to-pdf=${out}`, pathToFileURL(built).href], { stdio: 'ignore' });
console.log('Wrote', out);
