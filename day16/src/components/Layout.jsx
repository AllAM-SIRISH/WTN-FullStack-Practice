import { Outlet } from 'react-router-dom';
import Navbar from './Navbar';

export default function Layout() {
  return <><Navbar /><main className="page-shell"><Outlet /></main><footer className="footer"><span>© 2026 Iris Campus</span><span>Student Management System · React Router & Context API</span></footer></>;
}