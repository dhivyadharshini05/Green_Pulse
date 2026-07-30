import axios from 'axios';

const api = axios.create({
  baseURL: '/api',
  timeout: 15000,
  headers: { 'Content-Type': 'application/json' }
});

export const getDistricts = () => api.get('/districts').then(r => r.data);

export const getDistrict = (id) => api.get(`/districts/${id}`).then(r => r.data);

export const searchDistrict = (name) => api.get('/districts/search', { params: { name } }).then(r => r.data);

export const getDistrictHistory = (id) => api.get(`/districts/${id}/history`).then(r => r.data);

export const getMonthComparison = (id) => api.get(`/districts/${id}/month-comparison`).then(r => r.data);

export const getYearComparison = (id) => api.get(`/districts/${id}/year-comparison`).then(r => r.data);

export const getDistrictAlerts = (id) => api.get(`/districts/${id}/alerts`).then(r => r.data);

export const getDistrictSummary = (id) => api.get(`/districts/${id}/summary`).then(r => r.data);

export const getTopImproving = () => api.get('/rankings/top-improving').then(r => r.data);

export const getTopDeclining = () => api.get('/rankings/top-declining').then(r => r.data);

export const getHighestNdvi = () => api.get('/rankings/highest-ndvi').then(r => r.data);

export const getLowestNdvi = () => api.get('/rankings/lowest-ndvi').then(r => r.data);

export const getRecentAlerts = (limit = 10) => api.get('/rankings/alerts', { params: { limit } }).then(r => r.data);
