import React, { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import api, { extractError } from '../api/client';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import { LoadingSpinner } from '../components/UiStates';

export default function CourseDetailPage() {
  const { id } = useParams();
  const { user, hasRole } = useAuth();
  const { showToast } = useToast();
  const navigate = useNavigate();

  const [course, setCourse] = useState(null);
  const [modules, setModules] = useState([]);
  const [feedback, setFeedback] = useState({ averageRating: 0, ratingCount: 0, reviews: [] });
  const [enrolled, setEnrolled] = useState(false);
  const [loading, setLoading] = useState(true);
  const [enrolling, setEnrolling] = useState(false);

  useEffect(() => {
    setLoading(true);
    Promise.all([
      api.get(`/courses/${id}`),
      api.get(`/courses/${id}/modules`),
      api.get(`/feedback/course/${id}`),
    ])
      .then(([c, m, f]) => {
        setCourse(c.data);
        setModules(m.data || []);
        setFeedback(f.data || { averageRating: 0, ratingCount: 0, reviews: [] });
      })
      .catch((err) => showToast(extractError(err), 'danger'))
      .finally(() => setLoading(false));

    if (user && hasRole('ROLE_STUDENT')) {
      api.get(`/enrollments/check?courseId=${id}&studentId=${user.id}`)
        .then((r) => setEnrolled(Boolean(r.data?.enrolled)))
        .catch(() => {});
    }
  }, [id, user, hasRole, showToast]);

  const handleEnroll = async () => {
    if (!user) {
      navigate('/login');
      return;
    }
    setEnrolling(true);
    try {
      await api.post('/enrollments', { courseId: Number(id) });
      setEnrolled(true);
      showToast('Enrolled successfully! Opening learning studio.');
      navigate(`/student/courses/${id}`);
    } catch (err) {
      showToast(extractError(err), 'danger');
    } finally {
      setEnrolling(false);
    }
  };

  if (loading) return <LoadingSpinner label="Loading course details..." />;
  if (!course) return <div className="container py-5"><div className="alert alert-warning">Course not found.</div></div>;

  return (
    <div className="container py-5">
      <div className="row g-4">
        <div className="col-lg-8">
          <div className="iris-card p-4 mb-4">
            <div className="d-flex gap-2 mb-2">
              <span className="badge bg-primary-subtle text-primary">{course.category}</span>
              <span className="badge bg-light text-dark border">{course.level}</span>
              <span className="badge bg-success-subtle text-success">{course.status}</span>
            </div>
            <h1 className="fw-bold mb-2">{course.title}</h1>
            <p className="lead text-muted">{course.subtitle}</p>
            <div className="d-flex flex-wrap gap-4 small text-muted mb-3">
              <span><i className="bi bi-person-fill me-1 text-primary" />{course.instructorName}</span>
              <span><i className="bi bi-clock-fill me-1 text-primary" />{course.durationHours} hours</span>
              <span><i className="bi bi-collection-play-fill me-1 text-primary" />{course.moduleCount} modules • {course.lessonCount} lessons</span>
              <span><i className="bi bi-star-fill text-warning me-1" />{Number(feedback.averageRating || 0).toFixed(1)} ({feedback.ratingCount} reviews)</span>
            </div>
            <hr />
            <h5 className="fw-bold">About this course</h5>
            <p style={{ whiteSpace: 'pre-line' }}>{course.description}</p>
            {course.learningObjectives && (
              <>
                <h5 className="fw-bold mt-4">Learning Objectives</h5>
                <p style={{ whiteSpace: 'pre-line' }}>{course.learningObjectives}</p>
              </>
            )}
          </div>

          <div className="iris-card p-4 mb-4">
            <h4 className="fw-bold mb-3">Course Syllabus</h4>
            <div className="accordion" id="syllabusAcc">
              {modules.map((m, idx) => (
                <div className="accordion-item" key={m.id}>
                  <h2 className="accordion-header">
                    <button className={`accordion-button ${idx > 0 ? 'collapsed' : ''}`} type="button"
                            data-bs-toggle="collapse" data-bs-target={`#mod-${m.id}`}>
                      <span className="fw-semibold me-2">Module {m.orderIndex}: {m.title}</span>
                      <span className="badge bg-light text-dark ms-auto me-2">{m.lessons?.length || 0} lessons</span>
                    </button>
                  </h2>
                  <div id={`mod-${m.id}`} className={`accordion-collapse collapse ${idx === 0 ? 'show' : ''}`} data-bs-parent="#syllabusAcc">
                    <div className="accordion-body">
                      <p className="small text-muted mb-2">{m.description}</p>
                      <ul className="list-group list-group-flush">
                        {m.lessons?.map((l) => (
                          <li key={l.id} className="list-group-item px-0 d-flex justify-content-between align-items-center">
                            <span>
                              <i className={`bi ${l.lessonType === 'PDF' ? 'bi-file-earmark-pdf text-danger' : 'bi-play-circle text-primary'} me-2`} />
                              {l.title}
                            </span>
                            <span className="small text-muted">{l.durationMins} min</span>
                          </li>
                        ))}
                      </ul>
                    </div>
                  </div>
                </div>
              ))}
            </div>
          </div>

          <div className="iris-card p-4">
            <h4 className="fw-bold mb-3">Student Reviews ({feedback.ratingCount})</h4>
            {feedback.reviews?.length === 0 ? (
              <p className="text-muted mb-0">No reviews yet. Be the first to review after enrolling!</p>
            ) : (
              feedback.reviews.map((r) => (
                <div key={r.id} className="border-bottom pb-3 mb-3">
                  <div className="d-flex justify-content-between">
                    <strong>{r.studentName}</strong>
                    <span className="text-warning">{'★'.repeat(r.rating)}{'☆'.repeat(5 - r.rating)}</span>
                  </div>
                  <p className="text-muted small mb-0 mt-1">{r.reviewText}</p>
                </div>
              ))
            )}
          </div>
        </div>

        <div className="col-lg-4">
          <div className="iris-card p-4 sticky-top" style={{ top: 88 }}>
            <img src={course.thumbnailUrl || 'https://images.unsplash.com/photo-1516321318423-f06f85e504b3?w=800&q=80'}
                 alt={course.title} className="w-100 rounded-3 mb-3" style={{ height: 180, objectFit: 'cover' }} />
            <div className="d-flex justify-content-between align-items-center mb-3">
              <span className="fs-4 fw-bold text-success">FREE</span>
              <span className="badge bg-primary-subtle text-primary">Pass: {course.passingPercentage}%</span>
            </div>
            {enrolled ? (
              <Link to={`/student/courses/${course.id}`} className="btn btn-iris w-100 btn-lg">
                <i className="bi bi-play-fill me-1" />Continue Learning
              </Link>
            ) : hasRole('ROLE_INSTRUCTOR') || hasRole('ROLE_ADMIN') ? (
              <Link to={`/instructor/courses/${course.id}`} className="btn btn-outline-primary w-100 btn-lg">
                Manage Course
              </Link>
            ) : (
              <button className="btn btn-iris w-100 btn-lg" disabled={enrolling} onClick={handleEnroll}>
                {enrolling ? 'Enrolling...' : 'Enroll Now'}
              </button>
            )}
            <ul className="list-unstyled small text-muted mt-4 mb-0">
              <li className="mb-2"><i className="bi bi-check2-circle text-success me-2" />Full syllabus access & downloads</li>
              <li className="mb-2"><i className="bi bi-check2-circle text-success me-2" />Hands-on assignments & graded quizzes</li>
              <li><i className="bi bi-check2-circle text-success me-2" />Verified PDF completion certificate</li>
            </ul>
          </div>
        </div>
      </div>
    </div>
  );
}
