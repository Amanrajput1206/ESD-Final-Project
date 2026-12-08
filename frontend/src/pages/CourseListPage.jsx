import { useEffect, useMemo, useState } from 'react';
import { Link, useLocation } from 'react-router-dom';
import { courseApi, parseApiError } from '../api/client.js';
import { useAuth } from '../auth/AuthContext.jsx';

const DAY_SHORT = {
  MONDAY: 'Mon', TUESDAY: 'Tue', WEDNESDAY: 'Wed', THURSDAY: 'Thu',
  FRIDAY: 'Fri', SATURDAY: 'Sat', SUNDAY: 'Sun',
};

export default function CourseListPage() {
  const { isAdmin } = useAuth();
  const location = useLocation();
  const created = location.state?.created;

  const [courses, setCourses] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [query, setQuery] = useState('');

  useEffect(() => {
    courseApi.list()
      .then(setCourses)
      .catch((e) => setError(parseApiError(e).message))
      .finally(() => setLoading(false));
  }, []);

  const filtered = useMemo(() => {
    const q = query.trim().toLowerCase();
    if (!q) return courses;
    return courses.filter((c) =>
      [c.courseCode, c.name, c.faculty?.name, ...c.specialisations.map((s) => s.code)]
        .filter(Boolean).some((v) => v.toLowerCase().includes(q)));
  }, [courses, query]);

  return (
    <section>
      <div className="page-head">
        <div>
          <h1>Courses</h1>
          <p className="muted">{isAdmin ? 'Course catalogue. You can create new courses.' : 'Course catalogue (read-only).'}</p>
        </div>
        {isAdmin && <Link className="btn btn-primary" to="/courses/new">+ Create course</Link>}
      </div>

      {created && (
        <div className="alert alert-success">
          Course <strong>{created.courseCode} – {created.name}</strong> was created successfully.
        </div>
      )}
      {error && <div className="alert alert-error">{error}</div>}

      <input
        className="input search"
        placeholder="Search by code, name, faculty or specialisation…"
        value={query}
        onChange={(e) => setQuery(e.target.value)}
      />

      {loading ? <p className="muted">Loading courses…</p> : (
        <div className="table-wrap">
          <table className="table">
            <thead>
              <tr>
                <th>Code</th><th>Name</th><th>Term</th><th>Credits</th><th>Capacity</th>
                <th>Faculty</th><th>Specialisation</th><th>Schedule</th><th>Prerequisites</th>
              </tr>
            </thead>
            <tbody>
              {filtered.length === 0 && (
                <tr><td colSpan={9} className="muted center">No courses found.</td></tr>
              )}
              {filtered.map((c) => (
                <tr key={c.id} className={created?.id === c.id ? 'row-new' : undefined}>
                  <td className="mono">{c.courseCode}</td>
                  <td>
                    <div>{c.name}</div>
                    {c.description && <div className="small muted">{c.description}</div>}
                  </td>
                  <td>{c.term} {c.year}</td>
                  <td>{c.credits}</td>
                  <td>{c.capacity}</td>
                  <td>{c.faculty?.name || <span className="muted">—</span>}</td>
                  <td>{c.specialisations.map((s) => <span key={s.id} className="chip" title={s.name}>{s.code}</span>)}</td>
                  <td>
                    {c.schedules.map((s) => (
                      <div key={s.id} className="small nowrap">
                        {DAY_SHORT[s.day]} {s.time} · {s.room}, {s.building}
                      </div>
                    ))}
                  </td>
                  <td>
                    {c.prerequisites.length === 0
                      ? <span className="muted">None</span>
                      : c.prerequisites.map((p) => <span key={p.id} className="chip" title={p.name}>{p.courseCode}</span>)}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </section>
  );
}
