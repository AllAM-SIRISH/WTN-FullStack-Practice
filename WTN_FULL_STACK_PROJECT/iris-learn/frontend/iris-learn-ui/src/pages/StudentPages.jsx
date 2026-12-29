import React, { useEffect, useRef, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer } from 'recharts';
import api, { API_BASE, extractError } from '../api/client';
import DashboardLayout from '../components/DashboardLayout';
import { EmptyState, LoadingSpinner } from '../components/UiStates';
import { useToast } from '../context/ToastContext';

const STUDENT_LINKS = [
  { to: '/student', label: 'Overview', icon: 'bi-speedometer2', end: true },
  { to: '/student/courses', label: 'My Courses', icon: 'bi-book' },
  { to: '/student/certificates', label: 'Certificates', icon: 'bi-patch-check' },
  { to: '/student/notifications', label: 'Notifications', icon: 'bi-bell' },
  { to: '/student/profile', label: 'Profile', icon: 'bi-person-gear' },
  { to: '/courses', label: 'Browse Catalog', icon: 'bi-compass' },
];

export function StudentOverviewPage() {
  const [enrollments, setEnrollments] = useState([]);
  const [certs, setCerts] = useState([]);
  const [unread, setUnread] = useState(0);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    Promise.all([
      api.get('/enrollments/my-courses').catch(() => ({ data: [] })),
      api.get('/certificates/my-certificates').catch(() => ({ data: [] })),
      api.get('/notifications/unread-count').catch(() => ({ data: { unreadCount: 0 } })),
    ]).then(([e, c, n]) => {
      setEnrollments(e.data || []);
      setCerts(c.data || []);
      setUnread(n.data?.unreadCount || 0);
    }).finally(() => setLoading(false));
  }, []);

  const completed = enrollments.filter((e) => e.status === 'COMPLETED').length;
  const chartData = enrollments.map((e) => ({ name: e.courseTitle.slice(0, 18), progress: Number(e.overallProgressPct || 0) }));

  return (
    <DashboardLayout title="Student Dashboard" links={STUDENT_LINKS}>
      {loading ? <LoadingSpinner /> : (
        <>
          <div className="row g-3 mb-4">
            {[
              ['Enrolled Courses', enrollments.length, 'bi-book-half', '#4338ca'],
              ['Completed Courses', completed, 'bi-check2-circle', '#10b981'],
              ['Certificates Earned', certs.length, 'bi-award', '#0ea5e9'],
              ['Unread Alerts', unread, 'bi-bell', '#f59e0b'],
            ].map(([label, val, icon, color]) => (
              <div className="col-sm-6 col-xl-3" key={label}>
                <div className="iris-card p-3 kpi-card" style={{ borderLeftColor: color }}>
                  <div className="d-flex justify-content-between align-items-center">
                    <div>
                      <div className="text-muted small">{label}</div>
                      <div className="fs-3 fw-bold">{val}</div>
                    </div>
                    <i className={`bi ${icon} fs-2`} style={{ color }} />
                  </div>
                </div>
              </div>
            ))}
          </div>

          <div className="row g-4">
            <div className="col-lg-7">
              <div className="iris-card p-4 h-100">
                <h5 className="fw-bold mb-3">Learning Progress Overview</h5>
                {chartData.length === 0 ? (
                  <p className="text-muted mb-0">Enroll in a course to track your learning progress.</p>
                ) : (
                  <div style={{ width: '100%', height: 240 }}>
                    <ResponsiveContainer>
                      <BarChart data={chartData}>
                        <XAxis dataKey="name" />
                        <YAxis domain={[0, 100]} />
                        <Tooltip />
                        <Bar dataKey="progress" fill="#4338ca" radius={[8, 8, 0, 0]} />
                      </BarChart>
                    </ResponsiveContainer>
                  </div>
                )}
              </div>
            </div>
            <div className="col-lg-5">
              <div className="iris-card p-4 h-100">
                <h5 className="fw-bold mb-3">Continue Learning</h5>
                {enrollments.length === 0 ? (
                  <Link to="/courses" className="btn btn-iris">Explore Courses</Link>
                ) : enrollments.slice(0, 4).map((e) => (
                  <div key={e.id} className="mb-3 pb-3 border-bottom">
                    <div className="d-flex justify-content-between align-items-center mb-1">
                      <strong className="small">{e.courseTitle}</strong>
                      <span className="badge bg-primary-subtle text-primary">{Number(e.overallProgressPct)}%</span>
                    </div>
                    <div className="progress mb-2" style={{ height: 6 }}>
                      <div className="progress-bar bg-primary" style={{ width: `${e.overallProgressPct}%` }} />
                    </div>
                    <Link to={`/student/courses/${e.courseId}`} className="btn btn-sm btn-outline-primary">Open Course</Link>
                  </div>
                ))}
              </div>
            </div>
          </div>
        </>
      )}
    </DashboardLayout>
  );
}

