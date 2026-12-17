import axios from 'axios';

const api = axios.create({
  baseURL: import.meta.env.VITE_CUSTOMER_API_URL || 'http://localhost:8084/api',
  timeout: 10000
});

export const customerService = {
  getAll: async () => (await api.get('/customers')).data,
  getById: async (id) => (await api.get(`/customers/${id}`)).data,
  register: async (data) => (await api.post('/customers', data)).data,
  update: async (id, data) => (await api.put(`/customers/${id}`, data)).data,
  getContacts: async () => (await api.get('/contacts')).data,
  sendContact: async (data) => (await api.post('/contacts', data)).data
};
