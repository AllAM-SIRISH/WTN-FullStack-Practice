import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import api, { extractError } from '../api/client';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';

export function LoginPage() {
  const { login } = useAuth();
  const { showToast } = useToast();
  const navigate = useNavigate();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      const user = await login(email, password);
      showToast(`Welcome back, ${user.fullName}!`);
      if (user.roles?.includes('ROLE_ADMIN')) navigate('/admin');
      else if (user.roles?.includes('ROLE_INSTRUCTOR')) navigate('/instructor');
      else navigate('/student');
    } catch (err) {
      setError(extractError(err, 'Invalid credentials'));
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="container py-5">
      <div className="row justify-content-center">
        <div className="col-md-5">
          <div className="iris-card p-4 p-md-5">
            <h2 className="fw-bold mb-1 text-center">Sign In</h2>
            <p className="text-muted text-center small mb-4">Access your Iris Learn dashboard</p>
            {error && <div className="alert alert-danger py-2">{error}</div>}
            <form onSubmit={handleSubmit}>
              <div className="mb-3">
                <label htmlFor="loginEmail" className="form-label fw-medium">Email address</label>
                <input id="loginEmail" type="email" className="form-control" required value={email}
                       onChange={(e) => setEmail(e.target.value)} placeholder="you@irislearn.local" />
              </div>
              <div className="mb-3">
                <label htmlFor="loginPassword" className="form-label fw-medium">Password</label>
                <input id="loginPassword" type="password" className="form-control" required value={password}
                       onChange={(e) => setPassword(e.target.value)} placeholder="Enter password" />
              </div>
              <div className="d-flex justify-content-end mb-3">
                <Link to="/forgot-password" className="small text-decoration-none">Forgot password?</Link>
              </div>
              <button type="submit" className="btn btn-iris w-100 py-2" disabled={loading}>
                {loading ? 'Signing in...' : 'Sign In'}
              </button>
            </form>
            <div className="text-center small mt-4 text-muted">
              New student? <Link to="/register">Create account</Link> • <Link to="/register/instructor">Instructor signup</Link>
            </div>
            <div className="bg-light rounded-3 p-3 mt-4 small text-muted">
              <div className="fw-semibold text-dark mb-1">Local Demo Accounts (after backend startup):</div>
              <div>Student: <code>student@irislearn.local</code></div>
              <div>Instructor: <code>instructor@irislearn.local</code></div>
              <div>Admin: configured via <code>ADMIN_EMAIL</code> env var</div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}

export function RegisterStudentPage() {
  const { registerStudent } = useAuth();
  const { showToast } = useToast();
  const navigate = useNavigate();
  const [form, setForm] = useState({ fullName: '', email: '', password: '', confirmPassword: '' });
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    if (form.password !== form.confirmPassword) {
      setError('Passwords do not match');
      return;
    }
    setLoading(true);
    try {
      await registerStudent({ fullName: form.fullName, email: form.email, password: form.password });
      showToast('Student account created!');
      navigate('/student');
    } catch (err) {
      setError(extractError(err));
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="container py-5">
      <div className="row justify-content-center">
        <div className="col-md-6">
          <div className="iris-card p-4 p-md-5">
            <h2 className="fw-bold mb-1 text-center">Student Registration</h2>
            <p className="text-muted text-center small mb-4">Start learning and earning verified certificates</p>
            {error && <div className="alert alert-danger py-2">{error}</div>}
            <form onSubmit={handleSubmit}>
              <div className="mb-3">
                <label htmlFor="stName" className="form-label fw-medium">Full Name</label>
                <input id="stName" className="form-control" required minLength={2}
                       value={form.fullName} onChange={(e) => setForm({ ...form, fullName: e.target.value })} />
              </div>
              <div className="mb-3">
                <label htmlFor="stEmail" className="form-label fw-medium">Email</label>
                <input id="stEmail" type="email" className="form-control" required
                       value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} />
              </div>
              <div className="row g-3 mb-4">
                <div className="col-md-6">
                  <label htmlFor="stPwd" className="form-label fw-medium">Password</label>
                  <input id="stPwd" type="password" className="form-control" required minLength={8}
                         value={form.password} onChange={(e) => setForm({ ...form, password: e.target.value })} />
                </div>
                <div className="col-md-6">
                  <label htmlFor="stConfirm" className="form-label fw-medium">Confirm Password</label>
                  <input id="stConfirm" type="password" className="form-control" required minLength={8}
                         value={form.confirmPassword} onChange={(e) => setForm({ ...form, confirmPassword: e.target.value })} />
                </div>
              </div>
              <button type="submit" className="btn btn-iris w-100 py-2" disabled={loading}>
                {loading ? 'Creating Account...' : 'Create Student Account'}
              </button>
            </form>
            <div className="text-center small mt-4 text-muted">
              Already registered? <Link to="/login">Sign in</Link>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}

