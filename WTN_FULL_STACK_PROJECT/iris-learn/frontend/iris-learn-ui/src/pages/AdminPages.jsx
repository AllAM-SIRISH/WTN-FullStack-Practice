import React, { useEffect, useState } from 'react';
import { PieChart, Pie, Cell, Tooltip, ResponsiveContainer } from 'recharts';
import api, { extractError } from '../api/client';
import DashboardLayout from '../components/DashboardLayout';
import { LoadingSpinner } from '../components/UiStates';
import { useToast } from '../context/ToastContext';

const ADMIN_LINKS = [
  { to: '/admin', label: 'Platform Overview', icon: 'bi-speedometer2', end: true },
  { to: '/admin/users', label: 'User Management', icon: 'bi-people' },
  { to: '/admin/courses', label: 'Course Moderation', icon: 'bi-journal-check' },
  { to: '/admin/notifications', label: 'Notifications', icon: 'bi-bell' },
];

export function AdminOverviewPage() {
  const [userStats, setUserStats] = useState({});
  const [courseStats, setCourseStats] = useState({});
  const [enrollStats, setEnrollStats] = useState({});
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    Promise.all([
      api.get('/users/stats').catch(() => ({ data: {} })),
      api.get('/courses/admin/stats').catch(() => ({ data: {} })),
      api.get('/enrollments/admin/stats').catch(() => ({ data: {} })),
    ]).then(([u, c, e]) => {
      setUserStats(u.data || {});
      setCourseStats(c.data || {});
      setEnrollStats(e.data || {});
    }).finally(() => setLoading(false));
  }, []);

  const roleData = [
    { name: 'Students', value: Number(userStats.students || 0) },
    { name: 'Instructors', value: Number(userStats.instructors || 0) },
    { name: 'Admins', value: Number(userStats.admins || 0) },
  ];
  const COLORS = ['#4338ca', '#0ea5e9', '#10b981'];

  return (
    <DashboardLayout title="Admin Platform Overview" links={ADMIN_LINKS}>
      {loading ? <LoadingSpinner /> : (
        <>
          <div className="row g-3 mb-4">
            {[
              ['Total Users', userStats.totalUsers || 0, '#4338ca'],
              ['Published Courses', courseStats.publishedCourses || 0, '#10b981'],
              ['Total Enrollments', enrollStats.totalEnrollments || 0, '#0ea5e9'],
              ['Completed Enrollments', enrollStats.completedEnrollments || 0, '#f59e0b'],
            ].map(([label, val, color]) => (
              <div className="col-sm-6 col-xl-3" key={label}>
                <div className="iris-card p-3 kpi-card" style={{ borderLeftColor: color }}>
                  <div className="text-muted small">{label}</div>
                  <div className="fs-3 fw-bold">{val}</div>
                </div>
              </div>
            ))}
          </div>
          <div className="iris-card p-4" style={{ maxWidth: 520 }}>
            <h5 className="fw-bold mb-3">User Role Distribution</h5>
            <div style={{ width: '100%', height: 260 }}>
              <ResponsiveContainer>
                <PieChart>
                  <Pie data={roleData} dataKey="value" nameKey="name" cx="50%" cy="50%" outerRadius={85} label>
                    {roleData.map((_, i) => <Cell key={i} fill={COLORS[i % COLORS.length]} />)}
                  </Pie>
                  <Tooltip />
                </PieChart>
              </ResponsiveContainer>
            </div>
          </div>
        </>
      )}
    </DashboardLayout>
  );
}

export function AdminUsersPage() {
  const [users, setUsers] = useState([]);
  const { showToast } = useToast();

  const load = () => api.get('/users?size=50').then((r) => setUsers(r.data?.content || [])).catch(() => {});
  useEffect(() => { load(); }, []);

  const toggleActive = async (u) => {
    try {
      await api.patch(`/users/${u.userId}/status`, { active: !u.active });
      await api.patch(`/auth/admin/accounts/${u.userId}/status`, { active: !u.active }).catch(() => {});
      showToast(`User ${!u.active ? 'activated' : 'deactivated'}`);
      load();
    } catch (err) { showToast(extractError(err), 'danger'); }
  };

  return (
    <DashboardLayout title="User Management" links={ADMIN_LINKS}>
      <div className="iris-card table-responsive">
        <table className="table align-middle mb-0">
          <thead className="table-light"><tr><th>Name</th><th>Email</th><th>Role</th><th>Status</th><th>Action</th></tr></thead>
          <tbody>
            {users.map((u) => (
              <tr key={u.userId}>
                <td className="fw-semibold">{u.fullName}</td>
                <td>{u.email}</td>
                <td><span className="badge bg-primary-subtle text-primary">{u.role}</span></td>
                <td><span className={`badge ${u.active ? 'bg-success' : 'bg-secondary'}`}>{u.active ? 'Active' : 'Disabled'}</span></td>
                <td>
                  <button className={`btn btn-sm ${u.active ? 'btn-outline-danger' : 'btn-outline-success'}`} onClick={() => toggleActive(u)}>
                    {u.active ? 'Deactivate' : 'Activate'}
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </DashboardLayout>
  );
}

export function AdminCoursesPage() {
  const [courses, setCourses] = useState([]);
  const { showToast } = useToast();

  const load = () => api.get('/courses?includeUnpublished=true&size=50').then((r) => setCourses(r.data?.content || [])).catch(() => {});
  useEffect(() => { load(); }, []);

  const act = async (id, action) => {
    try { await api.post(`/courses/${id}/${action}`); showToast(`Course ${action}ed`); load(); }
    catch (err) { showToast(extractError(err), 'danger'); }
  };

  return (
    <DashboardLayout title="Course Moderation" links={ADMIN_LINKS}>
      <div className="iris-card table-responsive">
        <table className="table align-middle mb-0">
          <thead className="table-light"><tr><th>Title</th><th>Instructor</th><th>Category</th><th>Status</th><th>Actions</th></tr></thead>
          <tbody>
            {courses.map((c) => (
              <tr key={c.id}>
                <td className="fw-semibold">{c.title}</td>
                <td>{c.instructorName}</td>
                <td>{c.category}</td>
                <td><span className={`badge ${c.status === 'PUBLISHED' ? 'bg-success' : 'bg-warning text-dark'}`}>{c.status}</span></td>
                <td className="d-flex gap-2">
                  <button className="btn btn-sm btn-outline-success" onClick={() => act(c.id, 'publish')}>Publish</button>
                  <button className="btn btn-sm btn-outline-secondary" onClick={() => act(c.id, 'unpublish')}>Unpublish</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </DashboardLayout>
  );
}
