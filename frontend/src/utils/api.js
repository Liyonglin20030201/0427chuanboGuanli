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

  getSpareParts: (planId) => api.get(`/maintenance/${planId}/spare-parts`),
  addSparePart: (planId, data) => api.post(`/maintenance/${planId}/spare-parts`, data),
  removeSparePart: (planId, itemId) => api.delete(`/maintenance/${planId}/spare-parts/${itemId}`),
  updateSparePartQuantity: (planId, itemId, data) => api.put(`/maintenance/${planId}/spare-parts/${itemId}`, data),
};

export const voyageLogApi = {
  getAll: (params) => api.get('/voyage-logs', { params }),
  getByShipId: (shipId) => api.get(`/voyage-logs/ship/${shipId}`),
  getById: (id) => api.get(`/voyage-logs/${id}`),
  create: (shipId, data) => api.post(`/voyage-logs/ship/${shipId}`, data),
  update: (id, data) => api.put(`/voyage-logs/${id}`, data),
  delete: (id) => api.delete(`/voyage-logs/${id}`),
};

export const fuelApi = {
  getRefuels: (params) => api.get('/fuel/refuels', { params }),
  getRefuelsByShipId: (shipId) => api.get(`/fuel/refuels/ship/${shipId}`),
  getRefuelById: (id) => api.get(`/fuel/refuels/${id}`),
  createRefuel: (shipId, data) => api.post(`/fuel/refuels/ship/${shipId}`, data),
  updateRefuel: (id, data) => api.put(`/fuel/refuels/${id}`, data),
  deleteRefuel: (id) => api.delete(`/fuel/refuels/${id}`),

  getConsumptions: (params) => api.get('/fuel/consumptions', { params }),
  getConsumptionsByShipId: (shipId) => api.get(`/fuel/consumptions/ship/${shipId}`),
  getAbnormalConsumptions: () => api.get('/fuel/consumptions/abnormal'),
  getConsumptionById: (id) => api.get(`/fuel/consumptions/${id}`),
  createConsumption: (shipId, data) => api.post(`/fuel/consumptions/ship/${shipId}`, data),
  deleteConsumption: (id) => api.delete(`/fuel/consumptions/${id}`),

  getRunningHours: (params) => api.get('/fuel/running-hours', { params }),
  getRunningHoursByShipId: (shipId) => api.get(`/fuel/running-hours/ship/${shipId}`),
  getRunningHoursById: (id) => api.get(`/fuel/running-hours/${id}`),
  createRunningHours: (shipId, data) => api.post(`/fuel/running-hours/ship/${shipId}`, data),
  deleteRunningHours: (id) => api.delete(`/fuel/running-hours/${id}`),

  getSettingsByShipId: (shipId) => api.get(`/fuel/settings/ship/${shipId}`),
  createSettings: (shipId, data) => api.post(`/fuel/settings/ship/${shipId}`, data),

  getEfficiencyReport: (shipId, params) => api.get(`/fuel/report/ship/${shipId}`, { params }),
};

export const inventoryApi = {
  getCategories: () => api.get('/inventory/categories'),
  getCategoryById: (id) => api.get(`/inventory/categories/${id}`),
  createCategory: (data, params) => api.post('/inventory/categories', data, { params }),
  updateCategory: (id, data, params) => api.put(`/inventory/categories/${id}`, data, { params }),
  deleteCategory: (id) => api.delete(`/inventory/categories/${id}`),

  getSpareParts: (params) => api.get('/inventory/spare-parts', { params }),
  getSparePartsByShipId: (shipId) => api.get(`/inventory/spare-parts/ship/${shipId}`),
  getLowStockItems: () => api.get('/inventory/spare-parts/low-stock'),
  searchSpareParts: (keyword) => api.get('/inventory/spare-parts/search', { params: { keyword } }),
  getSparePartById: (id) => api.get(`/inventory/spare-parts/${id}`),
  createSparePart: (data, params) => api.post('/inventory/spare-parts', data, { params }),
  updateSparePart: (id, data, params) => api.put(`/inventory/spare-parts/${id}`, data, { params }),
  deleteSparePart: (id) => api.delete(`/inventory/spare-parts/${id}`),

  processStockIn: (data, params) => api.post('/inventory/transactions/in', data, { params }),
  processStockOut: (data, params) => api.post('/inventory/transactions/out', data, { params }),
  getTransactions: (params) => api.get('/inventory/transactions', { params }),
  getTransactionsByPartId: (partId) => api.get(`/inventory/transactions/part/${partId}`),
  getTransactionById: (id) => api.get(`/inventory/transactions/${id}`),

  getPurchaseSuggestions: (params) => api.get('/inventory/purchase-suggestions', { params }),
  getPendingSuggestions: () => api.get('/inventory/purchase-suggestions/pending'),
  getSuggestionById: (id) => api.get(`/inventory/purchase-suggestions/${id}`),
  approveSuggestion: (id, approvedBy) => api.post(`/inventory/purchase-suggestions/${id}/approve`, null, { params: { approvedBy } }),
  rejectSuggestion: (id, reason) => api.post(`/inventory/purchase-suggestions/${id}/reject`, null, { params: { reason } }),

  createCheckRecord: (data, params) => api.post('/inventory/check-records', data, { params }),
  approveCheckRecord: (id, approvedBy) => api.post(`/inventory/check-records/${id}/approve`, null, { params: { approvedBy } }),
  getCheckRecordsByPartId: (partId) => api.get(`/inventory/check-records/part/${partId}`),

  getUsageHistoryByPartId: (partId) => api.get(`/inventory/usage-history/part/${partId}`),
  getUsageHistoryByShipId: (shipId) => api.get(`/inventory/usage-history/ship/${shipId}`),
};

