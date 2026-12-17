import axios from 'axios';

const api = axios.create({
  baseURL: import.meta.env.VITE_PROMOTION_API_URL || 'http://localhost:8085/api',
  timeout: 10000
});

export const promotionService = {
  getAll: async () => (await api.get('/vouchers')).data,
  validate: async (data) => (await api.post('/vouchers/validate', data)).data,
  create: async (data) => (await api.post('/vouchers', data)).data,
  update: async (id, data) => (await api.put(`/vouchers/${id}`, data)).data,
  remove: async (id) => api.delete(`/vouchers/${id}`)
};
