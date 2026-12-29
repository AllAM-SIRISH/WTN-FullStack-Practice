import React, { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import api, { extractError } from '../api/client';
import DashboardLayout from '../components/DashboardLayout';
import { EmptyState, LoadingSpinner } from '../components/UiStates';
import { useToast } from '../context/ToastContext';

const INSTRUCTOR_LINKS = [
  { to: '/instructor', label: 'Overview', icon: 'bi-speedometer2', end: true },
  { to: '/instructor/courses/new', label: 'Create Course', icon: 'bi-plus-circle' },
  { to: '/instructor/notifications', label: 'Notifications', icon: 'bi-bell' },
  { to: '/instructor/profile', label: 'Profile', icon: 'bi-person-gear' },
];

export function InstructorDashboardPage() {
  const [courses, setCourses] = useState([]);
  const [loading, setLoading] = useState(true);
  const { showToast } = useToast();

  const load = () => {
    api.get('/courses/my-courses').then((r) => setCourses(r.data || [])).finally(() => setLoading(false));
  };
  useEffect(load, []);

  const togglePublish = async (c) => {
    try {
      await api.post(`/courses/${c.id}/${c.status === 'PUBLISHED' ? 'unpublish' : 'publish'}`);
      showToast(`Course ${c.status === 'PUBLISHED' ? 'unpublished' : 'published'}!`);
      load();
    } catch (err) { showToast(extractError(err), 'danger'); }
  };

  const published = courses.filter((c) => c.status === 'PUBLISHED').length;

  return (
    <DashboardLayout title="Instructor Dashboard" links={INSTRUCTOR_LINKS}>
      <div className="row g-3 mb-4">
        <div className="col-md-4"><div className="iris-card p-3 kpi-card"><div className="small text-muted">Total Courses</div><div className="fs-3 fw-bold">{courses.length}</div></div></div>
        <div className="col-md-4"><div className="iris-card p-3 kpi-card" style={{ borderLeftColor: '#10b981' }}><div className="small text-muted">Published</div><div className="fs-3 fw-bold">{published}</div></div></div>
        <div className="col-md-4"><div className="iris-card p-3 kpi-card" style={{ borderLeftColor: '#f59e0b' }}><div className="small text-muted">Drafts</div><div className="fs-3 fw-bold">{courses.length - published}</div></div></div>
      </div>

      <div className="d-flex justify-content-between align-items-center mb-3">
        <h4 className="fw-bold mb-0">My Courses</h4>
        <Link to="/instructor/courses/new" className="btn btn-iris"><i className="bi bi-plus-lg me-1" />New Course</Link>
      </div>

      {loading ? <LoadingSpinner /> : courses.length === 0 ? (
        <EmptyState icon="bi-easel" title="Create your first course" description="Build modules, upload videos & PDFs, add quizzes, and publish to learners."
                    action={<Link to="/instructor/courses/new" className="btn btn-iris">Create Course</Link>} />
      ) : (
        <div className="iris-card table-responsive">
          <table className="table align-middle mb-0">
            <thead className="table-light">
              <tr><th>Course</th><th>Category</th><th>Level</th><th>Status</th><th>Modules</th><th>Actions</th></tr>
            </thead>
            <tbody>
              {courses.map((c) => (
                <tr key={c.id}>
                  <td><strong>{c.title}</strong><div className="small text-muted">{c.lessonCount} lessons</div></td>
                  <td>{c.category}</td>
                  <td>{c.level}</td>
                  <td><span className={`badge ${c.status === 'PUBLISHED' ? 'bg-success' : 'bg-warning text-dark'}`}>{c.status}</span></td>
                  <td>{c.moduleCount}</td>
                  <td className="d-flex gap-2">
                    <Link to={`/instructor/courses/${c.id}`} className="btn btn-sm btn-outline-primary">Manage</Link>
                    <button className="btn btn-sm btn-outline-success" onClick={() => togglePublish(c)}>
                      {c.status === 'PUBLISHED' ? 'Unpublish' : 'Publish'}
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </DashboardLayout>
  );
}

export function CreateCoursePage() {
  const navigate = useNavigate();
  const { showToast } = useToast();
  const [form, setForm] = useState({
    title: '', subtitle: '', description: '', learningObjectives: '',
    category: 'Programming', level: 'BEGINNER', durationHours: 12,
    thumbnailUrl: '', passingPercentage: 60,
  });

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      const { data } = await api.post('/courses', { ...form, durationHours: Number(form.durationHours), passingPercentage: Number(form.passingPercentage) });
      showToast('Course created! Now add modules, lessons, and assessments.');
      navigate(`/instructor/courses/${data.id}`);
    } catch (err) { showToast(extractError(err), 'danger'); }
  };

  return (
    <DashboardLayout title="Create New Course" links={INSTRUCTOR_LINKS}>
      <div className="iris-card p-4" style={{ maxWidth: 820 }}>
        <form onSubmit={handleSubmit}>
          <div className="mb-3">
            <label className="form-label fw-medium">Course Title</label>
            <input className="form-control" required placeholder="e.g. Java Programming Fundamentals" value={form.title}
                   onChange={(e) => setForm({ ...form, title: e.target.value })} />
          </div>
          <div className="mb-3">
            <label className="form-label fw-medium">Subtitle</label>
            <input className="form-control" value={form.subtitle} onChange={(e) => setForm({ ...form, subtitle: e.target.value })} />
          </div>
          <div className="mb-3">
            <label className="form-label fw-medium">Description</label>
            <textarea className="form-control" rows={4} required value={form.description}
                      onChange={(e) => setForm({ ...form, description: e.target.value })} />
          </div>
          <div className="mb-3">
            <label className="form-label fw-medium">Learning Objectives</label>
            <textarea className="form-control" rows={3} value={form.learningObjectives}
                      onChange={(e) => setForm({ ...form, learningObjectives: e.target.value })} />
          </div>
          <div className="row g-3 mb-3">
            <div className="col-md-4">
              <label className="form-label fw-medium">Category</label>
              <select className="form-select" value={form.category} onChange={(e) => setForm({ ...form, category: e.target.value })}>
                <option>Programming</option><option>Web Development</option><option>Databases</option><option>Cloud & DevOps</option>
              </select>
            </div>
            <div className="col-md-4">
              <label className="form-label fw-medium">Level</label>
              <select className="form-select" value={form.level} onChange={(e) => setForm({ ...form, level: e.target.value })}>
                <option value="BEGINNER">Beginner</option><option value="INTERMEDIATE">Intermediate</option><option value="ADVANCED">Advanced</option>
              </select>
            </div>
            <div className="col-md-2">
              <label className="form-label fw-medium">Hours</label>
              <input type="number" min={1} className="form-control" value={form.durationHours}
                     onChange={(e) => setForm({ ...form, durationHours: e.target.value })} />
            </div>
            <div className="col-md-2">
              <label className="form-label fw-medium">Pass %</label>
              <input type="number" min={1} max={100} className="form-control" value={form.passingPercentage}
                     onChange={(e) => setForm({ ...form, passingPercentage: e.target.value })} />
            </div>
          </div>
          <button type="submit" className="btn btn-iris px-4">Create Course</button>
        </form>
      </div>
    </DashboardLayout>
  );
}

export function InstructorCourseBuilderPage() {
  const { id } = useParams();
  const { showToast } = useToast();
  const [course, setCourse] = useState(null);
  const [modules, setModules] = useState([]);
  const [students, setStudents] = useState([]);
  const [modForm, setModForm] = useState({ title: '', description: '' });
  const [lessonForm, setLessonForm] = useState({ moduleId: '', title: '', lessonType: 'VIDEO', durationMins: 15 });
  const [uploadForm, setUploadForm] = useState({ title: '', contentType: 'VIDEO', file: null });
  const [assignForm, setAssignForm] = useState({ title: '', description: '', maxMarks: 100 });
  const [quizForm, setQuizForm] = useState({ title: '', durationMinutes: 15, passingPercentage: 60 });
  const [qForm, setQForm] = useState({ quizId: '', questionText: '', optionA: '', optionB: '', optionC: '', optionD: '', correctOption: 'A', marks: 2 });
  const [quizzes, setQuizzes] = useState([]);

  const load = async () => {
    const [c, m, q, st] = await Promise.all([
      api.get(`/courses/${id}`),
      api.get(`/courses/${id}/modules`),
      api.get(`/quizzes/course/${id}`).catch(() => ({ data: [] })),
      api.get(`/enrollments/course/${id}`).catch(() => ({ data: [] })),
    ]);
    setCourse(c.data); setModules(m.data || []); setQuizzes(q.data || []); setStudents(st.data || []);
  };

  useEffect(() => { load().catch((e) => showToast(extractError(e), 'danger')); /* eslint-disable-next-line */ }, [id]);

  const addModule = async (e) => {
    e.preventDefault();
    try { await api.post(`/courses/${id}/modules`, modForm); setModForm({ title: '', description: '' }); showToast('Module added'); load(); }
    catch (err) { showToast(extractError(err), 'danger'); }
  };

  const addLesson = async (e) => {
    e.preventDefault();
    try {
      await api.post(`/courses/${id}/modules/${lessonForm.moduleId}/lessons`, { ...lessonForm, durationMins: Number(lessonForm.durationMins) });
      setLessonForm({ ...lessonForm, title: '' }); showToast('Lesson added'); load();
    } catch (err) { showToast(extractError(err), 'danger'); }
  };

  const uploadContent = async (e) => {
    e.preventDefault();
    if (!uploadForm.file) return;
    try {
      const fd = new FormData();
      fd.append('courseId', id); fd.append('title', uploadForm.title);
      fd.append('contentType', uploadForm.contentType); fd.append('file', uploadForm.file);
      await api.post('/content/upload', fd, { headers: { 'Content-Type': 'multipart/form-data' } });
      showToast('Material uploaded!'); setUploadForm({ title: '', contentType: 'VIDEO', file: null });
    } catch (err) { showToast(extractError(err), 'danger'); }
  };

  const createAssignment = async (e) => {
    e.preventDefault();
    try { await api.post('/assignments', { courseId: Number(id), ...assignForm, maxMarks: Number(assignForm.maxMarks) }); showToast('Assignment created'); setAssignForm({ title: '', description: '', maxMarks: 100 }); }
    catch (err) { showToast(extractError(err), 'danger'); }
  };

  const createQuiz = async (e) => {
    e.preventDefault();
    try { await api.post('/quizzes', { courseId: Number(id), ...quizForm, durationMinutes: Number(quizForm.durationMinutes), passingPercentage: Number(quizForm.passingPercentage) }); showToast('Quiz created'); setQuizForm({ title: '', durationMinutes: 15, passingPercentage: 60 }); load(); }
    catch (err) { showToast(extractError(err), 'danger'); }
  };

  const addQuestion = async (e) => {
    e.preventDefault();
    try {
      await api.post(`/quizzes/${qForm.quizId}/questions`, { ...qForm, marks: Number(qForm.marks) });
      showToast('Question added');
      setQForm({ ...qForm, questionText: '', optionA: '', optionB: '', optionC: '', optionD: '' });
      load();
    } catch (err) { showToast(extractError(err), 'danger'); }
  };

  const publish = async () => {
    try { await api.post(`/courses/${id}/publish`); showToast('Course published!'); load(); }
    catch (err) { showToast(extractError(err), 'danger'); }
  };

  return (
    <DashboardLayout title={`Course Builder: ${course?.title || ''}`} links={INSTRUCTOR_LINKS}>
      <div className="d-flex justify-content-between align-items-center mb-4">
        <span className={`badge fs-6 ${course?.status === 'PUBLISHED' ? 'bg-success' : 'bg-warning text-dark'}`}>{course?.status}</span>
        <button className="btn btn-success" onClick={publish}><i className="bi bi-rocket-takeoff me-1" />Publish Course</button>
      </div>

      <div className="row g-4">
        <div className="col-lg-6">
          <div className="iris-card p-4 mb-4">
            <h5 className="fw-bold">Add Module</h5>
            <form onSubmit={addModule} className="mb-3">
              <input className="form-control mb-2" required placeholder="Module title" value={modForm.title} onChange={(e) => setModForm({ ...modForm, title: e.target.value })} />
              <input className="form-control mb-2" placeholder="Description" value={modForm.description} onChange={(e) => setModForm({ ...modForm, description: e.target.value })} />
              <button className="btn btn-iris btn-sm" type="submit">Add Module</button>
            </form>
            <h6 className="fw-bold">Add Lesson</h6>
            <form onSubmit={addLesson}>
              <select className="form-select mb-2" required value={lessonForm.moduleId} onChange={(e) => setLessonForm({ ...lessonForm, moduleId: e.target.value })}>
                <option value="">Select Module</option>
                {modules.map((m) => <option key={m.id} value={m.id}>{m.title}</option>)}
              </select>
              <input className="form-control mb-2" required placeholder="Lesson title" value={lessonForm.title} onChange={(e) => setLessonForm({ ...lessonForm, title: e.target.value })} />
              <div className="d-flex gap-2">
                <select className="form-select" value={lessonForm.lessonType} onChange={(e) => setLessonForm({ ...lessonForm, lessonType: e.target.value })}>
                  <option value="VIDEO">VIDEO</option><option value="PDF">PDF</option>
                </select>
                <button className="btn btn-outline-primary text-nowrap" type="submit">Add Lesson</button>
              </div>
            </form>
          </div>

          <div className="iris-card p-4">
            <h5 className="fw-bold">Upload Video / PDF Material</h5>
            <form onSubmit={uploadContent}>
              <input className="form-control mb-2" required placeholder="Material title" value={uploadForm.title} onChange={(e) => setUploadForm({ ...uploadForm, title: e.target.value })} />
              <select className="form-select mb-2" value={uploadForm.contentType} onChange={(e) => setUploadForm({ ...uploadForm, contentType: e.target.value })}>
                <option value="VIDEO">Video Lesson (.mp4/.webm)</option>
                <option value="PDF">PDF Notes / Document</option>
              </select>
              <input type="file" className="form-control mb-3" required onChange={(e) => setUploadForm({ ...uploadForm, file: e.target.files?.[0] || null })} />
              <button className="btn btn-iris btn-sm" type="submit">Upload File</button>
            </form>
          </div>
        </div>

        <div className="col-lg-6">
          <div className="iris-card p-4 mb-4">
            <h5 className="fw-bold">Create Assignment</h5>
            <form onSubmit={createAssignment}>
              <input className="form-control mb-2" required placeholder="Assignment title" value={assignForm.title} onChange={(e) => setAssignForm({ ...assignForm, title: e.target.value })} />
              <textarea className="form-control mb-2" required rows={2} placeholder="Instructions" value={assignForm.description} onChange={(e) => setAssignForm({ ...assignForm, description: e.target.value })} />
              <button className="btn btn-iris btn-sm" type="submit">Add Assignment</button>
            </form>
          </div>

          <div className="iris-card p-4 mb-4">
            <h5 className="fw-bold">Create Quiz & Add Questions</h5>
            <form onSubmit={createQuiz} className="d-flex gap-2 mb-3">
              <input className="form-control" required placeholder="Quiz title" value={quizForm.title} onChange={(e) => setQuizForm({ ...quizForm, title: e.target.value })} />
              <button className="btn btn-iris btn-sm text-nowrap" type="submit">Create Quiz</button>
            </form>
            {quizzes.length > 0 && (
              <form onSubmit={addQuestion}>
                <select className="form-select mb-2" required value={qForm.quizId} onChange={(e) => setQForm({ ...qForm, quizId: e.target.value })}>
                  <option value="">Select Quiz to add MCQ</option>
                  {quizzes.map((q) => <option key={q.id} value={q.id}>{q.title} ({q.questions?.length || 0} Qs)</option>)}
                </select>
                <input className="form-control mb-2" required placeholder="Question text" value={qForm.questionText} onChange={(e) => setQForm({ ...qForm, questionText: e.target.value })} />
                <div className="row g-2 mb-2">
                  <div className="col-6"><input className="form-control" required placeholder="Option A" value={qForm.optionA} onChange={(e) => setQForm({ ...qForm, optionA: e.target.value })} /></div>
                  <div className="col-6"><input className="form-control" required placeholder="Option B" value={qForm.optionB} onChange={(e) => setQForm({ ...qForm, optionB: e.target.value })} /></div>
                  <div className="col-6"><input className="form-control" required placeholder="Option C" value={qForm.optionC} onChange={(e) => setQForm({ ...qForm, optionC: e.target.value })} /></div>
                  <div className="col-6"><input className="form-control" required placeholder="Option D" value={qForm.optionD} onChange={(e) => setQForm({ ...qForm, optionD: e.target.value })} /></div>
                </div>
                <div className="d-flex gap-2">
                  <select className="form-select" value={qForm.correctOption} onChange={(e) => setQForm({ ...qForm, correctOption: e.target.value })}>
                    <option value="A">Correct: A</option><option value="B">Correct: B</option><option value="C">Correct: C</option><option value="D">Correct: D</option>
                  </select>
                  <button className="btn btn-outline-primary text-nowrap" type="submit">Add MCQ</button>
                </div>
              </form>
            )}
          </div>

          <div className="iris-card p-4">
            <h5 className="fw-bold">Enrolled Students ({students.length})</h5>
            {students.length === 0 ? <p className="text-muted small mb-0">No students enrolled yet.</p> : students.map((s) => (
              <div key={s.id} className="d-flex justify-content-between small border-bottom py-2">
                <span><strong>{s.studentName}</strong> ({s.studentEmail})</span>
                <span className="badge bg-primary-subtle text-primary">{Number(s.overallProgressPct)}%</span>
              </div>
            ))}
          </div>
        </div>
      </div>
    </DashboardLayout>
  );
}
