// Builds the Database Design PDF from template.html and the real SQL scripts in db/.
// Usage (from the project root):  node docs/db-design/build.mjs
// Needs Node 18+ and Google Chrome (or set CHROME_PATH). Output: docs/db-design/DB_Design_MT2026006.pdf
import { readFileSync, writeFileSync, mkdtempSync, existsSync } from 'node:fs';
import { execFileSync } from 'node:child_process';
import { tmpdir } from 'node:os';
import { join, dirname, resolve } from 'node:path';
import { fileURLToPath, pathToFileURL } from 'node:url';

const here = dirname(fileURLToPath(import.meta.url));
const root = resolve(here, '..', '..');
const escape = (s) => s.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;');
const sql = (name) => escape(readFileSync(join(root, 'db', name), 'utf8').replace(/\r\n/g, '\n').trimEnd());

const html = readFileSync(join(here, 'template.html'), 'utf8')
  .replace('{{DATE}}', new Date().toLocaleDateString('en-GB', { day: 'numeric', month: 'long', year: 'numeric' }))
  .replace('{{CREATE_SQL}}', () => sql('create_tables.sql'))
  .replace('{{ALTER_SQL}}', () => sql('alter_tables.sql'))
  .replace('{{INSERT_SQL}}', () => sql('insert_data.sql'));

const work = mkdtempSync(join(tmpdir(), 'dbdesign-'));
const htmlFile = join(work, 'DB_Design.html');
writeFileSync(htmlFile, html);

const candidates = [
  process.env.CHROME_PATH,
  'C:/Program Files/Google/Chrome/Application/chrome.exe',
  'C:/Program Files (x86)/Microsoft/Edge/Application/msedge.exe',
  '/Applications/Google Chrome.app/Contents/MacOS/Google Chrome',
  '/usr/bin/google-chrome',
].filter(Boolean);
const chrome = candidates.find((p) => existsSync(p));
if (!chrome) throw new Error('Chrome not found; set CHROME_PATH');

const out = join(here, 'DB_Design_MT2026006.pdf');
execFileSync(chrome, [
  '--headless=new', '--disable-gpu', '--no-pdf-header-footer',
  `--user-data-dir=${join(work, 'profile')}`,
  `--print-to-pdf=${out}`, pathToFileURL(htmlFile).href,
], { stdio: 'inherit' });
console.log('Wrote', out, '(HTML preview:', htmlFile + ')');
