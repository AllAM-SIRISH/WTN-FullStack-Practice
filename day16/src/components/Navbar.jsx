import { NavLink } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function Navbar() {
  const { user, logout } = useAuth();
  const linkClass = ({ isActive }) => `nav-link${isActive ? ' active' : ''}`;
  return (
    <header className="topbar">
      <NavLink to="/" className="brand"><span className="brand-mark">I</span><span>Iris <b>Campus</b></span></NavLink>
      <nav aria-label="Main navigation">
        <NavLink to="/" end className={linkClass}>Home</NavLink>
        <NavLink to="/students" className={linkClass}>Students</NavLink>
        <NavLink to="/courses" className={linkClass}>Courses</NavLink>
        <NavLink to="/about" className={linkClass}>About</NavLink>
        {user && <NavLink to="/dashboard" className={linkClass}>Dashboard</NavLink>}
      </nav>
      <div className="nav-account">
        {user ? <><span className="signed-in">Hi, {user.name}</span><button className="btn btn-quiet btn-small" onClick={logout}>Sign out</button></> :
          <NavLink to="/login" className="btn btn-primary btn-small">Student login</NavLink>}
      </div>
    </header>
  );
}