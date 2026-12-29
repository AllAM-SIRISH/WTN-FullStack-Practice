import React, { createContext, useContext, useState, useCallback } from 'react';
import api from '../api/client';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    try {
      const raw = localStorage.getItem('iris_user');
      return raw ? JSON.parse(raw) : null;
    } catch {
      return null;
    }
  });

  const persistSession = useCallback((data) => {
    localStorage.setItem('iris_access_token', data.accessToken);
    localStorage.setItem('iris_refresh_token', data.refreshToken);
    localStorage.setItem('iris_user', JSON.stringify(data.user));
    setUser(data.user);
    return data.user;
  }, []);

  const login = useCallback(async (email, password) => {
    const { data } = await api.post('/auth/login', { email, password });
    return persistSession(data);
  }, [persistSession]);

  const registerStudent = useCallback(async (payload) => {
    const { data } = await api.post('/auth/register/student', payload);
    return persistSession(data);
  }, [persistSession]);

  const registerInstructor = useCallback(async (payload) => {
    const { data } = await api.post('/auth/register/instructor', payload);
    return persistSession(data);
  }, [persistSession]);

  const logout = useCallback(async () => {
    const refreshToken = localStorage.getItem('iris_refresh_token');
    try {
      await api.post('/auth/logout', { refreshToken });
    } catch {
      // Ignore logout network error
    }
    localStorage.removeItem('iris_access_token');
    localStorage.removeItem('iris_refresh_token');
    localStorage.removeItem('iris_user');
    setUser(null);
  }, []);

  const hasRole = useCallback((role) => Boolean(user?.roles?.includes(role)), [user]);

  return (
    <AuthContext.Provider value={{ user, login, registerStudent, registerInstructor, logout, hasRole }}>
      {children}
    </AuthContext.Provider>
  );
}

export const useAuth = () => useContext(AuthContext);
