import React from 'react';
import { NavLink } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function DashboardLayout({ title, links, children }) {
  const { user } = useAuth();
  const roleLabel = user?.roles?.[0]?.replace('ROLE_', '') || 'USER';

  return (
    <div className="d-flex flex-column flex-lg-row">
      <aside className="iris-sidebar p-3 flex-shrink-0">
        <div className="mb-4 px-2 pt-1">
          <div className="text-uppercase small text-secondary fw-semibold mb-1">{roleLabel} Workspace</div>
          <div className="fw-semibold text-white text-truncate">{user?.fullName}</div>
          <div className="small text-secondary text-truncate">{user?.email}</div>
        </div>
        <nav className="nav flex-column">
          {links.map((item) => (
            <NavLink key={item.to} to={item.to} end={item.end} className="nav-link">
              <i className={`bi ${item.icon}`} />
              <span>{item.label}</span>
            </NavLink>
          ))}
        </nav>
      </aside>
      <main className="flex-grow-1 p-4" style={{ minWidth: 0 }}>
        {title && <h2 className="fw-bold mb-4">{title}</h2>}
        {children}
      </main>
    </div>
  );
}