export const voyagePlanApi = {
  getAll: (params) => api.get('/voyage-plans', { params }),
  getByShipId: (shipId) => api.get(`/voyage-plans/ship/${shipId}`),
  getByShipIdAndStatus: (shipId, status) => api.get(`/voyage-plans/ship/${shipId}/status/${status}`),
  getByStatus: (status) => api.get(`/voyage-plans/status/${status}`),
  getById: (id) => api.get(`/voyage-plans/${id}`),
  getByNumber: (voyageNumber) => api.get(`/voyage-plans/number/${voyageNumber}`),
  create: (shipId, data) => api.post(`/voyage-plans/ship/${shipId}`, data),
  update: (id, data) => api.put(`/voyage-plans/${id}`, data),
  delete: (id) => api.delete(`/voyage-plans/${id}`),

  start: (id, data) => api.put(`/voyage-plans/${id}/start`, data),
  complete: (id) => api.put(`/voyage-plans/${id}/complete`),
  cancel: (id, data) => api.put(`/voyage-plans/${id}/cancel`, data),

  getVoyageLogs: (id) => api.get(`/voyage-plans/${id}/logs`),
  addVoyageLog: (id, data) => api.post(`/voyage-plans/${id}/logs`, data),
};

export const weatherApi = {
  getData: (params) => api.get('/weather/data', { params }),
  getDataByShipId: (shipId) => api.get(`/weather/data/ship/${shipId}`),
  getDataByShipIdPaged: (shipId, params) => api.get(`/weather/data/ship/${shipId}/page`, { params }),
  getDataById: (id) => api.get(`/weather/data/${id}`),
  getDataByTimeRange: (startTime, endTime) => api.get('/weather/data/time-range', { params: { startTime, endTime } }),
  getTyphoonData: () => api.get('/weather/data/typhoon'),
  getDataByAlertLevel: (alertLevel) => api.get(`/weather/data/alert-level/${alertLevel}`),
  createData: (shipId, data) => api.post(`/weather/data/ship/${shipId}`, data),

  getAlertSettings: () => api.get('/weather/settings'),
  getAlertSettingsByShipId: (shipId) => api.get(`/weather/settings/ship/${shipId}`),
  getAlertSettingById: (id) => api.get(`/weather/settings/${id}`),
  createAlertSetting: (data) => api.post('/weather/settings', data),
  updateAlertSetting: (id, data) => api.put(`/weather/settings/${id}`, data),
  deleteAlertSetting: (id) => api.delete(`/weather/settings/${id}`),

  getNotifications: (params) => api.get('/weather/notifications', { params }),
  getNotificationsByShipId: (shipId) => api.get(`/weather/notifications/ship/${shipId}`),
  getNotificationsByShipIdPaged: (shipId, params) => api.get(`/weather/notifications/ship/${shipId}/page`, { params }),
  getPendingNotifications: () => api.get('/weather/notifications/pending'),
  getActiveNotifications: () => api.get('/weather/notifications/active'),
  getNotificationById: (id) => api.get(`/weather/notifications/${id}`),
  markNotificationAsRead: (id, data) => api.put(`/weather/notifications/${id}/read`, data),
  markNotificationAsSent: (id) => api.put(`/weather/notifications/${id}/sent`),
  dismissNotification: (id, data) => api.put(`/weather/notifications/${id}/dismiss`, data),

  getStatistics: (shipId, startTime, endTime) => api.get('/weather/statistics', { params: { shipId, startTime, endTime } }),
};

