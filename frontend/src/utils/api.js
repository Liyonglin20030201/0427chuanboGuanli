import axios from 'axios';
import { message } from 'antd';

const API_BASE_URL = 'http://localhost:8080/api';

const api = axios.create({
  baseURL: API_BASE_URL,
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json',
  },
});

api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

api.interceptors.response.use(
  (response) => {
    return response.data;
  },
  (error) => {
    console.error('API请求错误:', error);
    const { response } = error;
    if (response) {
      console.error('错误响应数据:', response.data);
      switch (response.status) {
        case 401:
          message.error('登录已过期，请重新登录');
          localStorage.removeItem('token');
          localStorage.removeItem('user');
          window.location.href = '/login';
          break;
        case 403:
          message.error('没有权限访问该资源');
          break;
        case 404:
          message.error('请求的资源不存在');
          break;
        case 500:
          message.error('服务器内部错误');
          break;
        default:
          message.error(response.data?.message || '请求失败');
      }
    } else {
      message.error('网络错误，请稍后重试');
    }
    return Promise.reject(error);
  }
);

export const authApi = {
  login: (data) => api.post('/auth/login', data),
  register: (data) => api.post('/auth/register', data),
  getCurrentUser: () => api.get('/auth/me'),
};

export const shipApi = {
  getAll: (params) => api.get('/ships', { params }),
  getAllList: () => api.get('/ships/all'),
  getById: (id) => api.get(`/ships/${id}`),
  create: (data) => api.post('/ships', data),
  update: (id, data) => api.put(`/ships/${id}`, data),
  delete: (id) => api.delete(`/ships/${id}`),
};

export const certificateApi = {
  getByShipId: (shipId) => api.get(`/certificates/ship/${shipId}`),
  getById: (id) => api.get(`/certificates/${id}`),
  create: (shipId, data) => api.post(`/certificates/ship/${shipId}`, data),
  update: (id, data) => api.put(`/certificates/${id}`, data),
  delete: (id) => api.delete(`/certificates/${id}`),
  uploadAttachment: (id, formData) => api.post(`/certificates/${id}/upload`, formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
  }),
  getExpiring: (days) => api.get(`/certificates/expiring/${days}`),
  getExpired: () => api.get('/certificates/expired'),
};

export const shipStatusApi = {
  getAll: () => api.get('/status'),
  getByShipId: (shipId) => api.get(`/status/ship/${shipId}`),
  update: (shipId, data) => api.put(`/status/ship/${shipId}`, data),
};

export const crewApi = {
  getAll: (params) => api.get('/crew', { params }),
  getAllList: () => api.get('/crew/all'),
  getById: (id) => api.get(`/crew/${id}`),
  create: (data) => api.post('/crew', data),
  update: (id, data) => api.put(`/crew/${id}`, data),
  delete: (id) => api.delete(`/crew/${id}`),
};

export const assignmentApi = {
  getByShipId: (shipId) => api.get(`/assignments/ship/${shipId}`),
  getActiveByShipId: (shipId) => api.get(`/assignments/ship/${shipId}/active`),
  getByCrewId: (crewId) => api.get(`/assignments/crew/${crewId}`),
  getById: (id) => api.get(`/assignments/${id}`),
  create: (params, data) => api.post('/assignments', data, { params }),
  update: (id, data) => api.put(`/assignments/${id}`, data),
  delete: (id) => api.delete(`/assignments/${id}`),
};

export const maintenanceApi = {
  getByShipId: (shipId) => api.get(`/maintenance/ship/${shipId}`),
  getById: (id) => api.get(`/maintenance/${id}`),
  getUpcoming: (days) => api.get(`/maintenance/upcoming/${days}`),
  create: (shipId, data) => api.post(`/maintenance/ship/${shipId}`, data),
  update: (id, data) => api.put(`/maintenance/${id}`, data),
  complete: (id, data) => api.put(`/maintenance/${id}/complete`, data),
  delete: (id) => api.delete(`/maintenance/${id}`),
};

export const voyageLogApi = {
  getAll: (params) => api.get('/voyage-logs', { params }),
  getByShipId: (shipId) => api.get(`/voyage-logs/ship/${shipId}`),
  getById: (id) => api.get(`/voyage-logs/${id}`),
  create: (shipId, data) => api.post(`/voyage-logs/ship/${shipId}`, data),
  update: (id, data) => api.put(`/voyage-logs/${id}`, data),
  delete: (id) => api.delete(`/voyage-logs/${id}`),
};

export default api;