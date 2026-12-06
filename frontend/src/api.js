const BASE = '/api/v1';

async function request(path, options = {}) {
  const res = await fetch(`${BASE}${path}`, {
    headers: { 'Content-Type': 'application/json', ...(options.headers || {}) },
    ...options,
  });

  if (res.status === 204) return null;

  const data = await res.json().catch(() => null);
  if (!res.ok) {
    const details = data?.details
      ? Object.entries(data.details).map(([k, v]) => `${k}: ${v}`).join(', ')
      : null;
    throw new Error(details || data?.message || `HTTP ${res.status}`);
  }
  return data;
}

export const api = {
  getSummary: () => request('/dashboard/summary'),

  getStores: () => request('/stores'),
  createStore: (body) => request('/stores', { method: 'POST', body: JSON.stringify(body) }),
  updateStore: (id, body) => request(`/stores/${id}`, { method: 'PUT', body: JSON.stringify(body) }),
  deleteStore: (id) => request(`/stores/${id}`, { method: 'DELETE' }),

  getCategories: () => request('/categories'),
  createCategory: (body) => request('/categories', { method: 'POST', body: JSON.stringify(body) }),
  updateCategory: (id, body) => request(`/categories/${id}`, { method: 'PUT', body: JSON.stringify(body) }),
  deleteCategory: (id) => request(`/categories/${id}`, { method: 'DELETE' }),

  getProducts: () => request('/products'),
  searchProducts: (params) => {
    const qs = new URLSearchParams();
    if (params.name) qs.set('name', params.name);
    if (params.minPrice) qs.set('minPrice', params.minPrice);
    if (params.maxPrice) qs.set('maxPrice', params.maxPrice);
    if (params.active !== '' && params.active !== undefined) qs.set('active', params.active);
    return request(`/products/search?${qs.toString()}`);
  },
  getLowStock: (threshold = 5) => request(`/products/low-stock?threshold=${threshold}`),
  createProduct: (body) => request('/products', { method: 'POST', body: JSON.stringify(body) }),
  updateProduct: (id, body) => request(`/products/${id}`, { method: 'PUT', body: JSON.stringify(body) }),
  deleteProduct: (id) => request(`/products/${id}`, { method: 'DELETE' }),

  getCustomers: () => request('/customers'),
  searchCustomers: (keyword) => request(`/customers/search?keyword=${encodeURIComponent(keyword)}`),
  getCustomerOrders: (id) => request(`/customers/${id}/orders`),
  createCustomer: (body) => request('/customers', { method: 'POST', body: JSON.stringify(body) }),
  updateCustomer: (id, body) => request(`/customers/${id}`, { method: 'PUT', body: JSON.stringify(body) }),
  deleteCustomer: (id) => request(`/customers/${id}`, { method: 'DELETE' }),

  getOrders: () => request('/orders'),
  searchOrders: (status) => request(status ? `/orders/search?status=${status}` : '/orders'),
  createOrder: (body) => request('/orders', { method: 'POST', body: JSON.stringify(body) }),
  updateOrderStatus: (id, status) => request(`/orders/${id}/status?status=${status}`, { method: 'PATCH' }),
  deleteOrder: (id) => request(`/orders/${id}`, { method: 'DELETE' }),
};
