import React, { useEffect, useState } from 'react';
import api, { extractError } from '../api/client';
import DashboardLayout from '../components/DashboardLayout';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';

function useRoleLinks() {
  const { hasRole } = useAuth();
  if (hasRole('ROLE_ADMIN')) {
    return [
      { to: '/admin', label: 'Platform Overview', icon: 'bi-speedometer2', end: true },
      { to: '/admin/users', label: 'User Management', icon: 'bi-people' },
      { to: '/admin/courses', label: 'Course Moderation', icon: 'bi-journal-check' },
      { to: '/admin/notifications', label: 'Notifications', icon: 'bi-bell' },
    ];
  }
  if (hasRole('ROLE_INSTRUCTOR')) {
    return [
      { to: '/instructor', label: 'Overview', icon: 'bi-speedometer2', end: true },
      { to: '/instructor/courses/new', label: 'Create Course', icon: 'bi-plus-circle' },
      { to: '/instructor/notifications', label: 'Notifications', icon: 'bi-bell' },
      { to: '/instructor/profile', label: 'Profile', icon: 'bi-person-gear' },
    ];
  }
  return [
    { to: '/student', label: 'Overview', icon: 'bi-speedometer2', end: true },
    { to: '/student/courses', label: 'My Courses', icon: 'bi-book' },
    { to: '/student/certificates', label: 'Certificates', icon: 'bi-patch-check' },
    { to: '/student/notifications', label: 'Notifications', icon: 'bi-bell' },
    { to: '/student/profile', label: 'Profile', icon: 'bi-person-gear' },
  ];
}

export function NotificationsPage() {
  const links = useRoleLinks();
  const [items, setItems] = useState([]);
  const { showToast } = useToast();

  const load = () => api.get('/notifications/my-notifications').then((r) => setItems(r.data || [])).catch(() => {});
  useEffect(() => { load(); }, []);

  const markRead = async (id) => {
    await api.patch(`/notifications/${id}/read`);
    load();
  };

  const readAll = async () => {
    await api.post('/notifications/read-all');
    showToast('All notifications marked read');
    load();
  };

  return (
    <DashboardLayout title="Notifications" links={links}>
      <div className="d-flex justify-content-end mb-3">
        <button className="btn btn-sm btn-outline-primary" onClick={readAll}>Mark all as read</button>
      </div>
      <div className="iris-card p-3">
        {items.length === 0 ? <p className="text-muted mb-0 p-3">No notifications yet. Events published via Apache Kafka will appear here.</p> : items.map((n) => (
          <div key={n.id} className={`p-3 border-bottom d-flex justify-content-between align-items-start ${n.read ? '' : 'bg-primary-subtle bg-opacity-25 rounded'}`}>
            <div>
              <div className="fw-semibold">{n.title} <span className="badge bg-light text-dark border ms-1">{n.eventType}</span></div>
              <div className="small text-muted">{n.message}</div>
            </div>
            {!n.read && <button className="btn btn-sm btn-outline-secondary" onClick={() => markRead(n.id)}>Mark Read</button>}
          </div>
        ))}
      </div>
    </DashboardLayout>
  );
}

export function ProfilePage() {
  const links = useRoleLinks();
  const { showToast } = useToast();
  const [form, setForm] = useState({ fullName: '', headline: '', organization: '', phone: '', bio: '' });

  useEffect(() => {
    api.get('/users/me').then((r) => {
      const p = r.data || {};
      setForm({ fullName: p.fullName || '', headline: p.headline || '', organization: p.organization || '', phone: p.phone || '', bio: p.bio || '' });
    }).catch(() => {});
  }, []);

  const save = async (e) => {
    e.preventDefault();
    try { await api.put('/users/me', form); showToast('Profile updated!'); }
    catch (err) { showToast(extractError(err), 'danger'); }
  };

  return (
    <DashboardLayout title="My Profile" links={links}>
      <div className="iris-card p-4" style={{ maxWidth: 680 }}>
        <form onSubmit={save}>
          <div className="mb-3"><label className="form-label fw-medium">Full Name</label><input className="form-control" required value={form.fullName} onChange={(e) => setForm({ ...form, fullName: e.target.value })} /></div>
          <div className="mb-3"><label className="form-label fw-medium">Headline</label><input className="form-control" value={form.headline} onChange={(e) => setForm({ ...form, headline: e.target.value })} /></div>
          <div className="row g-3 mb-3">
            <div className="col-md-6"><label className="form-label fw-medium">Organization</label><input className="form-control" value={form.organization} onChange={(e) => setForm({ ...form, organization: e.target.value })} /></div>
            <div className="col-md-6"><label className="form-label fw-medium">Phone</label><input className="form-control" value={form.phone} onChange={(e) => setForm({ ...form, phone: e.target.value })} /></div>
          </div>
          <div className="mb-3"><label className="form-label fw-medium">Bio</label><textarea className="form-control" rows={4} value={form.bio} onChange={(e) => setForm({ ...form, bio: e.target.value })} /></div>
          <button type="submit" className="btn btn-iris px-4">Save Profile</button>
        </form>
      </div>
    </DashboardLayout>
  );
}
