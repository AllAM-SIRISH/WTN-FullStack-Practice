import React from 'react';
import { Navigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function ProtectedRoute({ roles, children }) {
  const { user } = useAuth();
  if (!user) return <Navigate to="/login" replace />;
  if (roles && !roles.some((r) => user.roles?.includes(r))) {
    return (
      <div className="container py-5">
        <div className="iris-card p-5 text-center">
          <i className="bi bi-shield-lock text-danger fs-1 mb-3 d-block" />
          <h3>Access Denied</h3>
          <p className="text-muted">You do not have permission to access this page.</p>
        </div>
      </div>
    );
  }
  return children;
}
