import React, { useEffect, useState } from 'react';
import api, { extractError } from '../api/client';
import CourseCard from '../components/CourseCard';
import { EmptyState, LoadingSpinner } from '../components/UiStates';

export default function CourseCatalogPage() {
  const [courses, setCourses] = useState([]);
  const [categories, setCategories] = useState([]);
  const [q, setQ] = useState('');
  const [category, setCategory] = useState('');
  const [level, setLevel] = useState('');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const load = async () => {
    setLoading(true);
    setError('');
    try {
      const params = new URLSearchParams();
      if (q) params.set('q', q);
      if (category) params.set('category', category);
      if (level) params.set('level', level);
      params.set('size', '24');
      const { data } = await api.get(`/courses?${params.toString()}`);
      setCourses(data?.content || []);
    } catch (err) {
      setError(extractError(err, 'Could not load courses from API Gateway.'));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    api.get('/courses/categories').then((r) => setCategories(r.data || [])).catch(() => {});
  }, []);

  useEffect(() => {
    load();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [category, level]);

  return (
    <div className="container py-5">
      <div className="d-flex flex-wrap justify-content-between align-items-end gap-3 mb-4">
        <div>
          <h2 className="fw-bold mb-1">Course Catalog</h2>
          <p className="text-muted mb-0">Explore published courses across programming, databases, web, and DevOps.</p>
        </div>
      </div>

      <div className="iris-card p-3 mb-4">
        <div className="row g-2 align-items-center">
          <div className="col-md-5">
            <div className="input-group">
              <span className="input-group-text bg-white"><i className="bi bi-search" /></span>
              <input
                type="text"
                className="form-control"
                placeholder="Search Java, OOP, Spring Boot..."
                value={q}
                onChange={(e) => setQ(e.target.value)}
                onKeyDown={(e) => e.key === 'Enter' && load()}
              />
            </div>
          </div>
          <div className="col-md-3">
            <select className="form-select" value={category} onChange={(e) => setCategory(e.target.value)}>
              <option value="">All Categories</option>
              {categories.map((c) => <option key={c.id} value={c.name}>{c.name}</option>)}
            </select>
          </div>
          <div className="col-md-2">
            <select className="form-select" value={level} onChange={(e) => setLevel(e.target.value)}>
              <option value="">All Levels</option>
              <option value="BEGINNER">Beginner</option>
              <option value="INTERMEDIATE">Intermediate</option>
              <option value="ADVANCED">Advanced</option>
            </select>
          </div>
          <div className="col-md-2 d-grid">
            <button className="btn btn-iris" onClick={load}>Filter</button>
          </div>
        </div>
      </div>

      {error && <div className="alert alert-danger">{error}</div>}
      {loading ? (
        <LoadingSpinner label="Loading courses..." />
      ) : courses.length === 0 ? (
        <EmptyState icon="bi-journal-x" title="No courses found" description="Try adjusting your search query or filters." />
      ) : (
        <div className="row g-4">
          {courses.map((c) => (
            <div className="col-md-6 col-lg-4" key={c.id}><CourseCard course={c} /></div>
          ))}
        </div>
      )}
    </div>
  );
}