export function StudentCoursesPage() {
  const [enrollments, setEnrollments] = useState([]);
  const [loading, setLoading] = useState(true);
  const { showToast } = useToast();

  const load = () => {
    setLoading(true);
    api.get('/enrollments/my-courses').then((r) => setEnrollments(r.data || [])).finally(() => setLoading(false));
  };

  useEffect(() => { load(); }, []);

  const resetCourse = async (courseId, title) => {
    if (!window.confirm(`Reset ALL progress, assignment submissions, and quiz attempts for "${title}"? You will start again from 0%.`)) return;
    try {
      await api.post(`/enrollments/course/${courseId}/reset`);
      showToast(`"${title}" has been reset to 0%. Ready to start fresh!`);
      load();
    } catch (err) { showToast(extractError(err), 'danger'); }
  };

  return (
    <DashboardLayout title="My Enrolled Courses" links={STUDENT_LINKS}>
      {loading ? <LoadingSpinner /> : enrollments.length === 0 ? (
        <EmptyState icon="bi-journal-bookmark" title="No enrollments yet" description="Browse the catalog and enroll in a course to get started."
                    action={<Link to="/courses" className="btn btn-iris">Browse Courses</Link>} />
      ) : (
        <div className="row g-4">
          {enrollments.map((e) => (
            <div className="col-md-6 col-xl-4" key={e.id}>
              <div className="iris-card p-4 h-100 d-flex flex-column">
                <div className="d-flex justify-content-between mb-2">
                  <span className={`badge ${e.status === 'COMPLETED' ? 'bg-success' : 'bg-primary'}`}>{e.status}</span>
                  <span className="small text-muted">{e.completedLessonsCount}/{e.totalLessons} lessons</span>
                </div>
                <h5 className="fw-bold">{e.courseTitle}</h5>
                <p className="small text-muted mb-3">Instructor: {e.instructorName}</p>
                <div className="progress mb-2" style={{ height: 8 }}>
                  <div className={`progress-bar ${e.status === 'COMPLETED' ? 'bg-success' : 'bg-primary'}`} style={{ width: `${e.overallProgressPct}%` }} />
                </div>
                <div className="small text-muted mb-3">Overall Progress: <strong>{Number(e.overallProgressPct)}%</strong></div>
                <div className="mt-auto d-flex gap-2">
                  <Link to={`/student/courses/${e.courseId}`} className="btn btn-iris flex-grow-1">Open Learning Studio</Link>
                  <button className="btn btn-outline-danger" title="Reset course to start from beginning"
                          onClick={() => resetCourse(e.courseId, e.courseTitle)}>
                    <i className="bi bi-arrow-counterclockwise" />
                  </button>
                </div>
              </div>
            </div>
          ))}
        </div>
      )}
    </DashboardLayout>
  );
}

