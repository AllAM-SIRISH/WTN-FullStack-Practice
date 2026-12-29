import React from 'react';
import { Route, Routes } from 'react-router-dom';
import Navbar from './components/Navbar';
import ProtectedRoute from './components/ProtectedRoute';
import LandingPage from './pages/LandingPage';
import CourseCatalogPage from './pages/CourseCatalogPage';
import CourseDetailPage from './pages/CourseDetailPage';
import { ForgotPasswordPage, LoginPage, RegisterInstructorPage, RegisterStudentPage } from './pages/AuthPages';
import { AboutPage, ContactPage, VerifyCertificatePage } from './pages/StaticPages';
import { StudentCertificatesPage, StudentCoursesPage, StudentLearningPage, StudentOverviewPage } from './pages/StudentPages';
import { CreateCoursePage, InstructorCourseBuilderPage, InstructorDashboardPage } from './pages/InstructorPages';
import { AdminCoursesPage, AdminOverviewPage, AdminUsersPage } from './pages/AdminPages';
import { NotificationsPage, ProfilePage } from './pages/SharedPages';

export default function App() {
  return (
    <div className="d-flex flex-column min-vh-100">
      <Navbar />
      <div className="flex-grow-1">
        <Routes>
          <Route path="/" element={<LandingPage />} />
          <Route path="/about" element={<AboutPage />} />
          <Route path="/contact" element={<ContactPage />} />
          <Route path="/courses" element={<CourseCatalogPage />} />
          <Route path="/courses/:id" element={<CourseDetailPage />} />
          <Route path="/verify" element={<VerifyCertificatePage />} />
          <Route path="/login" element={<LoginPage />} />
          <Route path="/register" element={<RegisterStudentPage />} />
          <Route path="/register/instructor" element={<RegisterInstructorPage />} />
          <Route path="/forgot-password" element={<ForgotPasswordPage />} />

          <Route path="/student" element={<ProtectedRoute roles={['ROLE_STUDENT']}><StudentOverviewPage /></ProtectedRoute>} />
          <Route path="/student/courses" element={<ProtectedRoute roles={['ROLE_STUDENT']}><StudentCoursesPage /></ProtectedRoute>} />
          <Route path="/student/courses/:id" element={<ProtectedRoute roles={['ROLE_STUDENT']}><StudentLearningPage /></ProtectedRoute>} />
          <Route path="/student/certificates" element={<ProtectedRoute roles={['ROLE_STUDENT']}><StudentCertificatesPage /></ProtectedRoute>} />
          <Route path="/student/notifications" element={<ProtectedRoute roles={['ROLE_STUDENT']}><NotificationsPage /></ProtectedRoute>} />
          <Route path="/student/profile" element={<ProtectedRoute roles={['ROLE_STUDENT']}><ProfilePage /></ProtectedRoute>} />

          <Route path="/instructor" element={<ProtectedRoute roles={['ROLE_INSTRUCTOR', 'ROLE_ADMIN']}><InstructorDashboardPage /></ProtectedRoute>} />
          <Route path="/instructor/courses/new" element={<ProtectedRoute roles={['ROLE_INSTRUCTOR', 'ROLE_ADMIN']}><CreateCoursePage /></ProtectedRoute>} />
          <Route path="/instructor/courses/:id" element={<ProtectedRoute roles={['ROLE_INSTRUCTOR', 'ROLE_ADMIN']}><InstructorCourseBuilderPage /></ProtectedRoute>} />
          <Route path="/instructor/notifications" element={<ProtectedRoute roles={['ROLE_INSTRUCTOR', 'ROLE_ADMIN']}><NotificationsPage /></ProtectedRoute>} />
          <Route path="/instructor/profile" element={<ProtectedRoute roles={['ROLE_INSTRUCTOR', 'ROLE_ADMIN']}><ProfilePage /></ProtectedRoute>} />

          <Route path="/admin" element={<ProtectedRoute roles={['ROLE_ADMIN']}><AdminOverviewPage /></ProtectedRoute>} />
          <Route path="/admin/users" element={<ProtectedRoute roles={['ROLE_ADMIN']}><AdminUsersPage /></ProtectedRoute>} />
          <Route path="/admin/courses" element={<ProtectedRoute roles={['ROLE_ADMIN']}><AdminCoursesPage /></ProtectedRoute>} />
          <Route path="/admin/notifications" element={<ProtectedRoute roles={['ROLE_ADMIN']}><NotificationsPage /></ProtectedRoute>} />
        </Routes>
      </div>
      <footer className="bg-dark text-white-50 py-3 text-center small mt-auto">
        Iris Learn – Learning Management System • React + Spring Boot Microservices + MySQL 8 + Apache Kafka
      </footer>
    </div>
  );
}
