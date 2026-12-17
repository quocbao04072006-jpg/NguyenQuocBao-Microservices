import { productApi } from './api.js';

export const productService = {
  getAll: async () => (await productApi.get('/products')).data,
  getById: async (id) => (await productApi.get(`/products/${id}`)).data,
  search: async (name, page = 0, size = 12) =>
    (await productApi.get('/products/search', { params: { name, page, size } })).data,
  create: async (data) => (await productApi.post('/products', data)).data,
  update: async (id, data) => (await productApi.put(`/products/${id}`, data)).data,
  remove: async (id) => productApi.delete(`/products/${id}`)
};
