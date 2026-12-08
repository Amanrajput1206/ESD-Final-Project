import { useEffect, useMemo, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { courseApi, lookupApi, parseApiError } from '../api/client.js';

const DAYS = ['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY'];
const TERMS = ['SPRING', 'SUMMER', 'FALL'];
const CODE_PATTERN = /^[A-Za-z]{2,4}\d{3}$/;

const emptySlot = () => ({ day: 'MONDAY', time: '09:00', room: '', building: '' });

const initialForm = {
  courseCode: '',
  name: '',
  description: '',
  year: new Date().getFullYear(),
  term: 'FALL',
  credits: 4,
  capacity: 60,
  facultyId: '',
  specialisationId: '',
};

/**
 * Client-side checks that mirror the backend's Bean Validation + business rules.
 * They give instant feedback; the backend re-checks everything anyway.
 * Keys match the backend's fieldErrors keys so both kinds of error display the same way.
 */
function validate(form, schedules) {
  const e = {};
  const code = form.courseCode.trim();
  if (!code) e.courseCode = 'Course code is required';
  else if (!CODE_PATTERN.test(code)) e.courseCode = 'Course code must be 2-4 letters followed by 3 digits, e.g. CS501';

  if (!form.name.trim()) e.name = 'Course name is required';
  else if (form.name.trim().length > 100) e.name = 'Course name must be at most 100 characters';
  if (form.description.length > 500) e.description = 'Description must be at most 500 characters';

  const intField = (key, label, min, max) => {
    const raw = String(form[key]).trim();
    if (raw === '') e[key] = `${label} is required`;
    else if (!/^-?\d+$/.test(raw)) e[key] = `${label} must be a whole number`;
    else if (+raw < min) e[key] = `${label} must be at least ${min}`;
    else if (+raw > max) e[key] = `${label} must be at most ${max}`;
  };
  intField('year', 'Year', 2000, 2100);
  intField('credits', 'Credits', 1, 10);
  intField('capacity', 'Capacity', 1, 1000);

  if (!form.specialisationId) e.specialisationId = 'Specialisation is required';

  if (schedules.length === 0) e.schedules = 'At least one schedule slot is required';
  const seen = new Set();
  schedules.forEach((s, i) => {
    if (!s.time) e[`schedules[${i}].time`] = 'Time is required';
    if (!s.room.trim()) e[`schedules[${i}].room`] = 'Room is required';
    else if (s.room.trim().length > 20) e[`schedules[${i}].room`] = 'Room must be at most 20 characters';
    if (!s.building.trim()) e[`schedules[${i}].building`] = 'Building is required';
    else if (s.building.trim().length > 50) e[`schedules[${i}].building`] = 'Building must be at most 50 characters';
    const key = `${s.day} ${s.time}`;
    if (s.time && seen.has(key)) e.schedules = `Two schedule slots clash: ${s.day} ${s.time} appears more than once`;
    seen.add(key);
  });
  return e;
}

export default function CreateCoursePage() {
  const navigate = useNavigate();

  const [form, setForm] = useState(initialForm);
  const [schedules, setSchedules] = useState([emptySlot()]);
  const [prereqIds, setPrereqIds] = useState([]);
  const [prereqFilter, setPrereqFilter] = useState('');

  const [specialisations, setSpecialisations] = useState([]);
  const [faculty, setFaculty] = useState([]);
  const [courses, setCourses] = useState([]);
  const [loadError, setLoadError] = useState(null);
  const [loading, setLoading] = useState(true);

  const [errors, setErrors] = useState({});
  const [serverMessage, setServerMessage] = useState(null);
  const [submitting, setSubmitting] = useState(false);

  // Load drop-down data in parallel.
  useEffect(() => {
    Promise.all([lookupApi.specialisations(), lookupApi.faculty(), courseApi.list()])
      .then(([specs, fac, list]) => {
        setSpecialisations(specs);
        setFaculty(fac);
        setCourses(list);
      })
      .catch((e) => setLoadError(parseApiError(e).message))
      .finally(() => setLoading(false));
  }, []);

  const visibleCourses = useMemo(() => {
    const q = prereqFilter.trim().toLowerCase();
    return q ? courses.filter((c) => `${c.courseCode} ${c.name}`.toLowerCase().includes(q)) : courses;
  }, [courses, prereqFilter]);

  // ---- change handlers ----
  const setField = (key) => (e) => {
    setForm((f) => ({ ...f, [key]: e.target.value }));
    setErrors((err) => ({ ...err, [key]: undefined }));
  };

  const setSlot = (index, key) => (e) => {
    const value = e.target.value;
    setSchedules((list) => list.map((s, i) => (i === index ? { ...s, [key]: value } : s)));
    setErrors((err) => ({ ...err, [`schedules[${index}].${key}`]: undefined, schedules: undefined }));
  };

  const addSlot = () => setSchedules((list) => [...list, emptySlot()]);
  const removeSlot = (index) => {
    setSchedules((list) => list.filter((_, i) => i !== index));
    setErrors({}); // indices shift, so old per-row errors no longer line up
  };

  const togglePrereq = (id) => {
    setPrereqIds((ids) => (ids.includes(id) ? ids.filter((x) => x !== id) : [...ids, id]));
    setErrors((err) => ({ ...err, prerequisiteIds: undefined }));
  };

  // ---- submit ----
  const handleSubmit = async (e) => {
    e.preventDefault();
    setServerMessage(null);

    const clientErrors = validate(form, schedules);
    setErrors(clientErrors);
    if (Object.keys(clientErrors).length > 0) {
      setServerMessage('Please fix the highlighted fields.');
      window.scrollTo({ top: 0, behavior: 'smooth' });
      return;
    }

    const payload = {
      courseCode: form.courseCode.trim().toUpperCase(),
      name: form.name.trim(),
      description: form.description.trim() || null,
      year: Number(form.year),
      term: form.term,
      credits: Number(form.credits),
      capacity: Number(form.capacity),
      facultyId: form.facultyId ? Number(form.facultyId) : null,
      specialisationId: Number(form.specialisationId),
      schedules: schedules.map((s) => ({ ...s, room: s.room.trim(), building: s.building.trim() })),
      prerequisiteIds: prereqIds,
    };

    setSubmitting(true);
    try {
      const created = await courseApi.create(payload);
      navigate('/courses', { state: { created } });
    } catch (err) {
      const { status, message, fieldErrors } = parseApiError(err);
      setErrors(fieldErrors);
      setServerMessage(status === 403 ? 'You do not have permission to create courses.' : message);
      window.scrollTo({ top: 0, behavior: 'smooth' });
    } finally {
      setSubmitting(false);
    }
  };

  if (loading) return <p className="muted">Loading form…</p>;
  if (loadError) return <div className="alert alert-error">Could not load form data: {loadError}</div>;

  const fieldError = (key) => errors[key] && <div className="field-error">{errors[key]}</div>;
  const cls = (key) => `input${errors[key] ? ' input-error' : ''}`;

  return (
    <section>
      <div className="page-head">
        <div>
          <h1>Create course</h1>
          <p className="muted">Fields marked * are required.</p>
        </div>
        <Link className="btn btn-ghost" to="/courses">Cancel</Link>
      </div>

      {serverMessage && <div className="alert alert-error" role="alert">{serverMessage}</div>}

      <form className="card form" onSubmit={handleSubmit} noValidate>
        {/* ---------- Course details ---------- */}
        <h2>Course details</h2>
        <div className="grid grid-3">
          <label>
            Course code *
            <input className={cls('courseCode')} value={form.courseCode} onChange={setField('courseCode')}
                   placeholder="e.g. CS601" maxLength={20} />
            {fieldError('courseCode')}
          </label>
          <label className="span-2">
            Course name *
            <input className={cls('name')} value={form.name} onChange={setField('name')}
                   placeholder="e.g. Enterprise Software Development" maxLength={100} />
            {fieldError('name')}
          </label>
        </div>

        <label>
          Description
          <textarea className={cls('description')} rows={2} value={form.description}
                    onChange={setField('description')} maxLength={500} />
          {fieldError('description')}
        </label>

        <div className="grid grid-4">
          <label>
            Year *
            <input type="number" className={cls('year')} value={form.year} onChange={setField('year')} />
            {fieldError('year')}
          </label>
          <label>
            Term *
            <select className={cls('term')} value={form.term} onChange={setField('term')}>
              {TERMS.map((t) => <option key={t} value={t}>{t}</option>)}
            </select>
            {fieldError('term')}
          </label>
          <label>
            Credits *
            <input type="number" className={cls('credits')} value={form.credits} onChange={setField('credits')} />
            {fieldError('credits')}
          </label>
          <label>
            Capacity *
            <input type="number" className={cls('capacity')} value={form.capacity} onChange={setField('capacity')} />
            {fieldError('capacity')}
          </label>
        </div>

        <div className="grid grid-2">
          <label>
            Specialisation *
            <select className={cls('specialisationId')} value={form.specialisationId}
                    onChange={setField('specialisationId')}>
              <option value="">— Select a specialisation —</option>
              {specialisations.map((s) => <option key={s.id} value={s.id}>{s.code} – {s.name}</option>)}
            </select>
            {fieldError('specialisationId')}
          </label>
          <label>
            Faculty
            <select className={cls('facultyId')} value={form.facultyId} onChange={setField('facultyId')}>
              <option value="">— Not assigned yet —</option>
              {faculty.map((f) => <option key={f.id} value={f.id}>{f.name} ({f.title}, {f.department})</option>)}
            </select>
            {fieldError('facultyId')}
          </label>
        </div>

        {/* ---------- Schedule ---------- */}
        <h2>Schedule *</h2>
        {errors.schedules && <div className="field-error block">{errors.schedules}</div>}
        <div className="schedule-list">
          {schedules.map((s, i) => (
            <div className="schedule-row" key={i}>
              <label>
                Day
                <select className={cls(`schedules[${i}].day`)} value={s.day} onChange={setSlot(i, 'day')}>
                  {DAYS.map((d) => <option key={d} value={d}>{d.charAt(0) + d.slice(1).toLowerCase()}</option>)}
                </select>
                {fieldError(`schedules[${i}].day`)}
              </label>
              <label>
                Start time
                <input type="time" className={cls(`schedules[${i}].time`)} value={s.time} onChange={setSlot(i, 'time')} />
                {fieldError(`schedules[${i}].time`)}
              </label>
              <label>
                Room
                <input className={cls(`schedules[${i}].room`)} value={s.room} onChange={setSlot(i, 'room')}
                       placeholder="R103" maxLength={20} />
                {fieldError(`schedules[${i}].room`)}
              </label>
              <label>
                Building
                <input className={cls(`schedules[${i}].building`)} value={s.building}
                       onChange={setSlot(i, 'building')} placeholder="Ramanujan Block" maxLength={50} />
                {fieldError(`schedules[${i}].building`)}
              </label>
              <button type="button" className="btn btn-ghost btn-remove" onClick={() => removeSlot(i)}
                      disabled={schedules.length === 1} title="Remove slot">✕</button>
            </div>
          ))}
        </div>
        <button type="button" className="btn btn-ghost" onClick={addSlot}>+ Add slot</button>

        {/* ---------- Prerequisites ---------- */}
        <h2>Prerequisites</h2>
        <p className="muted small">Select from existing courses (optional). Selected: {prereqIds.length}</p>
        {fieldError('prerequisiteIds')}
        <input className="input" placeholder="Filter courses…" value={prereqFilter}
               onChange={(e) => setPrereqFilter(e.target.value)} />
        <div className="prereq-list">
          {visibleCourses.length === 0 && <div className="muted small">No matching courses.</div>}
          {visibleCourses.map((c) => (
            <label key={c.id} className={`prereq-item${prereqIds.includes(c.id) ? ' selected' : ''}`}>
              <input type="checkbox" checked={prereqIds.includes(c.id)} onChange={() => togglePrereq(c.id)} />
              <span className="mono">{c.courseCode}</span> {c.name}
            </label>
          ))}
        </div>

        <div className="form-actions">
          <Link className="btn btn-ghost" to="/courses">Cancel</Link>
          <button type="submit" className="btn btn-primary" disabled={submitting}>
            {submitting ? 'Creating…' : 'Create course'}
          </button>
        </div>
      </form>
    </section>
  );
}