export function StudentLearningPage() {
  const { id: courseId } = useParams();
  const { showToast } = useToast();

  const [course, setCourse] = useState(null);
  const [modules, setModules] = useState([]);
  const [contents, setContents] = useState([]);
  const [assignments, setAssignments] = useState([]);
  const [quizzes, setQuizzes] = useState([]);
  const [progressData, setProgressData] = useState(null);
  const [myCert, setMyCert] = useState(null);
  const [activeTab, setActiveTab] = useState('lessons');
  const [selectedVideo, setSelectedVideo] = useState(null);
  const [subTexts, setSubTexts] = useState({});
  const [subFiles, setSubFiles] = useState({});
  const [activeQuiz, setActiveQuiz] = useState(null);
  const [answers, setAnswers] = useState({});
  const [quizResult, setQuizResult] = useState(null);
  const [timeLeft, setTimeLeft] = useState(0);
  const [tabWarnings, setTabWarnings] = useState(0);
  const tabWarningsRef = useRef(0);
  const [showTabModal, setShowTabModal] = useState(false);
  const [showResetModal, setShowResetModal] = useState(false);
  const [rating, setRating] = useState(5);
  const [reviewText, setReviewText] = useState('');
  const [loading, setLoading] = useState(true);

  const loadAll = async () => {
    try {
      const [c, m, cnt, a, q, p] = await Promise.all([
        api.get(`/courses/${courseId}`),
        api.get(`/courses/${courseId}/modules`),
        api.get(`/content/course/${courseId}`).catch(() => ({ data: [] })),
        api.get(`/assignments/course/${courseId}`).catch(() => ({ data: [] })),
        api.get(`/quizzes/course/${courseId}`).catch(() => ({ data: [] })),
        api.get(`/progress/course/${courseId}`).catch(() => ({ data: null })),
      ]);
      setCourse(c.data);
      setModules(m.data || []);
      setContents(cnt.data || []);
      setAssignments(a.data || []);
      setQuizzes(q.data || []);
      setProgressData(p.data);
      const firstVid = (cnt.data || []).find((x) => x.contentType === 'VIDEO');
      setSelectedVideo((prev) => prev || firstVid || null);

      if (p.data?.enrollment?.completionEligible) {
        try {
          const certsRes = await api.get('/certificates/my-certificates');
          const found = (certsRes.data || []).find((x) => Number(x.courseId) === Number(courseId));
          if (found) {
            setMyCert(found);
          } else {
            const gen = await api.post(`/certificates/generate/${courseId}`);
            setMyCert(gen.data);
            showToast(`Congratulations! Certificate ${gen.data.certificateCode} generated automatically!`, 'success');
          }
        } catch {
          // Will retry on next refresh
        }
      } else {
        setMyCert(null);
      }
    } catch (err) {
      showToast(extractError(err), 'danger');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { loadAll(); /* eslint-disable-next-line */ }, [courseId]);

  useEffect(() => {
    if (!activeQuiz || timeLeft <= 0) return;
    const t = setInterval(() => setTimeLeft((s) => Math.max(0, s - 1)), 1000);
    return () => clearInterval(t);
  }, [activeQuiz, timeLeft]);

  // Anti-tab-switch proctoring guard during active exam/quiz
  useEffect(() => {
    if (!activeQuiz) return;
    let lastViolation = 0;
    const handleViolation = () => {
      const now = Date.now();
      if (now - lastViolation < 1200) return; // debounce duplicate blur + visibility events
      lastViolation = now;
      const next = tabWarningsRef.current + 1;
      tabWarningsRef.current = next;
      setTabWarnings(next);
      setShowTabModal(true);
      if (next >= 3) {
        showToast('3 tab-switch violations detected! Auto-submitting your exam.', 'danger');
        setTimeout(() => submitQuizWithWarnings(next), 300);
      } else {
        showToast(`Warning ${next}/3: Do not switch tabs during the exam!`, 'warning');
      }
    };
    const onVis = () => { if (document.hidden) handleViolation(); };
    const onBlur = () => handleViolation();
    const onContext = (e) => { e.preventDefault(); showToast('Right-click is disabled during the exam.', 'warning'); };
    document.addEventListener('visibilitychange', onVis);
    window.addEventListener('blur', onBlur);
    document.addEventListener('contextmenu', onContext);
    return () => {
      document.removeEventListener('visibilitychange', onVis);
      window.removeEventListener('blur', onBlur);
      document.removeEventListener('contextmenu', onContext);
    };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [activeQuiz]);

  const markComplete = async (lessonId, autoLabel) => {
    try {
      await api.post(`/progress/course/${courseId}/lessons/${lessonId}/complete`);
      showToast(autoLabel ? `${autoLabel} automatically marked Completed!` : 'Lesson marked complete!');
      loadAll();
    } catch (err) { showToast(extractError(err), 'danger'); }
  };

  const findLessonForVideo = (video) => {
    if (!video) return null;
    if (video.lessonId) {
      for (const m of modules) {
        const hit = m.lessons?.find((l) => Number(l.id) === Number(video.lessonId));
        if (hit) return { module: m, lesson: hit };
      }
    }
    const modMatch = (video.originalFilename || video.title || '').match(/mod(?:ule)?\s*0?(\d+)/i);
    const targetIdx = modMatch ? Number(modMatch[1]) : Number(video.orderIndex || 0);
    const mod = modules.find((m) => Number(m.orderIndex) === targetIdx);
    if (mod && mod.lessons?.length) return { module: mod, lesson: mod.lessons[0] };
    return null;
  };

  const findVideoForModule = (module) => {
    const padded = String(module.orderIndex).padStart(2, '0');
    return contents.find((c) => c.contentType === 'VIDEO' && (
      Number(c.orderIndex) === Number(module.orderIndex) ||
      (c.originalFilename || '').toLowerCase().includes(`mod${padded}`)
    ));
  };

  const handleVideoEnded = async () => {
    const match = findLessonForVideo(selectedVideo);
    if (!match) {
      showToast('Video finished playing!', 'info');
      return;
    }
    const alreadyDone = completedIds.has(match.lesson.id);
    if (!alreadyDone) {
      await markComplete(match.lesson.id, `Module ${match.module.orderIndex}: ${match.lesson.title}`);
    } else {
      showToast(`Module ${match.module.orderIndex} is already marked Completed.`, 'info');
    }
  };

  const downloadCertPdf = async (cert) => {
    try {
      const res = await api.get(`/certificates/${cert.id}/download`, { responseType: 'blob' });
      const url = URL.createObjectURL(res.data);
      const a = document.createElement('a');
      a.href = url; a.download = `${cert.certificateCode}.pdf`; a.click();
      URL.revokeObjectURL(url);
    } catch (err) { showToast(extractError(err), 'danger'); }
  };

  const submitAssignment = async (e, assignmentId) => {
    e.preventDefault();
    try {
      const fd = new FormData();
      if (subTexts[assignmentId]) fd.append('submissionText', subTexts[assignmentId]);
      if (subFiles[assignmentId]) fd.append('file', subFiles[assignmentId]);
      await api.post(`/assignments/${assignmentId}/submit`, fd, {
        headers: { 'Content-Type': 'multipart/form-data' },
      });
      showToast('Assignment submitted successfully!');
      setSubTexts((prev) => ({ ...prev, [assignmentId]: '' }));
      setSubFiles((prev) => ({ ...prev, [assignmentId]: null }));
      loadAll();
    } catch (err) { showToast(extractError(err), 'danger'); }
  };

  const startQuiz = async (q) => {
    try {
      const { data } = await api.post(`/quizzes/${q.id}/start`);
      setActiveQuiz(data);
      setAnswers({});
      setQuizResult(null);
      setTabWarnings(0);
      tabWarningsRef.current = 0;
      setShowTabModal(false);
      setTimeLeft((data.durationMinutes || 15) * 60);
      showToast(`Attempt #${data.attemptNumber}: Questions & options freshly shuffled! Do not switch tabs.`, 'info');
    } catch (err) {
      showToast(extractError(err, 'Could not start quiz'), 'danger');
    }
  };

  const submitQuizWithWarnings = async (warningsCount = tabWarnings) => {
    if (!activeQuiz) return;
    try {
      const { data } = await api.post(`/quizzes/${activeQuiz.id}/submit`, {
        answers,
        attemptId: activeQuiz.attemptId,
        tabSwitchCount: warningsCount,
      });
      setQuizResult(data);
      setShowTabModal(false);
      showToast(
        data.status === 'AUTO_SUBMITTED_TAB_SWITCH'
          ? `Exam auto-submitted due to tab switching. Score: ${data.percentage}%`
          : data.passed ? `Passed with ${data.percentage}%!` : `Scored ${data.percentage}% — click Retake for new shuffled questions!`,
        data.passed ? 'success' : 'warning'
      );
      setActiveQuiz(null);
      loadAll();
    } catch (err) { showToast(extractError(err), 'danger'); }
  };

  const submitQuiz = () => submitQuizWithWarnings(tabWarnings);

  const resetCourseProgress = async () => {
    try {
      await api.post(`/enrollments/course/${courseId}/reset`);
      setShowResetModal(false);
      setQuizResult(null);
      setActiveQuiz(null);
      showToast('Course progress reset! All lessons, assignments, and quizzes cleared. Start fresh from 0%.');
      loadAll();
    } catch (err) { showToast(extractError(err), 'danger'); }
  };

  const downloadMaterial = async (item) => {
    try {
      const res = await api.get(`/content/download/${item.id}`, { responseType: 'blob' });
      const url = URL.createObjectURL(res.data);
      const a = document.createElement('a');
      a.href = url;
      a.download = item.originalFilename || `${item.title}`;
      a.click();
      URL.revokeObjectURL(url);
    } catch (err) {
      showToast(extractError(err), 'danger');
    }
  };

  const generateCertificate = async () => {
    try {
      const { data } = await api.post(`/certificates/generate/${courseId}`);
      showToast(`Certificate issued! ID: ${data.certificateCode}`);
      loadAll();
    } catch (err) { showToast(extractError(err), 'danger'); }
  };

  const submitFeedback = async (e) => {
    e.preventDefault();
    try {
      await api.post('/feedback', { courseId: Number(courseId), rating: Number(rating), reviewText });
      showToast('Thank you for your feedback!');
      setReviewText('');
    } catch (err) { showToast(extractError(err), 'danger'); }
  };

  if (loading) return <DashboardLayout links={STUDENT_LINKS}><LoadingSpinner /></DashboardLayout>;

  const enroll = progressData?.enrollment;
  const completedIds = new Set(progressData?.completedLessonIds || []);

  return (
    <DashboardLayout title={course?.title || 'Learning Studio'} links={STUDENT_LINKS}>
      {enroll && (
        <div className="iris-card p-3 mb-4">
          <div className="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-2">
            <div>
              <strong>Progress: {Number(enroll.overallProgressPct)}%</strong>
              <span className="text-muted small ms-2">
                Lessons {enroll.completedLessonsCount}/{enroll.totalLessons} •
                Assignments {enroll.assignmentsCompleted}/{enroll.totalAssignments} •
                Quizzes {enroll.quizzesPassed}/{enroll.totalQuizzes}
              </span>
            </div>
            <div className="d-flex flex-wrap gap-2">
              <button className="btn btn-outline-danger btn-sm" onClick={() => setShowResetModal(true)}>
                <i className="bi bi-arrow-counterclockwise me-1" />Reset Course
              </button>
              {myCert ? (
                <button className="btn btn-success btn-sm" onClick={() => downloadCertPdf(myCert)}>
                  <i className="bi bi-file-earmark-pdf me-1" />Download Certificate
                </button>
              ) : enroll.completionEligible ? (
                <button className="btn btn-success btn-sm" onClick={generateCertificate}>
                  <i className="bi bi-award me-1" />Claim Certificate
                </button>
              ) : (
                <span className="badge bg-light text-dark border d-flex align-items-center">
                  <i className="bi bi-lock me-1" />Complete all videos, assignments &amp; quizzes for certificate
                </span>
              )}
            </div>
          </div>
          <div className="progress" style={{ height: 10 }}>
            <div className={`progress-bar ${enroll.completionEligible ? 'bg-success' : 'bg-primary'}`} style={{ width: `${enroll.overallProgressPct}%` }} />
          </div>
          {myCert && (
            <div className="alert alert-success mt-3 mb-0 py-2 d-flex flex-wrap justify-content-between align-items-center gap-2">
              <span>
                <i className="bi bi-patch-check-fill me-2" />
                <strong>Course Completed!</strong> Certificate <code>{myCert.certificateCode}</code> was generated automatically.
              </span>
              <div className="d-flex gap-2">
                <Link to="/student/certificates" className="btn btn-sm btn-outline-success">View Certificates</Link>
                <button className="btn btn-sm btn-success" onClick={() => downloadCertPdf(myCert)}>Download PDF</button>
              </div>
            </div>
          )}
        </div>
      )}

      <ul className="nav nav-pills mb-4 gap-2">
        {[['lessons', 'Lessons & Content'], ['assignments', 'Assignments'], ['quizzes', 'Quizzes'], ['feedback', 'Feedback & Rating']].map(([k, lbl]) => (
          <li className="nav-item" key={k}>
            <button className={`nav-link ${activeTab === k ? 'active' : 'bg-white border'}`} onClick={() => setActiveTab(k)}>{lbl}</button>
          </li>
        ))}
      </ul>

      {activeTab === 'lessons' && (
        <div className="row g-4">
          <div className="col-lg-7">
            <div className="iris-card p-3 mb-4">
              <h5 className="fw-bold mb-2">Video Player & Materials</h5>
              {selectedVideo ? (
                <>
                  <video key={selectedVideo.id} controls onEnded={handleVideoEnded}
                         className="w-100 rounded-3 bg-dark" style={{ maxHeight: 340 }}
                         src={`${API_BASE.replace('/api', '')}${selectedVideo.streamUrl}`} />
                  <div className="mt-2 d-flex justify-content-between align-items-center flex-wrap gap-2">
                    <div>
                      <div className="fw-semibold">{selectedVideo.title}</div>
                      <div className="small text-muted">{selectedVideo.originalFilename} • Auto-completes when video finishes</div>
                    </div>
                    {(() => {
                      const match = findLessonForVideo(selectedVideo);
                      if (!match) return null;
                      return completedIds.has(match.lesson.id)
                        ? <span className="badge bg-success"><i className="bi bi-check-circle me-1" />Module {match.module.orderIndex} Completed</span>
                        : <span className="badge bg-primary-subtle text-primary">Watching marks Module {match.module.orderIndex} Complete</span>;
                    })()}
                  </div>
                </>
              ) : (
                <div className="bg-light rounded-3 p-4 text-center text-muted">
                  <i className="bi bi-play-btn fs-1 d-block mb-2" />
                  Select an uploaded video lesson to stream it here via HTTP Range requests.
                </div>
              )}
              {contents.length > 0 && (
                <div className="mt-3">
                  <h6 className="fw-bold">Uploaded Materials</h6>
                  <div className="list-group">
                    {contents.map((c) => (
                      <div key={c.id} className="list-group-item d-flex justify-content-between align-items-center gap-3">
                        <span className="small" style={{ minWidth: 0, overflowWrap: 'anywhere' }}>
                          <i className={`bi ${c.contentType === 'VIDEO' ? 'bi-camera-video text-primary' : 'bi-file-earmark-pdf text-danger'} me-2`} />
                          {c.title} <small className="text-muted">({c.originalFilename})</small>
                        </span>
                        <div className="d-flex gap-2 flex-shrink-0">
                          {c.contentType === 'VIDEO' && (
                            <button className="btn btn-sm btn-outline-primary" onClick={() => setSelectedVideo(c)}>Play</button>
                          )}
                          <button className="btn btn-sm btn-outline-secondary" onClick={() => downloadMaterial(c)}>Download</button>
                        </div>
                      </div>
                    ))}
                  </div>
                </div>
              )}
            </div>
          </div>

          <div className="col-lg-5">
            <div className="iris-card p-3">
              <h5 className="fw-bold mb-3">Modules &amp; Progress</h5>
              {modules.map((m) => {
                const modLessons = m.lessons || [];
                const modDone = modLessons.filter((l) => completedIds.has(l.id)).length;
                const modPct = modLessons.length ? Math.round((modDone * 100) / modLessons.length) : 0;
                const modVideo = findVideoForModule(m);
                return (
                  <div key={m.id} className="mb-3 p-2 border rounded-3">
                    <div className="d-flex justify-content-between align-items-center mb-1">
                      <div className="fw-semibold text-primary small text-uppercase">Module {m.orderIndex}: {m.title}</div>
                      <span className={`badge ${modPct === 100 ? 'bg-success' : 'bg-light text-dark border'}`}>
                        {modPct === 100 ? 'Completed' : `${modDone}/${modLessons.length}`}
                      </span>
                    </div>
                    <div className="progress mb-2" style={{ height: 5 }}>
                      <div className={`progress-bar ${modPct === 100 ? 'bg-success' : 'bg-primary'}`} style={{ width: `${modPct}%` }} />
                    </div>
                    {modLessons.map((l) => {
                      const done = completedIds.has(l.id);
                      return (
                        <div key={l.id} className="d-flex justify-content-between align-items-center gap-2 pt-1">
                          <div className="small">
                            <i className={`bi ${done ? 'bi-check-circle-fill text-success' : 'bi-circle text-secondary'} me-2`} />
                            {l.title}
                          </div>
                          <div className="d-flex gap-1 flex-shrink-0">
                            {modVideo && (
                              <button className="btn btn-sm btn-outline-primary"
                                      onClick={() => setSelectedVideo(modVideo)}>
                                Watch
                              </button>
                            )}
                            <span className={`badge align-self-center ${done ? 'bg-success' : 'bg-secondary-subtle text-secondary'}`}>
                              {done ? 'Done' : 'Pending'}
                            </span>
                          </div>
                        </div>
                      );
                    })}
                  </div>
                );
              })}
            </div>
          </div>
        </div>
      )}

      {activeTab === 'assignments' && (
        <div className="row g-4">
          {assignments.length === 0 ? <p className="text-muted">No assignments posted yet.</p> : assignments.map((a) => (
            <div className="col-md-6" key={a.id}>
              <div className="iris-card p-4 h-100 d-flex flex-column">
                <div className="d-flex justify-content-between align-items-start gap-2 mb-1">
                  <h5 className="fw-bold mb-0">{a.title}</h5>
                  <span className={`badge ${a.required ? 'bg-primary' : 'bg-secondary'}`}>{a.required ? 'Required' : 'Practice'}</span>
                </div>
                <p className="small text-muted flex-grow-1">{a.description}</p>
                <div className="small mb-3">
                  <span className="badge bg-light text-dark border me-2">Max Marks: {a.maxMarks}</span>
                  <span className="badge bg-light text-dark border">Types: {a.allowedFileTypes}</span>
                </div>
                <form onSubmit={(e) => submitAssignment(e, a.id)}>
                  <textarea className="form-control mb-2" rows={3} placeholder="Write submission notes or paste solution summary..."
                            value={subTexts[a.id] || ''} onChange={(e) => setSubTexts((p) => ({ ...p, [a.id]: e.target.value }))} />
                  <input type="file" className="form-control mb-3"
                         onChange={(e) => setSubFiles((p) => ({ ...p, [a.id]: e.target.files?.[0] || null }))} />
                  <button className="btn btn-iris btn-sm" type="submit">Submit Assignment</button>
                </form>
              </div>
            </div>
          ))}
        </div>
      )}

      {showResetModal && (
        <div className="modal d-block" style={{ background: 'rgba(15,23,42,0.65)' }} role="dialog" aria-modal="true">
          <div className="modal-dialog modal-dialog-centered">
            <div className="modal-content rounded-4 border-0 shadow">
              <div className="modal-header border-0 pb-0">
                <h5 className="modal-title fw-bold text-danger"><i className="bi bi-arrow-counterclockwise me-2" />Reset Course Progress?</h5>
                <button className="btn-close" onClick={() => setShowResetModal(false)} />
              </div>
              <div className="modal-body">
                <p className="mb-0">This will clear all completed lessons, assignment submissions, and quiz attempts for <strong>{course?.title}</strong> so you can start again from <strong>0%</strong>.</p>
              </div>
              <div className="modal-footer border-0">
                <button className="btn btn-outline-secondary" onClick={() => setShowResetModal(false)}>Cancel</button>
                <button className="btn btn-danger" onClick={resetCourseProgress}>Yes, Reset Course</button>
              </div>
            </div>
          </div>
        </div>
      )}

      {showTabModal && activeQuiz && (
        <div className="modal d-block" style={{ background: 'rgba(185,28,28,0.72)' }} role="dialog" aria-modal="true">
          <div className="modal-dialog modal-dialog-centered">
            <div className="modal-content rounded-4 border-2 border-danger shadow">
              <div className="modal-header bg-danger text-white rounded-top-4">
                <h5 className="modal-title fw-bold"><i className="bi bi-exclamation-triangle-fill me-2" />Anti-Tab-Switch Warning ({tabWarnings}/3)</h5>
              </div>
              <div className="modal-body">
                <p className="fw-semibold mb-2">You left the exam window or switched tabs!</p>
                <p className="text-muted small mb-0">
                  Do <strong>NOT</strong> switch browser tabs, minimize, or leave this page while writing the exam.
                  {tabWarnings >= 3
                    ? ' You have reached 3 violations. Your exam is being auto-submitted.'
                    : ` Remaining warnings before automatic submission: ${3 - tabWarnings}.`}
                </p>
              </div>
              <div className="modal-footer border-0">
                <button className="btn btn-danger px-4" onClick={() => setShowTabModal(false)}>Return to Exam</button>
              </div>
            </div>
          </div>
        </div>
      )}

      {activeTab === 'quizzes' && (
        <div>
          {quizResult && (
            <div className={`alert ${quizResult.passed ? 'alert-success' : 'alert-warning'} d-flex flex-wrap justify-content-between align-items-center gap-2`}>
              <div>
                <strong>Quiz Result:</strong> {quizResult.scoreMarks}/{quizResult.totalMarks} ({quizResult.percentage}%) — {quizResult.passed ? 'PASSED' : 'NEEDS RETRY'}
                {quizResult.tabSwitchCount > 0 && (
                  <span className="badge bg-danger ms-2">Tab Switches: {quizResult.tabSwitchCount}</span>
                )}
              </div>
              <span className="small text-muted">Retaking loads freshly shuffled questions &amp; options!</span>
            </div>
          )}
          {activeQuiz ? (
            <div className="iris-card p-4">
              <div className="alert alert-warning py-2 small d-flex align-items-center gap-2 mb-3">
                <i className="bi bi-shield-exclamation fs-5" />
                <span><strong>Exam Proctoring Active:</strong> Do not switch tabs or leave this window. 3 tab switches will automatically submit your quiz.</span>
              </div>
              <div className="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
                <div>
                  <h4 className="fw-bold mb-0">{activeQuiz.title}</h4>
                  <small className="text-muted">Attempt #{activeQuiz.attemptNumber || 1} • Questions &amp; options shuffled</small>
                </div>
                <div className="d-flex gap-2 align-items-center">
                  <span className={`badge fs-6 ${tabWarnings > 0 ? 'bg-warning text-dark' : 'bg-light text-dark border'}`}>
                    <i className="bi bi-eye me-1" />Tab Warnings: {tabWarnings}/3
                  </span>
                  <span className="badge bg-danger fs-6">
                    <i className="bi bi-stopwatch me-1" />
                    {Math.floor(timeLeft / 60)}:{String(timeLeft % 60).padStart(2, '0')}
                  </span>
                </div>
              </div>
              {activeQuiz.questions?.map((q, idx) => (
                <div key={q.id} className="mb-4 pb-3 border-bottom">
                  <div className="fw-semibold mb-2">{idx + 1}. {q.questionText} ({q.marks} pts)</div>
                  {['A', 'B', 'C', 'D'].map((opt) => (
                    <div className="form-check" key={opt}>
                      <input className="form-check-input" type="radio" name={`q-${q.id}`} id={`q-${q.id}-${opt}`}
                             checked={answers[String(q.id)] === opt}
                             onChange={() => setAnswers({ ...answers, [String(q.id)]: opt })} />
                      <label className="form-check-label" htmlFor={`q-${q.id}-${opt}`}>
                        <strong>{opt}.</strong> {q[`option${opt}`]}
                      </label>
                    </div>
                  ))}
                </div>
              ))}
              <button className="btn btn-iris px-4" onClick={submitQuiz}>Submit Quiz</button>
              <button className="btn btn-outline-secondary ms-2" onClick={() => setActiveQuiz(null)}>Cancel</button>
            </div>
          ) : (
            <div className="row g-4">
              {quizzes.map((q) => (
                <div className="col-md-6" key={q.id}>
                  <div className="iris-card p-4 h-100 d-flex flex-column">
                    <div className="d-flex justify-content-between align-items-start gap-2 mb-1">
                      <h5 className="fw-bold mb-0">{q.title}</h5>
                      <span className={`badge ${q.required ? 'bg-primary' : 'bg-secondary'}`}>{q.required ? 'Required' : 'Practice'}</span>
                    </div>
                    <p className="small text-muted flex-grow-1">{q.description}</p>
                    <div className="small mb-3">
                      <span className="badge bg-light text-dark border me-2">Bank: {q.questions?.length || 0} Qs</span>
                      <span className="badge bg-light text-dark border me-2">{q.durationMinutes} min</span>
                      <span className="badge bg-light text-dark border">Pass: {q.passingPercentage}%</span>
                    </div>
                    <button className="btn btn-iris btn-sm align-self-start" onClick={() => startQuiz(q)}>
                      <i className="bi bi-shuffle me-1" />Start / Rewrite Quiz
                    </button>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      )}

      {activeTab === 'feedback' && (
        <div className="iris-card p-4" style={{ maxWidth: 600 }}>
          <h5 className="fw-bold mb-3">Rate & Review This Course</h5>
          <form onSubmit={submitFeedback}>
            <div className="mb-3">
              <label className="form-label fw-medium">Rating (1–5)</label>
              <select className="form-select" value={rating} onChange={(e) => setRating(e.target.value)}>
                <option value={5}>5 Stars — Excellent</option>
                <option value={4}>4 Stars — Very Good</option>
                <option value={3}>3 Stars — Good</option>
                <option value={2}>2 Stars — Fair</option>
                <option value={1}>1 Star — Needs Improvement</option>
              </select>
            </div>
            <div className="mb-3">
              <label className="form-label fw-medium">Your Review</label>
              <textarea className="form-control" rows={4} required placeholder="Share what you learned..."
                        value={reviewText} onChange={(e) => setReviewText(e.target.value)} />
            </div>
            <button className="btn btn-iris" type="submit">Submit Feedback</button>
          </form>
        </div>
      )}
    </DashboardLayout>
  );
}

export function StudentCertificatesPage() {
  const [certs, setCerts] = useState([]);
  const [loading, setLoading] = useState(true);
  const { showToast } = useToast();

  useEffect(() => {
    api.get('/certificates/my-certificates').then((r) => setCerts(r.data || [])).finally(() => setLoading(false));
  }, []);

  const downloadPdf = async (cert) => {
    try {
      const res = await api.get(`/certificates/${cert.id}/download`, { responseType: 'blob' });
      const url = URL.createObjectURL(res.data);
      const a = document.createElement('a');
      a.href = url; a.download = `${cert.certificateCode}.pdf`; a.click();
      URL.revokeObjectURL(url);
    } catch (err) { showToast(extractError(err), 'danger'); }
  };

  return (
    <DashboardLayout title="My Certificates" links={STUDENT_LINKS}>
      {loading ? <LoadingSpinner /> : certs.length === 0 ? (
        <EmptyState icon="bi-award" title="No certificates yet" description="Complete all mandatory lessons, assignments, and quizzes in a course to earn a verified PDF certificate." />
      ) : (
        <div className="row g-4">
          {certs.map((c) => (
            <div className="col-md-6" key={c.id}>
              <div className="iris-card p-4 border-start border-4 border-primary">
                <div className="d-flex justify-content-between align-items-start mb-2">
                  <div>
                    <h5 className="fw-bold mb-1">{c.courseTitle}</h5>
                    <div className="small text-muted">Instructor: {c.instructorName}</div>
                  </div>
                  <i className="bi bi-patch-check-fill text-success fs-3" />
                </div>
                <div className="small mb-3">
                  <div><strong>Certificate ID:</strong> <code>{c.certificateCode}</code></div>
                  <div><strong>Issued:</strong> {c.issueDate} • <strong>Score:</strong> {c.completionScore}%</div>
                </div>
                <button className="btn btn-iris btn-sm" onClick={() => downloadPdf(c)}>
                  <i className="bi bi-file-earmark-pdf me-1" />Download PDF
                </button>
              </div>
            </div>
          ))}
        </div>
      )}
    </DashboardLayout>
  );
}
