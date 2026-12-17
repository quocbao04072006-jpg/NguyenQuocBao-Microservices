import { orderApi } from './api.js';

export const orderService = {
  getAll: async () => (await orderApi.get('/orders')).data,
  create: async (data) => (await orderApi.post('/orders', data)).data,
  cancel: async (id) => (await orderApi.post(`/orders/${id}/cancel`)).data,
  getById: async (id) => (await orderApi.get(`/orders/${id}`)).data
};
