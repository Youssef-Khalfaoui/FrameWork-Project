import React, { useMemo, useState } from 'react';
import {
  ShoppingBag,
  Search,
  Plus,
  Minus,
  Trash2,
  ArrowLeft,
  CheckCircle2,
  Package,
} from 'lucide-react';
import { api } from './api';
import ProductImage from './ProductImage.jsx';

export default function Storefront({
  stores,
  categories,
  products,
  customers,
  onOrderPlaced,
  onSwitchToAdmin,
}) {
  const [storeId, setStoreId] = useState('');
  const [categoryId, setCategoryId] = useState('');
  const [query, setQuery] = useState('');
  const [cart, setCart] = useState([]);
  const [drawerOpen, setDrawerOpen] = useState(false);
  const [selectedProduct, setSelectedProduct] = useState(null);
  const [customerId, setCustomerId] = useState('');
  const [shippingAddress, setShippingAddress] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const [checkoutError, setCheckoutError] = useState('');
  const [orderConfirmation, setOrderConfirmation] = useState(null);

  const activeProducts = useMemo(() => {
    return products.filter((p) => {
      if (!p.active) return false;
      if (storeId && String(p.store?.id) !== String(storeId)) return false;
      if (categoryId && !(p.categories || []).some((c) => String(c.id) === String(categoryId))) return false;
      if (query) {
        const q = query.toLowerCase();
        const match =
          p.name.toLowerCase().includes(q) ||
          p.sku.toLowerCase().includes(q) ||
          (p.description || '').toLowerCase().includes(q);
        if (!match) return false;
      }
      return true;
    });
  }, [products, storeId, categoryId, query]);

  const visibleCategories = useMemo(() => {
    return categories.filter((c) => c.visible && (!storeId || String(c.store?.id) === String(storeId)));
  }, [categories, storeId]);

  const cartCount = cart.reduce((sum, item) => sum + item.quantity, 0);
  const cartSubtotal = cart.reduce((sum, item) => sum + Number(item.product.price) * item.quantity, 0);

  const getCartQty = (productId) => cart.find((i) => i.product.id === productId)?.quantity || 0;

  const addToCart = (product, qty = 1) => {
    setOrderConfirmation(null);
    setCart((prev) => {
      const existing = prev.find((i) => i.product.id === product.id);
      const currentQty = existing ? existing.quantity : 0;
      const nextQty = Math.min(product.stockQuantity, currentQty + qty);
      if (nextQty <= 0) return prev;
      if (existing) {
        return prev.map((i) => (i.product.id === product.id ? { ...i, quantity: nextQty } : i));
      }
      return [...prev, { product, quantity: nextQty }];
    });
  };

  const updateCartQty = (productId, delta) => {
    setCart((prev) =>
      prev
        .map((item) => {
          if (item.product.id !== productId) return item;
          const next = Math.min(item.product.stockQuantity, item.quantity + delta);
          return next > 0 ? { ...item, quantity: next } : null;
        })
        .filter(Boolean)
    );
  };

  const removeFromCart = (productId) => {
    setCart((prev) => prev.filter((i) => i.product.id !== productId));
  };

  const cartStoreId = cart[0]?.product?.store?.id || storeId || stores[0]?.id;
  const eligibleCustomers = customers.filter((c) => String(c.store?.id) === String(cartStoreId));
  const activeCustomerId = customerId && eligibleCustomers.some((c) => String(c.id) === String(customerId))
    ? customerId
    : eligibleCustomers[0]?.id || '';

  const handleCheckout = async (e) => {
    e.preventDefault();
    if (cart.length === 0) return;
    setCheckoutError('');

    const targetStoreId = cart[0].product.store?.id;
    const mismatch = cart.some((item) => item.product.store?.id !== targetStoreId);
    if (mismatch) {
      setCheckoutError('Please keep items from one merchant store per order.');
      return;
    }

    const chosenCustomer = eligibleCustomers.find((c) => String(c.id) === String(activeCustomerId));
    if (!chosenCustomer) {
      setCheckoutError('Please select a customer account for this store.');
      return;
    }

    setSubmitting(true);
    try {
      const created = await api.createOrder({
        storeId: Number(targetStoreId),
        customerId: Number(chosenCustomer.id),
        shippingAddress: shippingAddress.trim() || `${chosenCustomer.billingAddress}, ${chosenCustomer.city}`,
        items: cart.map((item) => ({
          productId: item.product.id,
          quantity: item.quantity,
        })),
      });
      setCart([]);
      setOrderConfirmation(created);
      await onOrderPlaced();
    } catch (err) {
      setCheckoutError(err.message);
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="storefront-wrap">
      <header className="storefront-nav">
        <div style={{ display: 'flex', alignItems: 'center', gap: 14 }}>
          <img
            src="/kestrel-logo.jpg"
            alt="Kestrel Boutique"
            style={{
              width: 30,
              height: 30,
              borderRadius: 6,
              objectFit: 'cover',
              border: '1px solid var(--border-hairline)',
            }}
          />
          <div>
            <div className="brand-title">Kestrel Boutique</div>
            <div className="brand-sub">Curated Commerce Storefront</div>
          </div>
        </div>

        <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
          <select
            className="select"
            value={storeId}
            onChange={(e) => {
              setStoreId(e.target.value);
              setCategoryId('');
            }}
          >
            <option value="">All Boutiques</option>
            {stores.filter((s) => s.active).map((s) => (
              <option key={s.id} value={s.id}>{s.name}</option>
            ))}
          </select>

          <button className="btn" onClick={onSwitchToAdmin}>
            <ArrowLeft size={14} />
            Admin Console
          </button>

          <button className="btn btn-primary" onClick={() => setDrawerOpen(true)}>
            <ShoppingBag size={14} />
            Bag ({cartCount})
          </button>
        </div>
      </header>

      <main className="storefront-container">
        <div className="page-header" style={{ flexWrap: 'wrap' }}>
          <div>
            <h1 className="page-title">Boutique Collection</h1>
            <p className="page-desc">
              Explore {activeProducts.length} curated items across workstations, mobile devices, timepieces, and lifestyle essentials.
            </p>
          </div>
          <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
            <Search size={15} color="var(--text-muted)" />
            <input
              className="input"
              style={{ width: 250 }}
              placeholder="Search products, SKUs..."
              value={query}
              onChange={(e) => setQuery(e.target.value)}
            />
          </div>
        </div>

        <div className="pill-row">
          <button
            className={`pill ${categoryId === '' ? 'active' : ''}`}
            onClick={() => setCategoryId('')}
          >
            All Categories
          </button>
          {visibleCategories.map((c) => (
            <button
              key={c.id}
              className={`pill ${String(categoryId) === String(c.id) ? 'active' : ''}`}
              onClick={() => setCategoryId(String(c.id))}
            >
              {c.name}
            </button>
          ))}
        </div>

        <div className="product-grid">
          {activeProducts.map((p) => {
            const inCart = getCartQty(p.id);
            const remaining = p.stockQuantity - inCart;
            return (
              <div key={p.id} className="product-card">
                <div className="product-card-media" onClick={() => setSelectedProduct(p)}>
                  <ProductImage src={p.imageUrl} alt={p.name} categories={p.categories} loading="lazy" fallbackSize={36} />
                </div>
                <div className="product-card-body">
                  <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: 6 }}>
                    <span className="badge badge-neutral">{p.categories?.[0]?.name || p.store?.name}</span>
                    {p.stockQuantity <= 0 ? (
                      <span className="badge badge-danger">Out of stock</span>
                    ) : p.stockQuantity <= 5 ? (
                      <span className="badge badge-warning">{p.stockQuantity} left</span>
                    ) : (
                      <span style={{ fontSize: 11, color: 'var(--text-muted)' }}>In stock</span>
                    )}
                  </div>
                  <div className="product-card-title" onClick={() => setSelectedProduct(p)}>
                    {p.name}
                  </div>
                  <div className="product-card-desc">{p.description}</div>
                  <div className="product-card-footer">
                    <span className="tabular-nums" style={{ fontSize: 15, fontWeight: 600 }}>
                      €{Number(p.price).toLocaleString(undefined, { minimumFractionDigits: 2, maximumFractionDigits: 2 })}
                    </span>
                    <button
                      className="btn btn-primary"
                      disabled={remaining <= 0}
                      onClick={() => addToCart(p, 1)}
                    >
                      <Plus size={13} />
                      {inCart > 0 ? `Add (${inCart})` : 'Select'}
                    </button>
                  </div>
                </div>
              </div>
            );
          })}
        </div>

        {activeProducts.length === 0 && (
          <div className="card" style={{ padding: 36, textAlign: 'center', color: 'var(--text-muted)' }}>
            No products match your current filter.
          </div>
        )}
      </main>

      {selectedProduct && (
        <div className="modal-backdrop" onClick={() => setSelectedProduct(null)}>
          <div className="modal-panel" style={{ maxWidth: 560 }} onClick={(e) => e.stopPropagation()}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
              <span className="badge badge-neutral">{selectedProduct.sku}</span>
              <button className="btn" onClick={() => setSelectedProduct(null)}>Close</button>
            </div>
            <div style={{ height: 240, background: '#ffffff', borderRadius: 8, display: 'grid', placeItems: 'center', padding: 16 }}>
              <ProductImage
                src={selectedProduct.imageUrl}
                alt={selectedProduct.name}
                categories={selectedProduct.categories}
                style={{ maxHeight: 208, maxWidth: '100%', objectFit: 'contain' }}
                fallbackSize={44}
              />
            </div>
            <div>
              <h2 style={{ fontSize: 18, fontWeight: 600 }}>{selectedProduct.name}</h2>
              <p style={{ fontSize: 13, color: 'var(--text-secondary)', marginTop: 6, lineHeight: 1.5 }}>
                {selectedProduct.description}
              </p>
            </div>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', paddingTop: 12, borderTop: '1px solid var(--border-hairline)' }}>
              <div>
                <div className="tabular-nums" style={{ fontSize: 20, fontWeight: 600 }}>€{selectedProduct.price}</div>
                <div style={{ fontSize: 12, color: 'var(--text-muted)' }}>
                  {selectedProduct.store?.name} · {selectedProduct.stockQuantity} available
                </div>
              </div>
              <button
                className="btn btn-primary"
                disabled={selectedProduct.stockQuantity - getCartQty(selectedProduct.id) <= 0}
                onClick={() => {
                  addToCart(selectedProduct, 1);
                  setSelectedProduct(null);
                  setDrawerOpen(true);
                }}
              >
                <ShoppingBag size={14} /> Add to Bag
              </button>
            </div>
          </div>
        </div>
      )}

      {drawerOpen && (
        <div className="drawer-backdrop" onClick={() => setDrawerOpen(false)}>
          <div className="drawer-panel" onClick={(e) => e.stopPropagation()}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
              <h3 style={{ fontSize: 16, fontWeight: 600 }}>Your Bag ({cartCount})</h3>
              <button className="btn" onClick={() => setDrawerOpen(false)}>Close</button>
            </div>

            {orderConfirmation && (
              <div className="alert-success" style={{ display: 'flex', flexDirection: 'column', gap: 6 }}>
                <div style={{ display: 'flex', alignItems: 'center', gap: 6, fontWeight: 600 }}>
                  <CheckCircle2 size={15} /> Order Placed: {orderConfirmation.orderNumber}
                </div>
                <div>
                  Total: €{orderConfirmation.totalAmount} · Status: {orderConfirmation.status}
                </div>
              </div>
            )}

            {checkoutError && <div className="alert-error">{checkoutError}</div>}

            {cart.length === 0 ? (
              <div style={{ padding: '40px 0', textAlign: 'center', color: 'var(--text-muted)', fontSize: 13 }}>
                Your bag is empty. Select products from the boutique to begin an order.
              </div>
            ) : (
              <>
                <div style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
                  {cart.map(({ product, quantity }) => (
                    <div
                      key={product.id}
                      style={{
                        display: 'flex',
                        gap: 12,
                        padding: 12,
                        borderRadius: 8,
                        border: '1px solid var(--border-hairline)',
                        background: 'var(--bg-canvas)',
                      }}
                    >
                      <div style={{ width: 48, height: 48, borderRadius: 6, background: '#ffffff', padding: 4, display: 'grid', placeItems: 'center', flexShrink: 0 }}>
                        <ProductImage
                          src={product.imageUrl}
                          alt={product.name}
                          categories={product.categories}
                          style={{ width: '100%', height: '100%', objectFit: 'contain' }}
                          fallbackSize={20}
                        />
                      </div>
                      <div style={{ flex: 1, minWidth: 0 }}>
                        <div style={{ fontSize: 13, fontWeight: 600, whiteSpace: 'nowrap', overflow: 'hidden', textOverflow: 'ellipsis' }}>
                          {product.name}
                        </div>
                        <div className="tabular-nums" style={{ fontSize: 12, color: 'var(--text-muted)', marginTop: 2 }}>
                          €{product.price} × {quantity}
                        </div>
                        <div style={{ display: 'flex', alignItems: 'center', gap: 6, marginTop: 8 }}>
                          <button className="btn" style={{ height: 26, padding: '0 8px' }} onClick={() => updateCartQty(product.id, -1)}>
                            <Minus size={12} />
                          </button>
                          <span className="tabular-nums" style={{ fontSize: 12, minWidth: 18, textAlign: 'center' }}>{quantity}</span>
                          <button
                            className="btn"
                            style={{ height: 26, padding: '0 8px' }}
                            disabled={quantity >= product.stockQuantity}
                            onClick={() => updateCartQty(product.id, 1)}
                          >
                            <Plus size={12} />
                          </button>
                          <button className="btn btn-danger" style={{ height: 26, padding: '0 8px', marginLeft: 'auto' }} onClick={() => removeFromCart(product.id)}>
                            <Trash2 size={12} />
                          </button>
                        </div>
                      </div>
                    </div>
                  ))}
                </div>

                <form onSubmit={handleCheckout} style={{ marginTop: 'auto', display: 'flex', flexDirection: 'column', gap: 12, paddingTop: 16, borderTop: '1px solid var(--border-hairline)' }}>
                  <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: 15, fontWeight: 600 }}>
                    <span>Subtotal</span>
                    <span className="tabular-nums">€{cartSubtotal.toLocaleString(undefined, { minimumFractionDigits: 2, maximumFractionDigits: 2 })}</span>
                  </div>
                  <div className="field">
                    <label>Customer Account</label>
                    <select className="select" value={activeCustomerId} onChange={(e) => setCustomerId(e.target.value)}>
                      {eligibleCustomers.map((c) => (
                        <option key={c.id} value={c.id}>{c.firstName} {c.lastName} ({c.city})</option>
                      ))}
                    </select>
                  </div>
                  <div className="field">
                    <label>Shipping Address</label>
                    <input
                      className="input"
                      placeholder="Leave blank to use customer billing address"
                      value={shippingAddress}
                      onChange={(e) => setShippingAddress(e.target.value)}
                    />
                  </div>
                  <button type="submit" className="btn btn-primary" disabled={submitting} style={{ justifyContent: 'center', height: 38 }}>
                    {submitting ? 'Placing Order...' : 'Complete Order'}
                  </button>
                </form>
              </>
            )}
          </div>
        </div>
      )}
    </div>
  );
}
