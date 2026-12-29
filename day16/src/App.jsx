import { Routes, Route } from 'react-router-dom';
import Layout from './components/Layout';
import ProtectedRoute from './components/ProtectedRoute';
import Home from './pages/Home';
import Students from './pages/Students';
import StudentDetail from './pages/StudentDetail';
import Courses from './pages/Courses';
import About from './pages/About';
import Login from './pages/Login';
import Dashboard from './pages/Dashboard';
import NotFound from './pages/NotFound';

export default function App() {
  return <Routes><Route element={<Layout />}>
    <Route path="/" element={<Home />} />
    <Route path="/students" element={<Students />}><Route path=":studentId" element={<StudentDetail />} /></Route>
    <Route path="/courses" element={<Courses />} />
    <Route path="/about" element={<About />} />
    <Route path="/login" element={<Login />} />
    <Route element={<ProtectedRoute />}><Route path="/dashboard" element={<Dashboard />} /></Route>
    <Route path="*" element={<NotFound />} />
  </Route></Routes>;
}