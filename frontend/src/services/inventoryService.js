import axios from 'axios';

const api = axios.create({
  baseURL: import.meta.env.VITE_INVENTORY_API_URL || 'http://localhost:8083/api',
  timeout: 10000
});

export const inventoryService = {
  getAll: async () => (await api.get('/inventory')).data,
  getByVariant: async (variantId) => (await api.get(`/inventory/${variantId}`)).data,
  stockIn: async (data) => (await api.post('/inventory/stock-in', data)).data,
  stockOut: async (data) => (await api.post('/inventory/stock-out', data)).data,
  getTransactions: async () => (await api.get('/inventory/transactions')).data
};
