import React from 'react';
import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen, fireEvent } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import { AuthProvider } from '../context/AuthContext';
import { ToastProvider } from '../context/ToastContext';
import { LoginPage, RegisterStudentPage } from '../pages/AuthPages';
import ProtectedRoute from '../components/ProtectedRoute';
import LandingPage from '../pages/LandingPage';
import { VerifyCertificatePage } from '../pages/StaticPages';

vi.mock('../api/client', () => ({
  default: {
    get: vi.fn().mockResolvedValue({ data: { content: [] } }),
    post: vi.fn().mockResolvedValue({ data: {} }),
  },
  extractError: (e, f) => f || e?.message,
  API_BASE: 'http://localhost:8080/api',
}));

function renderWithProviders(ui, initialEntries = ['/']) {
  return render(
    <MemoryRouter initialEntries={initialEntries}>
      <AuthProvider>
        <ToastProvider>{ui}</ToastProvider>
      </AuthProvider>
    </MemoryRouter>
  );
}

describe('Iris Learn Frontend Smoke & Security Tests', () => {
  beforeEach(() => {
    localStorage.clear();
  });

  it('renders LandingPage with brand and CTA', () => {
    renderWithProviders(<LandingPage />);
    expect(screen.getByText(/Elevate Your Skills/i)).toBeInTheDocument();
    expect(screen.getByText(/Explore Courses/i)).toBeInTheDocument();
  });

  it('renders LoginPage form fields', () => {
    renderWithProviders(<LoginPage />);
    expect(screen.getByLabelText(/Email address/i)).toBeInTheDocument();
    expect(screen.getByLabelText(/Password/i)).toBeInTheDocument();
    expect(screen.getByRole('button', { name: /Sign In/i })).toBeInTheDocument();
  });

  it('validates password mismatch on student registration', () => {
    renderWithProviders(<RegisterStudentPage />);
    fireEvent.change(screen.getByLabelText(/Full Name/i), { target: { value: 'Test Student' } });
    fireEvent.change(screen.getByLabelText(/^Email$/i), { target: { value: 's@test.com' } });
    fireEvent.change(screen.getByLabelText(/^Password$/i), { target: { value: 'Password@123' } });
    fireEvent.change(screen.getByLabelText(/Confirm Password/i), { target: { value: 'Different@123' } });
    fireEvent.click(screen.getByRole('button', { name: /Create Student Account/i }));
    expect(screen.getByText(/Passwords do not match/i)).toBeInTheDocument();
  });

  it('blocks unauthorized student role from admin protected route', () => {
    localStorage.setItem('iris_user', JSON.stringify({
      id: 99, fullName: 'Student', email: 's@test.com', roles: ['ROLE_STUDENT'],
    }));
    renderWithProviders(
      <ProtectedRoute roles={['ROLE_ADMIN']}><div>Secret Admin Panel</div></ProtectedRoute>
    );
    expect(screen.getByText(/Access Denied/i)).toBeInTheDocument();
    expect(screen.queryByText(/Secret Admin Panel/i)).not.toBeInTheDocument();
  });

  it('renders Certificate Verification page', () => {
    renderWithProviders(<VerifyCertificatePage />);
    expect(screen.getByRole('heading', { name: /Verify Certificate/i })).toBeInTheDocument();
    expect(screen.getByRole('button', { name: /^Verify$/i })).toBeInTheDocument();
  });
});
