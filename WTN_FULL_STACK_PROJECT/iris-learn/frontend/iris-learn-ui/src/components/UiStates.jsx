import React from 'react';

export function LoadingSpinner({ label = 'Loading...' }) {
  return (
    <div className="text-center py-5 text-muted">
      <div className="spinner-border text-primary mb-2" role="status" />
      <div className="small">{label}</div>
    </div>
  );
}

export function EmptyState({ icon = 'bi-inbox', title, description, action }) {
  return (
    <div className="iris-card p-5 text-center">
      <i className={`bi ${icon} fs-1 text-secondary mb-2 d-block`} />
      <h5 className="fw-bold">{title}</h5>
      <p className="text-muted small mb-3">{description}</p>
      {action}
    </div>
  );
}
