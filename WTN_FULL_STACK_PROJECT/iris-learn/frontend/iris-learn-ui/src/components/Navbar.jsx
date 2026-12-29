import React from 'react';
import { Link, NavLink, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function Navbar() {
  const { user, logout, hasRole } = useAuth();
  const navigate = useNavigate();

  const dashboardPath = hasRole('ROLE_ADMIN')
    ? '/admin'
    : hasRole('ROLE_INSTRUCTOR')
    ? '/instructor'
    : '/student';

  const handleLogout = async () => {
    await logout();
    navigate('/');
  };

  return (
    <nav className="navbar navbar-expand-lg navbar-light bg-white border-bottom sticky-top" style={{ minHeight: 64 }}>
      <div className="container-fluid px-4">
        <Link className="navbar-brand fw-bold d-flex align-items-center gap-2" to="/">
          <span className="d-inline-flex align-items-center justify-content-center rounded-3 text-white"
                style={{ width: 34, height: 34, background: 'linear-gradient(135deg,#4338ca,#0ea5e9)' }}>
            <i className="bi bi-mortarboard-fill" />
          </span>
          <span style={{ color: '#0f172a' }}>Iris<span style={{ color: '#4338ca' }}>Learn</span></span>
        </Link>

        <button className="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#irisNav" aria-label="Toggle navigation">
          <span className="navbar-toggler-icon" />
        </button>

        <div className="collapse navbar-collapse" id="irisNav">
          <ul className="navbar-nav me-auto mb-2 mb-lg-0 ms-lg-3">
            <li className="nav-item"><NavLink className="nav-link" to="/courses">Courses</NavLink></li>
            <li className="nav-item"><NavLink className="nav-link" to="/verify">Verify Certificate</NavLink></li>
            <li className="nav-item"><NavLink className="nav-link" to="/about">About</NavLink></li>
            <li className="nav-item"><NavLink className="nav-link" to="/contact">Help</NavLink></li>
          </ul>

          <div className="d-flex align-items-center gap-2">
            {!user ? (
              <>
                <Link to="/login" className="btn btn-outline-secondary btn-sm px-3">Log in</Link>
                <Link to="/register" className="btn btn-iris btn-sm px-3">Get Started</Link>
              </>
            ) : (
              <>
                <Link to={dashboardPath} className="btn btn-outline-primary btn-sm px-3">
                  <i className="bi bi-grid-1x2-fill me-1" /> Dashboard
                </Link>
                <span className="badge bg-light text-dark border px-2 py-2 d-none d-md-inline">
                  <i className="bi bi-person-circle me-1 text-primary" />{user.fullName}
                </span>
                <button className="btn btn-outline-danger btn-sm" onClick={handleLogout}>
                  <i className="bi bi-box-arrow-right me-1" />Logout
                </button>
              </>
            )}
          </div>
        </div>
      </div>
    </nav>
  );
}
