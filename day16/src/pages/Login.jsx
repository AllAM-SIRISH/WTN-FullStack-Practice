import { useState } from 'react';
import { Navigate, useLocation, useNavigate, Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function Login() {
  const [name, setName] = useState('');
  const [error, setError] = useState('');
  const { login, isAuthenticated } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  if (isAuthenticated) return <Navigate to="/dashboard" replace />;
  const target = location.state?.from?.pathname || '/dashboard';
  const submit = (e) => { e.preventDefault(); if (!login(name)) { setError('Please enter your name to continue.'); return; } navigate(target, { replace: true }); };
  return <div className="login-wrap"><div className="login-card"><span className="eyebrow">STUDENT ACCESS</span><h1>Welcome back.</h1><p>Sign in to open your personal campus dashboard.</p><form onSubmit={submit}><label htmlFor="student-name">Your name</label><input id="student-name" value={name} onChange={e => { setName(e.target.value); setError(''); }} placeholder="Enter your name" autoComplete="name" required/><small className="demo-note">Demo authentication for this lab accepts any non-empty name.</small>{error && <p className="error">{error}</p>}<button className="btn btn-primary btn-full" type="submit">Continue to dashboard <span>→</span></button></form><Link className="back-link" to="/">← Back to home</Link></div><div className="login-side"><div className="login-symbol">✦</div><h2>Your campus journey,<br/>all in one place.</h2><p>Explore your learning community with Iris Campus.</p></div></div>;
}