export const safetyInspectionApi = {
  getAll: () => api.get('/safety-inspections'),
  getById: (id) => api.get(`/safety-inspections/${id}`),
  getByShipId: (shipId) => api.get(`/safety-inspections/ship/${shipId}`),
  getByType: (type) => api.get(`/safety-inspections/type/${type}`),
  getByStatus: (status) => api.get(`/safety-inspections/status/${status}`),
  getByNumber: (number) => api.get(`/safety-inspections/number/${number}`),
  getUpcoming: (daysAhead) => api.get('/safety-inspections/upcoming', { params: { daysAhead } }),
  getExpiringCertificates: (daysAhead) => api.get('/safety-inspections/expiring-certificates', { params: { daysAhead } }),
  create: (shipId, data) => api.post(`/safety-inspections/ship/${shipId}`, data),
  update: (id, data) => api.put(`/safety-inspections/${id}`, data),
  delete: (id) => api.delete(`/safety-inspections/${id}`),

  getDefects: (inspectionId) => api.get(`/safety-inspections/${inspectionId}/defects`),
  addDefect: (inspectionId, data) => api.post(`/safety-inspections/${inspectionId}/defects`, data),
  updateDefect: (defectId, data) => api.put(`/safety-inspections/defects/${defectId}`, data),
  updateDefectProgress: (defectId, data) => api.put(`/safety-inspections/defects/${defectId}/progress`, data),
  verifyDefect: (defectId, data) => api.put(`/safety-inspections/defects/${defectId}/verify`, data),
  deleteDefect: (defectId) => api.delete(`/safety-inspections/defects/${defectId}`),
  getOpenDefectsByShip: (shipId) => api.get(`/safety-inspections/defects/ship/${shipId}/open`),
  getOverdueDefects: () => api.get('/safety-inspections/defects/overdue'),
  getOverdueDefectsByShip: (shipId) => api.get(`/safety-inspections/defects/overdue/ship/${shipId}`),
  getUpcomingDeadlines: (daysAhead) => api.get('/safety-inspections/defects/upcoming-deadlines', { params: { daysAhead } }),
  getDefectLogs: (defectId) => api.get(`/safety-inspections/defects/${defectId}/logs`),
  addDefectLog: (defectId, data) => api.post(`/safety-inspections/defects/${defectId}/logs`, data),

  getStatistics: () => api.get('/safety-inspections/statistics'),
  getStatisticsByShip: (shipId) => api.get(`/safety-inspections/statistics/ship/${shipId}`),
};

export const fileApi = {
  uploadDefectFiles: (defectId, formData) => {
    return api.post(`/files/defect/${defectId}/upload`, formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
      },
    });
  },
  getDefectAttachments: (defectId) => api.get(`/files/defect/${defectId}`),
  deleteAttachment: (attachmentId) => api.delete(`/files/${attachmentId}`),
  downloadAttachment: (attachmentId) => `/api/files/download/${attachmentId}`,
  previewAttachment: (attachmentId) => `/api/files/preview/${attachmentId}`,
};

export const dashboardApi = {
  getOverview: () => api.get('/dashboard/overview'),
  getCertificateStatus: () => api.get('/dashboard/certificates'),
  getExpiringCertificates: (days) => api.get('/dashboard/certificates/expiring', { params: { days } }),
  getMaintenanceStats: () => api.get('/dashboard/maintenance'),
  getCrewStats: () => api.get('/dashboard/crew'),
  getFuelTrend: (startDate, endDate) => api.get('/dashboard/fuel-trend', { params: { startDate, endDate } }),
  getVoyageStats: (startDate, endDate) => api.get('/dashboard/voyages', { params: { startDate, endDate } }),
  getSafetyDefectStats: () => api.get('/dashboard/safety-defects'),
  getHealthScore: () => api.get('/dashboard/health-score'),
  getShipsStatus: () => api.get('/dashboard/ships-status'),
  getAll: () => api.get('/dashboard/all'),

  getExpiringCertificatesReport: (days) => api.get('/dashboard/reports/certificates-expiring', { params: { days } }),
  getFuelMonthlyReport: (startDate, endDate) => api.get('/dashboard/reports/fuel-monthly', { params: { startDate, endDate } }),
  getDefectsSummaryReport: () => api.get('/dashboard/reports/defects-summary'),
};

export default api;