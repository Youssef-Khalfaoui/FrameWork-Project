import React, { useEffect, useState } from 'react';
import {
  LayoutDashboard,
  Package,
  FolderTree,
  ShoppingCart,
  Users,
  Store,
  Plus,
  Search,
  Trash2,
  Pencil,
  RefreshCw,
  ExternalLink,
  Menu,
  X,
} from 'lucide-react';
import { api } from './api';
import Storefront from './Storefront.jsx';
import ProductImage from './ProductImage.jsx';

const STATUS_BADGE = {
  PENDING: 'badge-warning',
  CONFIRMED: 'badge-accent',
  SHIPPED: 'badge-neutral',
  DELIVERED: 'badge-success',
  CANCELLED: 'badge-danger',
};

function Modal({ title, onClose, children }) {
  return (
    <div className="modal-backdrop" onClick={onClose}>
      <div className="modal-panel" onClick={(e) => e.stopPropagation()}>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
          <h3 style={{ fontSize: 16, fontWeight: 600 }}>{title}</h3>
          <button className="btn" onClick={onClose}>Close</button>
        </div>
        {children}
      </div>
    </div>
  );
}

export default function App() {
  const [surface, setSurface] = useState('admin');
  const [tab, setTab] = useState('overview');
  const [mobileNavOpen, setMobileNavOpen] = useState(false);

  useEffect(() => {
    document.title = surface === 'boutique'
      ? 'Kestrel Boutique — Curated Storefront'
      : 'Kestrel Commerce — Admin Console';
  }, [surface]);
  const [stores, setStores] = useState([]);
  const [selectedStoreId, setSelectedStoreId] = useState('');
  const [summary, setSummary] = useState(null);
  const [products, setProducts] = useState([]);
  const [categories, setCategories] = useState([]);
  const [orders, setOrders] = useState([]);
  const [customers, setCustomers] = useState([]);
  const [lowStock, setLowStock] = useState([]);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const [productQuery, setProductQuery] = useState('');
  const [orderStatusFilter, setOrderStatusFilter] = useState('');
  const [customerQuery, setCustomerQuery] = useState('');

  const [productModal, setProductModal] = useState(null);
  const [categoryModal, setCategoryModal] = useState(null);
  const [customerModal, setCustomerModal] = useState(null);
  const [storeModal, setStoreModal] = useState(null);
  const [orderModal, setOrderModal] = useState(false);

  const loadAll = async () => {
    setLoading(true);
    setError('');
    try {
      const [sum, st, pr, cat, ord, cust, low] = await Promise.all([
        api.getSummary(),
        api.getStores(),
        api.getProducts(),
        api.getCategories(),
        api.getOrders(),
        api.getCustomers(),
        api.getLowStock(5),
      ]);
      setSummary(sum);
      setStores(st);
      setProducts(pr);
      setCategories(cat);
      setOrders(ord);
      setCustomers(cust);
      setLowStock(low);
    } catch (e) {
      setError(e.message);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadAll();
  }, []);

  const filterByStore = (items) => {
    if (!selectedStoreId) return items;
    return items.filter((item) => String(item.store?.id) === String(selectedStoreId));
  };

  const filteredProducts = filterByStore(products).filter(
    (p) =>
      !productQuery ||
      p.name.toLowerCase().includes(productQuery.toLowerCase()) ||
      p.sku.toLowerCase().includes(productQuery.toLowerCase())
  );

  const filteredCategories = filterByStore(categories);

  const filteredOrders = filterByStore(orders).filter(
    (o) => !orderStatusFilter || o.status === orderStatusFilter
  );

  const filteredCustomers = filterByStore(customers).filter(
    (c) =>
      !customerQuery ||
      `${c.firstName} ${c.lastName} ${c.email}`.toLowerCase().includes(customerQuery.toLowerCase())
  );

  const runAction = async (fn) => {
    setError('');
    try {
      await fn();
      await loadAll();
    } catch (e) {
      setError(e.message);
    }
  };

  if (surface === 'boutique') {
    return (
      <Storefront
        stores={stores}
        categories={categories}
        products={products}
        customers={customers}
        onOrderPlaced={loadAll}
        onSwitchToAdmin={() => setSurface('admin')}
      />
    );
  }

  return (
    <div className="shell">
      <div
        className={`sidebar-backdrop ${mobileNavOpen ? 'open' : ''}`}
        onClick={() => setMobileNavOpen(false)}
      />
      <aside className={`sidebar ${mobileNavOpen ? 'open' : ''}`}>
        <div className="brand">
          <img
            src="/kestrel-logo.jpg"
            alt="Kestrel logo"
            style={{
              width: 30,
              height: 30,
              borderRadius: 6,
              objectFit: 'cover',
              border: '1px solid var(--border-hairline)',
            }}
          />
          <div>
            <div className="brand-title">Kestrel</div>
            <div className="brand-sub">Commerce Console</div>
          </div>
        </div>

        <div className="field" style={{ padding: '0 6px' }}>
          <label>Store scope</label>
          <select
            className="select"
            value={selectedStoreId}
            onChange={(e) => setSelectedStoreId(e.target.value)}
          >
            <option value="">All Merchant Stores</option>
            {stores.map((s) => (
              <option key={s.id} value={s.id}>{s.name}</option>
            ))}
          </select>
        </div>

        <div className="nav-group">
          <div className="nav-label">Operations</div>
          {[
            { id: 'overview', label: 'Overview', icon: LayoutDashboard },
            { id: 'orders', label: 'Orders', icon: ShoppingCart },
            { id: 'customers', label: 'Customers', icon: Users },
          ].map(({ id, label, icon: Icon }) => (
            <button
              key={id}
              className={`nav-item ${tab === id ? 'active' : ''}`}
              onClick={() => { setTab(id); setMobileNavOpen(false); }}
            >
              <Icon size={16} />
              {label}
            </button>
          ))}
        </div>

        <div className="nav-group">
          <div className="nav-label">Catalog &amp; Stores</div>
          {[
            { id: 'products', label: 'Products', icon: Package },
            { id: 'categories', label: 'Categories', icon: FolderTree },
            { id: 'stores', label: 'Merchant Stores', icon: Store },
          ].map(({ id, label, icon: Icon }) => (
            <button
              key={id}
              className={`nav-item ${tab === id ? 'active' : ''}`}
              onClick={() => { setTab(id); setMobileNavOpen(false); }}
            >
              <Icon size={16} />
              {label}
            </button>
          ))}
        </div>
      </aside>

      <div className="main-area">
        <header className="topbar">
          <div style={{ display: 'flex', alignItems: 'center', gap: 10, fontSize: 13, color: 'var(--text-secondary)' }}>
            <button
              className="btn mobile-menu-btn"
              aria-label={mobileNavOpen ? 'Close navigation menu' : 'Open navigation menu'}
              onClick={() => setMobileNavOpen((v) => !v)}
              style={{ padding: '0 8px' }}
            >
              {mobileNavOpen ? <X size={16} /> : <Menu size={16} />}
            </button>
            <span style={{ fontWeight: 500, color: 'var(--text-primary)' }}>Operations Workspace</span>
            <span style={{ color: 'var(--text-muted)' }}>·</span>
            <span style={{ color: 'var(--text-muted)' }}>
              {selectedStoreId
                ? stores.find((s) => String(s.id) === String(selectedStoreId))?.name || 'Selected Store'
                : 'All Merchant Stores'}
            </span>
          </div>
          <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
            <button className="btn" onClick={() => setSurface('boutique')}>
              <ExternalLink size={14} />
              View Boutique
            </button>
            <button className="btn" onClick={loadAll} disabled={loading}>
              <RefreshCw size={14} />
              {loading ? 'Syncing...' : 'Refresh'}
            </button>
          </div>
        </header>

        <main className="page-content">
          {error && <div className="alert-error">{error}</div>}

          {tab === 'overview' && summary && (
            <>
              <div className="page-header">
                <div>
                  <h1 className="page-title">Commerce Overview</h1>
                  <p className="page-desc">Live inventory, order fulfillment, and revenue across merchant stores.</p>
                </div>
              </div>

              <div className="kpi-grid">
                <div className="card kpi-card">
                  <span className="kpi-label">Total Revenue</span>
                  <span className="kpi-value tabular-nums">€{Number(summary.totalRevenue).toLocaleString()}</span>
                  <span className="kpi-meta">{summary.totalOrders} total orders</span>
                </div>
                <div className="card kpi-card">
                  <span className="kpi-label">Pending Fulfillment</span>
                  <span className="kpi-value tabular-nums">{summary.pendingOrders}</span>
                  <span className="kpi-meta">Orders awaiting confirmation</span>
                </div>
                <div className="card kpi-card">
                  <span className="kpi-label">Catalog SKUs</span>
                  <span className="kpi-value tabular-nums">{summary.totalProducts}</span>
                  <span className="kpi-meta">{summary.lowStockProducts} low-stock alerts (&le; 5)</span>
                </div>
                <div className="card kpi-card">
                  <span className="kpi-label">Active Stores &amp; Buyers</span>
                  <span className="kpi-value tabular-nums">{summary.activeStores} / {summary.totalCustomers}</span>
                  <span className="kpi-meta">{summary.totalCategories} categories configured</span>
                </div>
              </div>

              <div className="card">
                <div className="toolbar">
                  <strong style={{ fontSize: 14 }}>Low Stock Alerts (&le; 5 units)</strong>
                  <button className="btn" onClick={() => setTab('products')}>Manage Catalog</button>
                </div>
                <div className="table-wrap">
                  <table>
                    <thead>
                      <tr>
                        <th>SKU</th>
                        <th>Product</th>
                        <th>Store</th>
                        <th>Price</th>
                        <th>Stock</th>
                      </tr>
                    </thead>
                    <tbody>
                      {lowStock.map((p) => (
                        <tr key={p.id}>
                          <td className="tabular-nums">{p.sku}</td>
                          <td>
                            <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
                              <ProductThumb url={p.imageUrl} name={p.name} categories={p.categories} />
                              <span style={{ fontWeight: 500 }}>{p.name}</span>
                            </div>
                          </td>
                          <td>{p.store?.name}</td>
                          <td className="tabular-nums">€{p.price}</td>
                          <td><span className="badge badge-warning">{p.stockQuantity} left</span></td>
                        </tr>
                      ))}
                      {lowStock.length === 0 && (
                        <tr><td colSpan={5} style={{ color: 'var(--text-muted)' }}>All SKUs are well stocked.</td></tr>
                      )}
                    </tbody>
                  </table>
                </div>
              </div>
            </>
          )}

          {tab === 'products' && (
            <>
              <div className="page-header">
                <div>
                  <h1 className="page-title">Product Catalog</h1>
                  <p className="page-desc">Manage SKUs, pricing, inventory levels, and category assignments.</p>
                </div>
                <button
                  className="btn btn-primary"
                  onClick={() => setProductModal({
                    sku: '', name: '', description: '', price: '99.00', stockQuantity: 10, active: true,
                    imageUrl: '', storeId: stores[0]?.id || 1, categoryIds: [],
                  })}
                >
                  <Plus size={15} /> Add Product
                </button>
              </div>

              <div className="card">
                <div className="toolbar">
                  <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
                    <Search size={15} color="var(--text-muted)" />
                    <input
                      className="input"
                      placeholder="Filter by name or SKU..."
                      value={productQuery}
                      onChange={(e) => setProductQuery(e.target.value)}
                    />
                  </div>
                  <span style={{ fontSize: 12, color: 'var(--text-muted)' }}>{filteredProducts.length} products</span>
                </div>
                <div className="table-wrap">
                  <table>
                    <thead>
                      <tr>
                        <th>SKU</th>
                        <th>Name</th>
                        <th>Categories</th>
                        <th>Store</th>
                        <th>Price</th>
                        <th>Stock</th>
                        <th>Status</th>
                        <th></th>
                      </tr>
                    </thead>
                    <tbody>
                      {filteredProducts.map((p) => (
                        <tr key={p.id}>
                          <td className="tabular-nums">{p.sku}</td>
                          <td>
                            <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
                              <ProductThumb url={p.imageUrl} name={p.name} categories={p.categories} />
                              <div>
                                <div style={{ fontWeight: 500 }}>{p.name}</div>
                                {p.description && (
                                  <div style={{ fontSize: 11, color: 'var(--text-muted)', maxWidth: 260, overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>
                                    {p.description}
                                  </div>
                                )}
                              </div>
                            </div>
                          </td>
                          <td>
                            {(p.categories || []).map((c) => (
                              <span key={c.id} className="badge badge-neutral" style={{ marginRight: 4 }}>{c.name}</span>
                            ))}
                          </td>
                          <td>{p.store?.name}</td>
                          <td className="tabular-nums">€{p.price}</td>
                          <td className="tabular-nums">{p.stockQuantity}</td>
                          <td>
                            <span className={`badge ${p.active ? 'badge-success' : 'badge-neutral'}`}>
                              {p.active ? 'Active' : 'Archived'}
                            </span>
                          </td>
                          <td style={{ textAlign: 'right', whiteSpace: 'nowrap' }}>
                            <button
                              className="btn"
                              aria-label={`Edit ${p.name}`}
                              style={{ marginRight: 6 }}
                              onClick={() => setProductModal({
                                id: p.id,
                                sku: p.sku,
                                name: p.name,
                                description: p.description || '',
                                price: p.price,
                                stockQuantity: p.stockQuantity,
                                active: p.active,
                                imageUrl: p.imageUrl || '',
                                storeId: p.store?.id,
                                categoryIds: (p.categories || []).map((c) => c.id),
                              })}
                            >
                              <Pencil size={13} />
                            </button>
                            <button className="btn btn-danger" aria-label={`Delete ${p.name}`} onClick={() => runAction(() => api.deleteProduct(p.id))}>
                              <Trash2 size={13} />
                            </button>
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              </div>
            </>
          )}

          {tab === 'categories' && (
            <>
              <div className="page-header">
                <div>
                  <h1 className="page-title">Categories</h1>
                  <p className="page-desc">Organize catalog taxonomy per merchant store.</p>
                </div>
                <button
                  className="btn btn-primary"
                  onClick={() => setCategoryModal({ code: '', name: '', description: '', sortOrder: 1, visible: true, storeId: stores[0]?.id || 1 })}
                >
                  <Plus size={15} /> Add Category
                </button>
              </div>
              <div className="card">
                <div className="table-wrap">
                  <table>
                    <thead>
                      <tr>
                        <th>Code</th>
                        <th>Name</th>
                        <th>Store</th>
                        <th>Sort Order</th>
                        <th>Visible</th>
                        <th></th>
                      </tr>
                    </thead>
                    <tbody>
                      {filteredCategories.map((c) => (
                        <tr key={c.id}>
                          <td className="tabular-nums">{c.code}</td>
                          <td style={{ fontWeight: 500 }}>{c.name}</td>
                          <td>{c.store?.name}</td>
                          <td className="tabular-nums">{c.sortOrder}</td>
                          <td><span className={`badge ${c.visible ? 'badge-success' : 'badge-neutral'}`}>{c.visible ? 'Visible' : 'Hidden'}</span></td>
                          <td style={{ textAlign: 'right' }}>
                            <button className="btn" style={{ marginRight: 6 }} onClick={() => setCategoryModal({ ...c, storeId: c.store?.id })}>
                              <Pencil size={13} />
                            </button>
                            <button className="btn btn-danger" onClick={() => runAction(() => api.deleteCategory(c.id))}>
                              <Trash2 size={13} />
                            </button>
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              </div>
            </>
          )}

          {tab === 'orders' && (
            <>
              <div className="page-header">
                <div>
                  <h1 className="page-title">Orders</h1>
                  <p className="page-desc">Track customer orders, line items, and fulfillment transitions.</p>
                </div>
                <button className="btn btn-primary" onClick={() => setOrderModal(true)}>
                  <Plus size={15} /> New Order
                </button>
              </div>
              <div className="card">
                <div className="toolbar">
                  <select className="select" value={orderStatusFilter} onChange={(e) => setOrderStatusFilter(e.target.value)}>
                    <option value="">All Statuses</option>
                    {['PENDING', 'CONFIRMED', 'SHIPPED', 'DELIVERED', 'CANCELLED'].map((st) => (
                      <option key={st} value={st}>{st}</option>
                    ))}
                  </select>
                  <span style={{ fontSize: 12, color: 'var(--text-muted)' }}>{filteredOrders.length} orders</span>
                </div>
                <div className="table-wrap">
                  <table>
                    <thead>
                      <tr>
                        <th>Order #</th>
                        <th>Customer</th>
                        <th>Store</th>
                        <th>Items</th>
                        <th>Total</th>
                        <th>Status</th>
                        <th>Fulfillment</th>
                      </tr>
                    </thead>
                    <tbody>
                      {filteredOrders.map((o) => (
                        <tr key={o.id}>
                          <td className="tabular-nums" style={{ fontWeight: 600 }}>{o.orderNumber}</td>
                          <td>{o.customer?.firstName} {o.customer?.lastName}</td>
                          <td>{o.store?.name}</td>
                          <td className="tabular-nums">{(o.items || []).length} line(s)</td>
                          <td className="tabular-nums" style={{ fontWeight: 600 }}>€{o.totalAmount}</td>
                          <td><span className={`badge ${STATUS_BADGE[o.status] || 'badge-neutral'}`}>{o.status}</span></td>
                          <td>
                            <select
                              className="select"
                              value={o.status}
                              disabled={o.status === 'CANCELLED' || o.status === 'DELIVERED'}
                              onChange={(e) => runAction(() => api.updateOrderStatus(o.id, e.target.value))}
                            >
                              {['PENDING', 'CONFIRMED', 'SHIPPED', 'DELIVERED', 'CANCELLED'].map((st) => (
                                <option key={st} value={st}>{st}</option>
                              ))}
                            </select>
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              </div>
            </>
          )}

          {tab === 'customers' && (
            <>
              <div className="page-header">
                <div>
                  <h1 className="page-title">Customers</h1>
                  <p className="page-desc">Manage buyer accounts and billing profiles.</p>
                </div>
                <button
                  className="btn btn-primary"
                  onClick={() => setCustomerModal({
                    firstName: '', lastName: '', email: '', phone: '', billingAddress: '', city: 'Tunis', country: 'Tunisia',
                    storeId: stores[0]?.id || 1,
                  })}
                >
                  <Plus size={15} /> Add Customer
                </button>
              </div>
              <div className="card">
                <div className="toolbar">
                  <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
                    <Search size={15} color="var(--text-muted)" />
                    <input
                      className="input"
                      placeholder="Search name or email..."
                      value={customerQuery}
                      onChange={(e) => setCustomerQuery(e.target.value)}
                    />
                  </div>
                </div>
                <div className="table-wrap">
                  <table>
                    <thead>
                      <tr>
                        <th>Name</th>
                        <th>Email</th>
                        <th>City</th>
                        <th>Store</th>
                        <th></th>
                      </tr>
                    </thead>
                    <tbody>
                      {filteredCustomers.map((c) => (
                        <tr key={c.id}>
                          <td style={{ fontWeight: 500 }}>{c.firstName} {c.lastName}</td>
                          <td>{c.email}</td>
                          <td>{c.city}, {c.country}</td>
                          <td>{c.store?.name}</td>
                          <td style={{ textAlign: 'right' }}>
                            <button className="btn" style={{ marginRight: 6 }} onClick={() => setCustomerModal({ ...c, storeId: c.store?.id })}>
                              <Pencil size={13} />
                            </button>
                            <button className="btn btn-danger" onClick={() => runAction(() => api.deleteCustomer(c.id))}>
                              <Trash2 size={13} />
                            </button>
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              </div>
            </>
          )}

          {tab === 'stores' && (
            <>
              <div className="page-header">
                <div>
                  <h1 className="page-title">Merchant Stores</h1>
                  <p className="page-desc">Multi-tenant storefronts, currencies, and contact configuration.</p>
                </div>
                <button
                  className="btn btn-primary"
                  onClick={() => setStoreModal({ code: '', name: '', currency: 'EUR', defaultLanguage: 'fr', email: '', phone: '', active: true })}
                >
                  <Plus size={15} /> Add Store
                </button>
              </div>
              <div className="card">
                <div className="table-wrap">
                  <table>
                    <thead>
                      <tr>
                        <th>Code</th>
                        <th>Store Name</th>
                        <th>Currency</th>
                        <th>Language</th>
                        <th>Email</th>
                        <th>Status</th>
                        <th></th>
                      </tr>
                    </thead>
                    <tbody>
                      {stores.map((s) => (
                        <tr key={s.id}>
                          <td className="tabular-nums">{s.code}</td>
                          <td style={{ fontWeight: 500 }}>{s.name}</td>
                          <td>{s.currency}</td>
                          <td>{s.defaultLanguage}</td>
                          <td>{s.email}</td>
                          <td><span className={`badge ${s.active ? 'badge-success' : 'badge-neutral'}`}>{s.active ? 'Active' : 'Inactive'}</span></td>
                          <td style={{ textAlign: 'right' }}>
                            <button className="btn" style={{ marginRight: 6 }} onClick={() => setStoreModal(s)}>
                              <Pencil size={13} />
                            </button>
                            <button className="btn btn-danger" onClick={() => runAction(() => api.deleteStore(s.id))}>
                              <Trash2 size={13} />
                            </button>
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              </div>
            </>
          )}
        </main>
      </div>

      {productModal && (
        <ProductModal
          initial={productModal}
          stores={stores}
          categories={categories}
          onClose={() => setProductModal(null)}
          onSave={async (payload) => {
            if (productModal.id) await api.updateProduct(productModal.id, payload);
            else await api.createProduct(payload);
            setProductModal(null);
            await loadAll();
          }}
        />
      )}

      {categoryModal && (
        <CategoryModal
          initial={categoryModal}
          stores={stores}
          onClose={() => setCategoryModal(null)}
          onSave={async (payload) => {
            if (categoryModal.id) await api.updateCategory(categoryModal.id, payload);
            else await api.createCategory(payload);
            setCategoryModal(null);
            await loadAll();
          }}
        />
      )}

      {customerModal && (
        <CustomerModal
          initial={customerModal}
          stores={stores}
          onClose={() => setCustomerModal(null)}
          onSave={async (payload) => {
            if (customerModal.id) await api.updateCustomer(customerModal.id, payload);
            else await api.createCustomer(payload);
            setCustomerModal(null);
            await loadAll();
          }}
        />
      )}

      {storeModal && (
        <StoreModal
          initial={storeModal}
          onClose={() => setStoreModal(null)}
          onSave={async (payload) => {
            if (storeModal.id) await api.updateStore(storeModal.id, payload);
            else await api.createStore(payload);
            setStoreModal(null);
            await loadAll();
          }}
        />
      )}

      {orderModal && (
        <OrderModal
          stores={stores}
          customers={customers}
          products={products}
          onClose={() => setOrderModal(false)}
          onSave={async (payload) => {
            await api.createOrder(payload);
            setOrderModal(false);
            await loadAll();
          }}
        />
      )}
    </div>
  );
}

function ProductThumb({ url, name, categories }) {
  return (
    <ProductImage
      src={url}
      alt={name}
      categories={categories}
      style={{
        width: 36, height: 36, borderRadius: 6, objectFit: 'cover',
        background: '#ffffff', border: '1px solid var(--border-hairline)', flexShrink: 0,
      }}
      fallbackWrapper={
        <div style={{
          width: 36, height: 36, borderRadius: 6, background: 'var(--bg-subtle)',
          border: '1px solid var(--border-hairline)', display: 'grid', placeItems: 'center', flexShrink: 0,
        }}>
          <Package size={15} color="var(--text-muted)" />
        </div>
      }
    />
  );
}

function ProductModal({ initial, stores, categories, onClose, onSave }) {
  const [form, setForm] = useState(initial);
  const [err, setErr] = useState('');
  const storeCats = categories.filter((c) => String(c.store?.id) === String(form.storeId));

  const submit = async (e) => {
    e.preventDefault();
    setErr('');
    try {
      await onSave({
        ...form,
        price: Number(form.price),
        stockQuantity: Number(form.stockQuantity),
        storeId: Number(form.storeId),
      });
    } catch (ex) {
      setErr(ex.message);
    }
  };

  return (
    <Modal title={initial.id ? 'Edit Product' : 'New Product'} onClose={onClose}>
      {err && <div className="alert-error">{err}</div>}
      <form onSubmit={submit} style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
        <div className="form-grid">
          <div className="field">
            <label>SKU</label>
            <input className="input" required value={form.sku} onChange={(e) => setForm({ ...form, sku: e.target.value })} />
          </div>
          <div className="field">
            <label>Store</label>
            <select className="select" value={form.storeId} onChange={(e) => setForm({ ...form, storeId: e.target.value, categoryIds: [] })}>
              {stores.map((s) => <option key={s.id} value={s.id}>{s.name}</option>)}
            </select>
          </div>
        </div>
        <div className="field">
          <label>Name</label>
          <input className="input" required value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} />
        </div>
        <div className="form-grid">
          <div className="field">
            <label>Price</label>
            <input className="input" type="number" step="0.01" min="0.01" required value={form.price} onChange={(e) => setForm({ ...form, price: e.target.value })} />
          </div>
          <div className="field">
            <label>Stock Quantity</label>
            <input className="input" type="number" min="0" required value={form.stockQuantity} onChange={(e) => setForm({ ...form, stockQuantity: e.target.value })} />
          </div>
        </div>
        <div className="field">
          <label>Image URL</label>
          <input className="input" placeholder="https://..." value={form.imageUrl || ''} onChange={(e) => setForm({ ...form, imageUrl: e.target.value })} />
        </div>
        <div className="field">
          <label>Category</label>
          <select
            className="select"
            value={form.categoryIds?.[0] || ''}
            onChange={(e) => setForm({ ...form, categoryIds: e.target.value ? [Number(e.target.value)] : [] })}
          >
            <option value="">None</option>
            {storeCats.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
          </select>
        </div>
        <div style={{ display: 'flex', justifyContent: 'flex-end', gap: 8, marginTop: 6 }}>
          <button type="button" className="btn" onClick={onClose}>Cancel</button>
          <button type="submit" className="btn btn-primary">Save Product</button>
        </div>
      </form>
    </Modal>
  );
}

function CategoryModal({ initial, stores, onClose, onSave }) {
  const [form, setForm] = useState(initial);
  const [err, setErr] = useState('');
  const submit = async (e) => {
    e.preventDefault();
    setErr('');
    try {
      await onSave({ ...form, sortOrder: Number(form.sortOrder), storeId: Number(form.storeId) });
    } catch (ex) { setErr(ex.message); }
  };
  return (
    <Modal title={initial.id ? 'Edit Category' : 'New Category'} onClose={onClose}>
      {err && <div className="alert-error">{err}</div>}
      <form onSubmit={submit} style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
        <div className="form-grid">
          <div className="field"><label>Code</label><input className="input" required value={form.code} onChange={(e) => setForm({ ...form, code: e.target.value })} /></div>
          <div className="field"><label>Store</label><select className="select" value={form.storeId} onChange={(e) => setForm({ ...form, storeId: e.target.value })}>{stores.map((s) => <option key={s.id} value={s.id}>{s.name}</option>)}</select></div>
        </div>
        <div className="field"><label>Name</label><input className="input" required value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} /></div>
        <div className="field"><label>Sort Order</label><input className="input" type="number" min="0" value={form.sortOrder} onChange={(e) => setForm({ ...form, sortOrder: e.target.value })} /></div>
        <div style={{ display: 'flex', justifyContent: 'flex-end', gap: 8 }}>
          <button type="button" className="btn" onClick={onClose}>Cancel</button>
          <button type="submit" className="btn btn-primary">Save Category</button>
        </div>
      </form>
    </Modal>
  );
}

function CustomerModal({ initial, stores, onClose, onSave }) {
  const [form, setForm] = useState(initial);
  const [err, setErr] = useState('');
  const submit = async (e) => {
    e.preventDefault();
    setErr('');
    try { await onSave({ ...form, storeId: Number(form.storeId) }); } catch (ex) { setErr(ex.message); }
  };
  return (
    <Modal title={initial.id ? 'Edit Customer' : 'New Customer'} onClose={onClose}>
      {err && <div className="alert-error">{err}</div>}
      <form onSubmit={submit} style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
        <div className="form-grid">
          <div className="field"><label>First Name</label><input className="input" required value={form.firstName} onChange={(e) => setForm({ ...form, firstName: e.target.value })} /></div>
          <div className="field"><label>Last Name</label><input className="input" required value={form.lastName} onChange={(e) => setForm({ ...form, lastName: e.target.value })} /></div>
        </div>
        <div className="form-grid">
          <div className="field"><label>Email</label><input className="input" type="email" required value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} /></div>
          <div className="field"><label>Store</label><select className="select" value={form.storeId} onChange={(e) => setForm({ ...form, storeId: e.target.value })}>{stores.map((s) => <option key={s.id} value={s.id}>{s.name}</option>)}</select></div>
        </div>
        <div className="field"><label>Billing Address</label><input className="input" required value={form.billingAddress} onChange={(e) => setForm({ ...form, billingAddress: e.target.value })} /></div>
        <div className="form-grid">
          <div className="field"><label>City</label><input className="input" required value={form.city} onChange={(e) => setForm({ ...form, city: e.target.value })} /></div>
          <div className="field"><label>Country</label><input className="input" required value={form.country} onChange={(e) => setForm({ ...form, country: e.target.value })} /></div>
        </div>
        <div style={{ display: 'flex', justifyContent: 'flex-end', gap: 8 }}>
          <button type="button" className="btn" onClick={onClose}>Cancel</button>
          <button type="submit" className="btn btn-primary">Save Customer</button>
        </div>
      </form>
    </Modal>
  );
}

function StoreModal({ initial, onClose, onSave }) {
  const [form, setForm] = useState(initial);
  const [err, setErr] = useState('');
  const submit = async (e) => {
    e.preventDefault();
    setErr('');
    try { await onSave(form); } catch (ex) { setErr(ex.message); }
  };
  return (
    <Modal title={initial.id ? 'Edit Store' : 'New Store'} onClose={onClose}>
      {err && <div className="alert-error">{err}</div>}
      <form onSubmit={submit} style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
        <div className="form-grid">
          <div className="field"><label>Code</label><input className="input" required value={form.code} onChange={(e) => setForm({ ...form, code: e.target.value })} /></div>
          <div className="field"><label>Name</label><input className="input" required value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} /></div>
        </div>
        <div className="form-grid">
          <div className="field"><label>Currency (ISO 3)</label><input className="input" maxLength={3} required value={form.currency} onChange={(e) => setForm({ ...form, currency: e.target.value })} /></div>
          <div className="field"><label>Language</label><input className="input" required value={form.defaultLanguage} onChange={(e) => setForm({ ...form, defaultLanguage: e.target.value })} /></div>
        </div>
        <div className="field"><label>Email</label><input className="input" type="email" required value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} /></div>
        <div style={{ display: 'flex', justifyContent: 'flex-end', gap: 8 }}>
          <button type="button" className="btn" onClick={onClose}>Cancel</button>
          <button type="submit" className="btn btn-primary">Save Store</button>
        </div>
      </form>
    </Modal>
  );
}

function OrderModal({ stores, customers, products, onClose, onSave }) {
  const [storeId, setStoreId] = useState(stores[0]?.id || 1);
  const storeCustomers = customers.filter((c) => String(c.store?.id) === String(storeId));
  const [customerId, setCustomerId] = useState(storeCustomers[0]?.id || customers[0]?.id || 1);
  const [productId, setProductId] = useState(products[0]?.id || 1);
  const [quantity, setQuantity] = useState(1);
  const [shippingAddress, setShippingAddress] = useState('18 Avenue Habib Bourguiba, Tunis');
  const [err, setErr] = useState('');

  const submit = async (e) => {
    e.preventDefault();
    setErr('');
    try {
      await onSave({
        storeId: Number(storeId),
        customerId: Number(customerId),
        shippingAddress,
        items: [{ productId: Number(productId), quantity: Number(quantity) }],
      });
    } catch (ex) { setErr(ex.message); }
  };

  return (
    <Modal title="Create Order" onClose={onClose}>
      {err && <div className="alert-error">{err}</div>}
      <form onSubmit={submit} style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
        <div className="form-grid">
          <div className="field">
            <label>Store</label>
            <select className="select" value={storeId} onChange={(e) => {
              const sid = e.target.value;
              setStoreId(sid);
              const match = customers.find((c) => String(c.store?.id) === String(sid));
              if (match) setCustomerId(match.id);
            }}>
              {stores.map((s) => <option key={s.id} value={s.id}>{s.name}</option>)}
            </select>
          </div>
          <div className="field">
            <label>Customer</label>
            <select className="select" value={customerId} onChange={(e) => setCustomerId(e.target.value)}>
              {storeCustomers.map((c) => <option key={c.id} value={c.id}>{c.firstName} {c.lastName}</option>)}
            </select>
          </div>
        </div>
        <div className="form-grid">
          <div className="field">
            <label>Product</label>
            <select className="select" value={productId} onChange={(e) => setProductId(e.target.value)}>
              {products.map((p) => <option key={p.id} value={p.id}>{p.name} (stock: {p.stockQuantity})</option>)}
            </select>
          </div>
          <div className="field">
            <label>Quantity</label>
            <input className="input" type="number" min="1" required value={quantity} onChange={(e) => setQuantity(e.target.value)} />
          </div>
        </div>
        <div className="field">
          <label>Shipping Address</label>
          <input className="input" required value={shippingAddress} onChange={(e) => setShippingAddress(e.target.value)} />
        </div>
        <div style={{ display: 'flex', justifyContent: 'flex-end', gap: 8 }}>
          <button type="button" className="btn" onClick={onClose}>Cancel</button>
          <button type="submit" className="btn btn-primary">Place Order</button>
        </div>
      </form>
    </Modal>
  );
}
