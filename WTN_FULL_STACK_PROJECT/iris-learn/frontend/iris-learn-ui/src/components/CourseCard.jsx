import React from 'react';
import { Link } from 'react-router-dom';

const FALLBACK_THUMB = 'https://images.unsplash.com/photo-1516321318423-f06f85e504b3?w=800&q=80';

export default function CourseCard({ course }) {
  return (
    <div className="iris-card course-card h-100 d-flex flex-column overflow-hidden">
      <img
        src={course.thumbnailUrl || FALLBACK_THUMB}
        alt={course.title}
        className="course-thumb"
        onError={(e) => { e.currentTarget.src = FALLBACK_THUMB; }}
      />
      <div className="p-3 d-flex flex-column flex-grow-1">
        <div className="d-flex justify-content-between align-items-center mb-2">
          <span className="badge bg-primary-subtle text-primary rounded-pill">{course.category}</span>
          <span className="badge bg-light text-dark border">{course.level}</span>
        </div>
        <h5 className="fw-bold mb-1">{course.title}</h5>
        <p className="text-muted small flex-grow-1 mb-2">{course.subtitle || course.description?.slice(0, 95) + '...'}</p>
        <div className="d-flex align-items-center justify-content-between small text-muted mb-3">
          <span><i className="bi bi-person me-1" />{course.instructorName}</span>
          <span><i className="bi bi-clock me-1" />{course.durationHours}h</span>
        </div>
        <div className="d-flex align-items-center justify-content-between pt-2 border-top">
          <div className="small">
            <i className="bi bi-star-fill text-warning me-1" />
            <strong>{Number(course.averageRating || 0).toFixed(1)}</strong>
            <span className="text-muted ms-1">({course.ratingCount || 0})</span>
          </div>
          <Link to={`/courses/${course.id}`} className="btn btn-iris btn-sm px-3">View Course</Link>
        </div>
      </div>
    </div>
  );
}
