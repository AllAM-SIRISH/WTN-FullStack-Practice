import { useCallback, useEffect, useMemo, useState } from 'react';
import { studentApi } from './api/studentApi';

const emptyForm = { name: '', rollNumber: '', email: '', department: '', year: '1' };
const sampleStudents = [
  { id: 1, name: 'Aarav Mehta', rollNumber: 'IC-2025-101', email: 'aarav@iris-campus.edu', department: 'Computer Science', year: 2 },
  { id: 2, name: 'Diya Reddy', rollNumber: 'IC-2025-102', email: 'diya@iris-campus.edu', department: 'Information Technology', year: 3 },
  { id: 3, name: 'Kabir Shah', rollNumber: 'IC-2025-103', email: 'kabir@iris-campus.edu', department: 'Artificial Intelligence', year: 1 },
  { id: 4, name: 'Ananya Rao', rollNumber: 'IC-2025-104', email: 'ananya@iris-campus.edu', department: 'Computer Science', year: 4 }
];

export default function App() {
  const [students, setStudents] = useState([]);
  const [form, setForm] = useState(emptyForm);
  const [editingId, setEditingId] = useState(null);
  const [search, setSearch] = useState('');
  const [loading, setLoading] = useState(false);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');
  const [notice, setNotice] = useState('');
  const [apiMode, setApiMode] = useState('spring');
  const [initialized, setInitialized] = useState(false);

  const loadStudents = useCallback(async (keyword = '') => {
    setLoading(true); setError('');
    try {
      const response = keyword.trim() ? await studentApi.search(keyword.trim()) : await studentApi.list();
      setStudents(Array.isArray(response.data) ? response.data : response.data.content || []);
      setApiMode('spring');
    } catch (e) {
      setError(e.response?.data?.message || e.message || 'Could not load students. Check the Spring Boot API and CORS settings.');
      setStudents([]);
    } finally { setLoading(false); setInitialized(true); }
  }, []);

  useEffect(() => { loadStudents(); }, [loadStudents]);

  const filteredStudents = useMemo(() => {
    if (apiMode === 'spring') return students;
    const q = search.trim().toLowerCase();
    return students.filter(s => [s.name, s.rollNumber, s.email, s.department].some(v => String(v || '').toLowerCase().includes(q)));
  }, [students, search, apiMode]);

  const onChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });
  const resetForm = () => { setForm(emptyForm); setEditingId(null); };

  const submit = async (e) => {
    e.preventDefault(); setSaving(true); setError(''); setNotice('');
    const payload = { ...form, year: Number(form.year) };
    try {
      if (editingId !== null) {
        await studentApi.update(editingId, payload);
        setNotice('Student record updated successfully.');
      } else {
        await studentApi.create(payload);
        setNotice('Student registered successfully.');
      }
      resetForm(); await loadStudents(search);
    } catch (e) {
      setError(e.response?.data?.message || e.message || 'Save failed. Please check the API and try again.');
    } finally { setSaving(false); }
  };

  const editStudent = (s) => {
    setEditingId(s.id);
    setForm({ name: s.name || '', rollNumber: s.rollNumber || '', email: s.email || '', department: s.department || '', year: String(s.year || 1) });
    setNotice('Editing selected student. Update the fields and save.');
    window.scrollTo({ top: 0, behavior: 'smooth' });
  };

  const deleteStudent = async (s) => {
    if (!window.confirm(`Delete ${s.name}'s student record?`)) return;
    setError(''); setNotice('');
    try { await studentApi.remove(s.id); setNotice('Student record deleted.'); await loadStudents(search); }
    catch (e) { setError(e.response?.data?.message || e.message || 'Delete failed.'); }
  };

  const doSearch = (e) => { e.preventDefault(); loadStudents(search); };
  const resetSearch = () => { setSearch(''); loadStudents(''); };

  return <div className="app-shell">
    <header className="topbar"><a className="brand" href="#"><span className="brand-mark">I</span><span>Iris <b>Campus</b></span></a><div className="topbar-center"><span className="live-dot"></span> Student administration portal</div><span className="day-chip">DAY 17 · FULL STACK</span></header>
    <main className="main-content">
      <section className="intro"><div><span className="eyebrow">CAMPUS OPERATIONS / STUDENTS</span><h1>Student <em>Management</em></h1><p>Register, organize, and manage your campus community in one place.</p></div><div className="intro-icon">♧</div></section>
      <section className="stats-row"><div className="stat-card"><span className="stat-label">STUDENT RECORDS</span><strong>{students.length.toString().padStart(2, '0')}</strong><span className="stat-foot">Current API response</span></div><div className="stat-card"><span className="stat-label">CONNECTION</span><strong className={error ? 'status-error' : 'status-ok'}>{error ? 'Offline' : loading ? 'Loading' : 'Ready'}</strong><span className="stat-foot">{error ? 'Check backend service' : 'Spring Boot REST API'}</span></div><div className="stat-card"><span className="stat-label">CRUD OPERATIONS</span><strong>04</strong><span className="stat-foot">Create · Read · Update · Delete</span></div></section>
      <div className="content-grid">
        <section className="panel form-panel"><div className="panel-heading"><div><span className="eyebrow">{editingId !== null ? 'UPDATE RECORD' : 'NEW STUDENT'}</span><h2>{editingId !== null ? 'Edit student' : 'Student registration'}</h2></div><span className="panel-step">{editingId !== null ? '02' : '01'}</span></div>
          <form onSubmit={submit} className="student-form"><div className="field"><label htmlFor="name">Student full name <span>*</span></label><input id="name" name="name" value={form.name} onChange={onChange} placeholder="e.g. Riya Sharma" required minLength="2"/></div><div className="field"><label htmlFor="rollNumber">Roll number <span>*</span></label><input id="rollNumber" name="rollNumber" value={form.rollNumber} onChange={onChange} placeholder="e.g. IC-2025-105" required/></div><div className="field"><label htmlFor="email">Campus email <span>*</span></label><input id="email" type="email" name="email" value={form.email} onChange={onChange} placeholder="student@iris-campus.edu" required/></div><div className="field"><label htmlFor="department">Department <span>*</span></label><select id="department" name="department" value={form.department} onChange={onChange} required><option value="">Select department</option><option>Computer Science</option><option>Information Technology</option><option>Artificial Intelligence</option><option>Electronics & Communication</option><option>Electrical Engineering</option><option>Mechanical Engineering</option></select></div><div className="field"><label htmlFor="year">Academic year</label><select id="year" name="year" value={form.year} onChange={onChange}><option value="1">1st Year</option><option value="2">2nd Year</option><option value="3">3rd Year</option><option value="4">4th Year</option></select></div><div className="form-actions"><button className="btn btn-primary" type="submit" disabled={saving}>{saving ? 'Saving…' : editingId !== null ? 'Save changes →' : 'Register student →'}</button>{editingId !== null && <button className="btn btn-secondary" type="button" onClick={resetForm}>Cancel</button>}</div></form><div className="form-note"><span>ⓘ</span> Fields marked * are required. Records are saved through the configured REST API.</div></section>
        <section className="panel list-panel"><div className="panel-heading"><div><span className="eyebrow">CAMPUS DIRECTORY</span><h2>Registered students</h2></div><span className="count-chip">{students.length} records</span></div>
          <form className="search-bar" onSubmit={doSearch}><span>⌕</span><input value={search} onChange={e => setSearch(e.target.value)} placeholder="Search name, roll no, email…"/><button type="submit">Search</button>{search && <button type="button" className="clear-search" onClick={resetSearch}>Clear</button>}</form>
          {notice && <div className="notice"><span>✓</span> {notice}</div>}{error && <div className="alert"><span>!</span><div><b>Backend request failed</b><p>{error}</p><button onClick={() => loadStudents(search)}>Retry request</button></div></div>}
          {loading ? <div className="empty-state"><div className="spinner"></div><h3>Loading student records</h3><p>Connecting to your backend…</p></div> : filteredStudents.length ? <div className="table-wrap"><table><thead><tr><th>STUDENT</th><th>ROLL NUMBER</th><th>DEPARTMENT</th><th>YEAR</th><th>ACTIONS</th></tr></thead><tbody>{filteredStudents.map(s => <tr key={s.id}><td><div className="student-cell"><span className="avatar">{(s.name || 'S').split(' ').map(n => n[0]).slice(0,2).join('').toUpperCase()}</span><div><b>{s.name}</b><small>{s.email}</small></div></div></td><td><span className="roll-chip">{s.rollNumber}</span></td><td>{s.department}</td><td>Year {s.year}</td><td><div className="actions"><button className="icon-btn edit" title="Edit student" onClick={() => editStudent(s)}>✎</button><button className="icon-btn delete" title="Delete student" onClick={() => deleteStudent(s)}>×</button></div></td></tr>)}</tbody></table></div> : <div className="empty-state"><div className="empty-icon">⌁</div><h3>{initialized && !error ? 'No student records found' : 'Waiting for backend'}</h3><p>{error ? 'Start your Spring Boot API and retry.' : 'Register a student or try another search.'}</p>{!error && <button className="btn btn-secondary" onClick={resetSearch}>Show all students</button>}</div>}
          <div className="list-footer"><span>Showing {filteredStudents.length} of {students.length} records</span><button onClick={() => loadStudents(search)} disabled={loading}>↻ Refresh</button></div>
        </section>
      </div>
      <footer className="page-footer"><span>© 2026 Iris Campus</span><span>React + Axios · Spring Boot REST API</span><span className="footer-status"><i></i> CRUD workspace</span></footer>
    </main>
  </div>;
}