export function RegisterInstructorPage() {
  const { registerInstructor } = useAuth();
  const { showToast } = useToast();
  const navigate = useNavigate();
  const [form, setForm] = useState({
    fullName: '', email: '', password: '', confirmPassword: '',
    instructorCode: '', headline: '', organization: '',
  });
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    if (form.password !== form.confirmPassword) {
      setError('Passwords do not match');
      return;
    }
    setLoading(true);
    try {
      await registerInstructor(form);
      showToast('Instructor account registered!');
      navigate('/instructor');
    } catch (err) {
      setError(extractError(err));
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="container py-5">
      <div className="row justify-content-center">
        <div className="col-md-7">
          <div className="iris-card p-4 p-md-5">
            <h2 className="fw-bold mb-1 text-center">Instructor Registration</h2>
            <p className="text-muted text-center small mb-4">Controlled signup with instructor verification code</p>
            {error && <div className="alert alert-danger py-2">{error}</div>}
            <form onSubmit={handleSubmit}>
              <div className="row g-3 mb-3">
                <div className="col-md-6">
                  <label className="form-label fw-medium">Full Name</label>
                  <input className="form-control" required value={form.fullName}
                         onChange={(e) => setForm({ ...form, fullName: e.target.value })} />
                </div>
                <div className="col-md-6">
                  <label className="form-label fw-medium">Email</label>
                  <input type="email" className="form-control" required value={form.email}
                         onChange={(e) => setForm({ ...form, email: e.target.value })} />
                </div>
              </div>
              <div className="row g-3 mb-3">
                <div className="col-md-6">
                  <label className="form-label fw-medium">Headline</label>
                  <input className="form-control" placeholder="Senior Java Architect" value={form.headline}
                         onChange={(e) => setForm({ ...form, headline: e.target.value })} />
                </div>
                <div className="col-md-6">
                  <label className="form-label fw-medium">Organization</label>
                  <input className="form-control" placeholder="University / Company" value={form.organization}
                         onChange={(e) => setForm({ ...form, organization: e.target.value })} />
                </div>
              </div>
              <div className="mb-3">
                <label className="form-label fw-medium">Instructor Invite Code</label>
                <input className="form-control" required placeholder="IRIS-INSTRUCTOR-2026"
                       value={form.instructorCode} onChange={(e) => setForm({ ...form, instructorCode: e.target.value })} />
              </div>
              <div className="row g-3 mb-4">
                <div className="col-md-6">
                  <label className="form-label fw-medium">Password</label>
                  <input type="password" className="form-control" required minLength={8} value={form.password}
                         onChange={(e) => setForm({ ...form, password: e.target.value })} />
                </div>
                <div className="col-md-6">
                  <label className="form-label fw-medium">Confirm Password</label>
                  <input type="password" className="form-control" required minLength={8} value={form.confirmPassword}
                         onChange={(e) => setForm({ ...form, confirmPassword: e.target.value })} />
                </div>
              </div>
              <button type="submit" className="btn btn-iris w-100 py-2" disabled={loading}>
                {loading ? 'Registering...' : 'Register as Instructor'}
              </button>
            </form>
          </div>
        </div>
      </div>
    </div>
  );
}

export function ForgotPasswordPage() {
  const { showToast } = useToast();
  const [email, setEmail] = useState('');
  const [token, setToken] = useState('');
  const [newPassword, setNewPassword] = useState('');
  const [msg, setMsg] = useState('');

  const requestReset = async (e) => {
    e.preventDefault();
    try {
      const { data } = await api.post('/auth/forgot-password', { email });
      setMsg(data.message);
      if (data.demoToken) setToken(data.demoToken);
      showToast('Reset token created (local demo flow)');
    } catch (err) {
      showToast(extractError(err), 'danger');
    }
  };

  const applyReset = async (e) => {
    e.preventDefault();
    try {
      const { data } = await api.post('/auth/reset-password', { token, newPassword });
      setMsg(data.message);
      showToast('Password updated successfully!');
    } catch (err) {
      showToast(extractError(err), 'danger');
    }
  };

  return (
    <div className="container py-5">
      <div className="row justify-content-center">
        <div className="col-md-6">
          <div className="iris-card p-4">
            <h3 className="fw-bold mb-2">Password Recovery (Local Demo)</h3>
            {msg && <div className="alert alert-info small">{msg}</div>}
            <form onSubmit={requestReset} className="mb-4">
              <label className="form-label">Step 1: Enter account email</label>
              <div className="input-group">
                <input type="email" className="form-control" required value={email} onChange={(e) => setEmail(e.target.value)} />
                <button className="btn btn-iris" type="submit">Generate Token</button>
              </div>
            </form>
            <form onSubmit={applyReset}>
              <label className="form-label">Step 2: Reset token</label>
              <input className="form-control mb-2" required value={token} onChange={(e) => setToken(e.target.value)} />
              <label className="form-label">New Password</label>
              <input type="password" className="form-control mb-3" required minLength={8} value={newPassword} onChange={(e) => setNewPassword(e.target.value)} />
              <button className="btn btn-outline-primary w-100" type="submit">Reset Password</button>
            </form>
          </div>
        </div>
      </div>
    </div>
  );
}
