import { clearAuth, state } from './state.js';

export class ApiError extends Error {
  constructor(status, message, fieldErrors = null) {
    super(message);
    this.status = status;
    this.fieldErrors = fieldErrors;
  }
}

async function request(path, options = {}) {
  const headers = {
    Accept: 'application/json',
    ...(options.headers || {})
  };
  if (options.body !== undefined) {
    headers['Content-Type'] = 'application/json';
  }
  if (state.token) {
    headers.Authorization = `Bearer ${state.token}`;
  }

  const response = await fetch(path, {
    ...options,
    headers,
    body: options.body !== undefined ? JSON.stringify(options.body) : undefined
  });

  let payload = null;
  const text = await response.text();
  if (text) {
    try {
      payload = JSON.parse(text);
    } catch {
      payload = null;
    }
  }

  if (response.status === 401 && path !== '/api/v1/auth/login') {
    clearAuth();
    window.dispatchEvent(new CustomEvent('auth:expired'));
  }

  if (!response.ok) {
    const msg = payload?.message || `Request failed (${response.status}).`;
    throw new ApiError(response.status, msg, payload?.errors || null);
  }

  return payload;
}

export const api = {
  // Health & Security
  health: () => request('/api/v1/health'),
  securityStatus: () => request('/api/v1/security/status'),

  // Auth
  login: (email, password) => request('/api/v1/auth/login', { method: 'POST', body: { email, password } }),
  register: (fullName, email, password) => request('/api/v1/auth/register', { method: 'POST', body: { fullName, email, password } }),
  forgotPassword: (email) => request('/api/v1/auth/forgot-password', { method: 'POST', body: { email } }),
  me: () => request('/api/v1/auth/me'),
  logout: () => request('/api/v1/auth/logout', { method: 'POST' }),

  // Catalogue
  listBooks: (q = '', category = '') => {
    const params = new URLSearchParams();
    if (q) params.set('q', q);
    if (category && category !== 'All') params.set('category', category);
    const qs = params.toString();
    return request(`/api/v1/books${qs ? '?' + qs : ''}`);
  },
  getBook: (id) => request(`/api/v1/books/${id}`),
  categories: () => request('/api/v1/categories'),

  // Loans
  myLoans: () => request('/api/v1/loans/my'),
  requestLoan: (bookId) => request('/api/v1/loans/request', { method: 'POST', body: { bookId } }),
  renewLoan: (id) => request(`/api/v1/loans/${id}/renew`, { method: 'POST' }),
  cancelLoan: (id) => request(`/api/v1/loans/${id}`, { method: 'DELETE' }),

  // Reservations
  myReservations: () => request('/api/v1/reservations/my'),
  createReservation: (bookId) => request('/api/v1/reservations', { method: 'POST', body: { bookId } }),
  cancelReservation: (id) => request(`/api/v1/reservations/${id}`, { method: 'DELETE' }),

  // Fines
  myFines: () => request('/api/v1/fines/my'),
  payFine: (id) => request(`/api/v1/fines/${id}/pay`, { method: 'POST' }),
  payAllFines: () => request('/api/v1/fines/pay-all', { method: 'POST' }),

  // Staff
  staffDashboard: () => request('/api/v1/staff/dashboard'),
  staffLoans: (status = '') => request(`/api/v1/staff/loans${status ? '?status=' + encodeURIComponent(status) : ''}`),
  confirmPickup: (loanId) => request(`/api/v1/staff/loans/${loanId}/confirm-pickup`, { method: 'POST' }),
  processReturn: (loanId) => request(`/api/v1/staff/loans/${loanId}/return`, { method: 'POST' }),
  sendReminder: (loanId) => request(`/api/v1/staff/loans/${loanId}/remind`, { method: 'POST' }),

  // Admin Books & Copies
  createBook: (data) => request('/api/v1/admin/books', { method: 'POST', body: data }),
  updateBook: (id, data) => request(`/api/v1/admin/books/${id}`, { method: 'PUT', body: data }),
  deleteBook: (id) => request(`/api/v1/admin/books/${id}`, { method: 'DELETE' }),
  listCopies: (bookId) => request(`/api/v1/admin/books/${bookId}/copies`),
  addCopy: (bookId, data) => request(`/api/v1/admin/books/${bookId}/copies`, { method: 'POST', body: data }),
  updateCopy: (copyId, data) => request(`/api/v1/admin/copies/${copyId}`, { method: 'PUT', body: data }),
  deleteCopy: (copyId) => request(`/api/v1/admin/copies/${copyId}`, { method: 'DELETE' }),

  // Admin Users & Audit
  listUsers: (role = '') => request(`/api/v1/admin/users${role && role !== 'ALL' ? '?role=' + encodeURIComponent(role) : ''}`),
  createUser: (data) => request('/api/v1/admin/users', { method: 'POST', body: data }),
  updateUserStatus: (id, status) => request(`/api/v1/admin/users/${id}/status`, { method: 'PATCH', body: { status } }),
  auditLogs: () => request('/api/v1/admin/audit-logs')
};
