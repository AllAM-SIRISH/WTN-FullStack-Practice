import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import api from '../api/client';
import CourseCard from '../components/CourseCard';

export default function LandingPage() {
  const [courses, setCourses] = useState([]);

  useEffect(() => {
    api.get('/courses?size=3')
      .then((res) => setCourses(res.data?.content || []))
      .catch(() => setCourses([]));
  }, []);

  return (
    <div>
      <section className="iris-hero py-5">
        <div className="container py-5">
          <div className="row align-items-center g-5">
            <div className="col-lg-7">
              <span className="badge bg-white bg-opacity-10 border border-light border-opacity-25 text-white rounded-pill px-3 py-2 mb-3">
                <i className="bi bi-stars me-1 text-warning" /> Microservices Learning Platform
              </span>
              <h1 className="display-4 fw-bold mb-3">
                Elevate Your Skills with <span style={{ color: '#38bdf8' }}>Iris Learn</span>
              </h1>
              <p className="lead text-white-50 mb-4">
                An industry-grade Learning Management System uniting instructors, students, and administrators
                with structured courses, HD video streaming, automated quizzes, real-time Kafka notifications,
                and verified PDF certificates.
              </p>
              <div className="d-flex flex-wrap gap-3">
                <Link to="/courses" className="btn btn-light btn-lg fw-semibold px-4 text-primary">
                  <i className="bi bi-compass me-2" />Explore Courses
                </Link>
                <Link to="/register/instructor" className="btn btn-outline-light btn-lg px-4">
                  <i className="bi bi-easel me-2" />Teach on Iris Learn
                </Link>
              </div>
              <div className="d-flex flex-wrap gap-4 mt-5 text-white-50 small">
                <span><i className="bi bi-check-circle-fill text-success me-1" />10 Spring Boot Microservices</span>
                <span><i className="bi bi-check-circle-fill text-success me-1" />MySQL 8 Database-per-Service</span>
                <span><i className="bi bi-check-circle-fill text-success me-1" />Apache Kafka Event Bus</span>
              </div>
            </div>
            <div className="col-lg-5">
              <div className="bg-white bg-opacity-10 border border-light border-opacity-25 rounded-4 p-4 backdrop-blur">
                <h5 className="fw-bold mb-3"><i className="bi bi-lightning-charge-fill text-warning me-2" />Featured Learning Path</h5>
                <div className="bg-dark bg-opacity-50 rounded-3 p-3 mb-3">
                  <div className="fw-semibold text-white">Java Programming Fundamentals</div>
                  <div className="small text-white-50 mb-2">10 Modules • OOP • Exceptions • Collections</div>
                  <div className="progress" style={{ height: 6 }}>
                    <div className="progress-bar bg-info" style={{ width: '78%' }} />
                  </div>
                </div>
                <div className="row g-2 text-center">
                  <div className="col-4"><div className="bg-dark bg-opacity-50 rounded-3 p-2"><div className="fw-bold fs-5">10</div><div className="small text-white-50">Modules</div></div></div>
                  <div className="col-4"><div className="bg-dark bg-opacity-50 rounded-3 p-2"><div className="fw-bold fs-5">PDF</div><div className="small text-white-50">Certificates</div></div></div>
                  <div className="col-4"><div className="bg-dark bg-opacity-50 rounded-3 p-2"><div className="fw-bold fs-5">JWT</div><div className="small text-white-50">Secured</div></div></div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </section>

      <section className="container py-5">
        <div className="row g-4 mb-5">
          {[
            { icon: 'bi-camera-video-fill', title: 'Video & PDF Studio', desc: 'HTTP Range video streaming and authorized learning material downloads.' },
            { icon: 'bi-ui-checks-grid', title: 'Smart Assessments', desc: 'Timed online MCQ quizzes with instant auto-grading and assignment reviews.' },
            { icon: 'bi-patch-check-fill', title: 'Verified Certificates', desc: 'Automatically generated PDF certificates with public verification IDs.' },
            { icon: 'bi-bell-fill', title: 'Event-Driven Alerts', desc: 'Real-time in-app notifications powered by Apache Kafka domain events.' },
          ].map((f) => (
            <div className="col-md-6 col-lg-3" key={f.title}>
              <div className="iris-card p-4 h-100">
                <i className={`bi ${f.icon} fs-2 text-primary mb-2 d-block`} />
                <h6 className="fw-bold">{f.title}</h6>
                <p className="text-muted small mb-0">{f.desc}</p>
              </div>
            </div>
          ))}
        </div>

        <div className="d-flex justify-content-between align-items-center mb-4">
          <div>
            <h2 className="fw-bold mb-1">Featured Courses</h2>
            <p className="text-muted mb-0">Start learning with structured, project-driven curricula.</p>
          </div>
          <Link to="/courses" className="btn btn-outline-primary">Browse All Courses</Link>
        </div>
        <div className="row g-4">
          {courses.length > 0 ? courses.map((c) => (
            <div className="col-md-6 col-lg-4" key={c.id}><CourseCard course={c} /></div>
          )) : (
            <div className="col-12">
              <div className="iris-card p-4 text-center text-muted">
                Connect the API Gateway (<code>http://localhost:8080</code>) to browse live courses from MySQL.
              </div>
            </div>
          )}
        </div>
      </section>
    </div>
  );
}
