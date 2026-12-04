import axios from 'axios';

const API_BASE = import.meta.env.VITE_API_URL || '/api';

const api = axios.create({
  baseURL: API_BASE,
  headers: { 'Content-Type': 'application/json' },
});

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('lms_token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

export const authApi = {
  login: (data) => api.post('/auth/login', data).then((r) => r.data),
  register: (data) => api.post('/auth/register', data).then((r) => r.data),
  me: () => api.get('/auth/me').then((r) => r.data),
  listMembers: () => api.get('/members').then((r) => r.data),
  updateMember: (id, data) => api.patch(`/members/${id}`, data).then((r) => r.data),
};

export const catalogApi = {
  listCategories: () => api.get('/categories').then((r) => r.data),
  createCategory: (data) => api.post('/categories', data).then((r) => r.data),
  listBooks: (params) => api.get('/books', { params }).then((r) => r.data),
  createBook: (data) => api.post('/books', data).then((r) => r.data),
  addCopy: (data) => api.post('/copies', data).then((r) => r.data),
  updateCopy: (id, data) => api.put(`/copies/${id}`, data).then((r) => r.data),
};

export const circulationApi = {
  issueLoan: (data) => api.post('/loans/issue', data).then((r) => r.data),
  selfBorrow: (bookId) => api.post(`/loans/self-borrow/${bookId}`).then((r) => r.data),
  renewLoan: (id) => api.post(`/loans/${id}/renew`).then((r) => r.data),
  returnLoan: (id, data) => api.post(`/loans/${id}/return`, data || {}).then((r) => r.data),
  syncOverdue: () => api.post('/loans/sync-overdue').then((r) => r.data),
  myLoans: () => api.get('/loans/my').then((r) => r.data),
  allLoans: (params) => api.get('/loans', { params }).then((r) => r.data),
  myFines: () => api.get('/fines/my').then((r) => r.data),
  allFines: () => api.get('/fines').then((r) => r.data),
  payFine: (id) => api.post(`/fines/${id}/pay`).then((r) => r.data),
  waiveFine: (id, notes) => api.post(`/fines/${id}/waive`, { notes }).then((r) => r.data),
};

export const reservationApi = {
  create: (bookId) => api.post('/reservations', { bookId }).then((r) => r.data),
  myReservations: () => api.get('/reservations/my').then((r) => r.data),
  allReservations: () => api.get('/reservations').then((r) => r.data),
  cancel: (id) => api.post(`/reservations/${id}/cancel`).then((r) => r.data),
};

export const analyticsApi = {
  dashboard: () => api.get('/analytics/dashboard').then((r) => r.data),
  auditLogs: (limit = 20) => api.get('/audit-logs', { params: { limit } }).then((r) => r.data),
};

export default api;
