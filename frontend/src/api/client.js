import { todayISO } from '@/lib/date';

const BASE = (import.meta.env.VITE_API_URL || '/api').replace(/\/$/, '');
const TOKEN_KEY = 'todo_token';

export const tokenStore = {
  get: () => localStorage.getItem(TOKEN_KEY),
  set: (t) => localStorage.setItem(TOKEN_KEY, t),
  clear: () => localStorage.removeItem(TOKEN_KEY),
};

export class ApiError extends Error {
  constructor(status, message, fieldErrors = null) {
    super(message);
    this.name = 'ApiError';
    this.status = status;
    this.fieldErrors = fieldErrors;
  }
}

async function request(path, { method = 'GET', body, params, auth = true } = {}) {
  const url = new URL(BASE + path, window.location.origin);
  if (params) {
    Object.entries(params).forEach(([k, v]) => {
      if (v !== undefined && v !== null && v !== '') url.searchParams.set(k, v);
    });
  }

  const headers = {};
  if (body !== undefined) headers['Content-Type'] = 'application/json';
  const token = tokenStore.get();
  if (auth && token) headers.Authorization = `Bearer ${token}`;

  let res;
  try {
    res = await fetch(url, { method, headers, body: body !== undefined ? JSON.stringify(body) : undefined });
  } catch {
    throw new ApiError(0, 'Cannot reach the server. Check your connection and try again.');
  }

  if (res.status === 204) return null;
  let data = null;
  try {
    data = await res.json();
  } catch {
    /* empty or non-JSON body */
  }

  if (!res.ok) {
    if (res.status === 401 && auth && token) {
      tokenStore.clear();
      window.dispatchEvent(new Event('auth:expired'));
    }
    throw new ApiError(res.status, data?.message || `Request failed (${res.status})`, data?.fieldErrors || null);
  }
  return data;
}

export const api = {
  auth: {
    register: (body) => request('/auth/register', { method: 'POST', body, auth: false }),
    login: (body) => request('/auth/login', { method: 'POST', body, auth: false }),
  },
  users: {
    me: () => request('/users/me'),
    updatePreferences: (theme) => request('/users/me/preferences', { method: 'PUT', body: { theme } }),
  },
  tasks: {
    // "today" is sent from the browser so Today/Overdue follow the user's time zone.
    list: (params = {}) => request('/tasks', { params: { today: todayISO(), ...params } }),
    get: (id) => request(`/tasks/${id}`),
    create: (body) => request('/tasks', { method: 'POST', body }),
    update: (id, body) => request(`/tasks/${id}`, { method: 'PUT', body }),
    remove: (id) => request(`/tasks/${id}`, { method: 'DELETE' }),
    toggleComplete: (id) => request(`/tasks/${id}/toggle-complete`, { method: 'PATCH' }),
    toggleImportant: (id) => request(`/tasks/${id}/toggle-important`, { method: 'PATCH' }),
  },
  stats: (params = {}) => request('/stats', { params: { today: todayISO(), ...params } }),
  categories: {
    list: () => request('/categories'),
    create: (body) => request('/categories', { method: 'POST', body }),
    update: (id, body) => request(`/categories/${id}`, { method: 'PUT', body }),
    remove: (id) => request(`/categories/${id}`, { method: 'DELETE' }),
  },
  tags: {
    list: () => request('/tags'),
    remove: (id) => request(`/tags/${id}`, { method: 'DELETE' }),
  },
};
