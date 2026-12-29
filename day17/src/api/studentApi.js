import axios from 'axios';

// Change this base URL if your Spring Boot server uses another port.
const api = axios.create({ baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api', timeout: 10000 });

export const studentApi = {
  list: () => api.get('/students'),
  search: (keyword) => api.get('/students/search', { params: { keyword } }),
  create: (student) => api.post('/students', student),
  update: (id, student) => api.put(`/students/${id}`, student),
  remove: (id) => api.delete(`/students/${id}`)
};
