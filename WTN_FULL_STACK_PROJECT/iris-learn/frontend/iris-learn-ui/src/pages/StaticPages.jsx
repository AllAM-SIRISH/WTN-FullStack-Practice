import React, { useState } from 'react';
import api, { extractError } from '../api/client';

export function VerifyCertificatePage() {
  const [code, setCode] = useState('');
  const [result, setResult] = useState(null);
  const [error, setError] = useState('');

  const verify = async (e) => {
    e.preventDefault();
    setError('');
    setResult(null);
    try {
      const { data } = await api.get(`/certificates/verify/${encodeURIComponent(code.trim())}`);
      setResult(data);
    } catch (err) {
      setError(extractError(err, 'Certificate not found'));
    }
  };

  return (
    <div className="container py-5">
      <div className="row justify-content-center">
        <div className="col-md-7">
          <div className="iris-card p-5 text-center">
            <i className="bi bi-patch-check-fill text-primary fs-1 mb-2 d-block" />
            <h2 className="fw-bold">Verify Certificate</h2>
            <p className="text-muted">Enter a unique Iris Learn Certificate ID (e.g., <code>IRIS-2026-AB12CD34</code>).</p>
            <form onSubmit={verify} className="input-group input-group-lg mb-4">
              <input className="form-control" placeholder="IRIS-2026-XXXXXXXX" required value={code} onChange={(e) => setCode(e.target.value)} />
              <button className="btn btn-iris px-4" type="submit">Verify</button>
            </form>
            {error && <div className="alert alert-danger">{error}</div>}
            {result?.valid && (
              <div className="alert alert-success text-start">
                <h5 className="fw-bold mb-2"><i className="bi bi-check-circle-fill me-2" />Valid Certificate</h5>
                <div><strong>Student:</strong> {result.studentName}</div>
                <div><strong>Course:</strong> {result.courseTitle}</div>
                <div><strong>Instructor:</strong> {result.instructorName}</div>
                <div><strong>Score:</strong> {result.completionScore}%</div>
                <div><strong>Issue Date:</strong> {result.issueDate}</div>
                <div><strong>Certificate ID:</strong> <code>{result.certificateCode}</code></div>
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}

export function AboutPage() {
  return (
    <div className="container py-5">
      <div className="iris-card p-5">
        <h2 className="fw-bold mb-3">About Iris Learn</h2>
        <p className="lead text-muted">
          Iris Learn is a full-stack Learning Management System engineered with an industry-standard microservices architecture.
        </p>
        <div className="row g-4 mt-2">
          {[
            ['10 Microservices', 'Eureka Discovery, Spring Cloud Gateway, Auth, User, Course, Enrollment, Content, Assessment, Certificate & Notification services.'],
            ['Data Ownership', 'Strict database-per-service architecture on MySQL 8 with transactional outbox event publishing.'],
            ['Real-Time Events', 'Apache Kafka connects enrollment, assessments, certificates, and in-app notifications asynchronously.'],
            ['Security First', 'JWT authentication, refresh token rotation, BCrypt hashing, RBAC, and strict resource ownership checks.'],
          ].map(([t, d]) => (
            <div className="col-md-6" key={t}>
              <div className="p-3 border rounded-3 h-100">
                <h5 className="fw-bold text-primary">{t}</h5>
                <p className="text-muted small mb-0">{d}</p>
              </div>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}

export function ContactPage() {
  return (
    <div className="container py-5">
      <div className="iris-card p-5">
        <h2 className="fw-bold mb-3">Help & Support</h2>
        <p className="text-muted">Need help setting up or demonstrating Iris Learn? Check the repository guides:</p>
        <ul>
          <li><code>INSTALLATION_GUIDE.md</code> — Step-by-step local & Docker setup</li>
          <li><code>USER_MANUAL.md</code> — Student, Instructor, and Admin walkthroughs</li>
          <li><code>TROUBLESHOOTING.md</code> — Common MySQL, Kafka, Eureka, and CORS fixes</li>
          <li><code>DEMO_SCRIPT.md</code> — Complete end-to-end presentation script</li>
        </ul>
      </div>
    </div>
  );
}
