import { productApi } from './api.js';

function normalizeText(value) {
  if (typeof value !== 'string') return value;
  if (!value.includes('Ã') && !value.includes('Ä') && !value.includes('Â')) return value;
  try {
    return decodeURIComponent(escape(value));
  } catch {
    return value;
  }
}

function normalizeProduct(product) {
  return {
    ...product,
    name: normalizeText(product.name),
    description: normalizeText(product.description)
  };
}

export const productService = {
  getAll: async () => (await productApi.get('/products')).data.map(normalizeProduct),
  getById: async (id) => normalizeProduct((await productApi.get(`/products/${id}`)).data),
  search: async (name, page = 0, size = 12) =>
    (await productApi.get('/products/search', { params: { name, page, size } })).data,
  create: async (data) => (await productApi.post('/products', data)).data,
  update: async (id, data) => (await productApi.put(`/products/${id}`, data)).data,
  remove: async (id) => productApi.delete(`/products/${id}`)
};
