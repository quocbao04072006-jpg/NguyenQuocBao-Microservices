import { describe, expect, it } from 'vitest';
import { productApi, orderApi } from './api.js';
import { productService } from './productService.js';
import { orderService } from './orderService.js';

describe('API service configuration', () => {
  it('exports product and order API methods', () => {
    expect(productApi.get).toBeTypeOf('function');
    expect(orderApi.post).toBeTypeOf('function');
    expect(productService.getAll).toBeTypeOf('function');
    expect(orderService.create).toBeTypeOf('function');
  });
});
