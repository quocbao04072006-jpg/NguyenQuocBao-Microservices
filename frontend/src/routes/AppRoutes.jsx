import { Link, Route, Routes } from 'react-router-dom';
import { getCurrentUser } from '../services/authService.js';
import { productService } from '../services/productService.js';
import { orderService } from '../services/orderService.js';
import React, { useEffect, useState } from 'react';

function ClientLayout({ children }) {
  return (
    <main>
      <header><h1><Link to="/">Football Store</Link></h1><nav><Link to="/products">Sản phẩm</Link><Link to="/admin">Quản trị</Link></nav></header>
      {children}
    </main>
  );
}

function HomePage() {
  return <ClientLayout><section className="page"><h2>Trang chủ</h2><p>Hệ thống bán hàng trang phục bóng đá bằng Spring Microservices.</p><Link className="primary" to="/products">Mua sắm ngay</Link></section></ClientLayout>;
}

function ProductsPage() {
  const [products, setProducts] = useState([]);
  const [cart, setCart] = useState([]);
  const [address, setAddress] = useState('');
  const [customerId, setCustomerId] = useState(1);
  const [message, setMessage] = useState('');
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    productService.getAll().then(setProducts).catch(error => setMessage(error.response?.data?.message || error.message));
  }, []);

  function add(product) {
    setCart(current => {
      const found = current.find(item => item.productId === product.id);
      return found
        ? current.map(item => item.productId === product.id ? { ...item, quantity: item.quantity + 1 } : item)
        : [...current, { productId: product.id, name: product.name, price: product.price, quantity: 1 }];
    });
  }

  async function createOrder() {
    if (!address || cart.length === 0) {
      setMessage('Vui lòng nhập địa chỉ và thêm sản phẩm.');
      return;
    }
    setLoading(true);
    try {
      await orderService.create({
        customerId: Number(customerId),
        shippingAddress: address,
        items: cart.map(item => ({ productId: item.productId, quantity: item.quantity }))
      });
      setCart([]);
      setAddress('');
      setMessage('Đặt hàng thành công.');
    } catch (error) {
      setMessage(error.response?.data?.message || 'Không thể đặt hàng.');
    } finally {
      setLoading(false);
    }
  }

  const total = cart.reduce((sum, item) => sum + item.price * item.quantity, 0);
  return (
    <ClientLayout>
      <section className="grid">
        <div><h2>Sản phẩm</h2><div className="products">
          {products.map(product => (
            <article className="card" key={product.id}>
              <h3>{product.name}</h3><p>{Number(product.price).toLocaleString('vi-VN')} VND</p>
              <p>Tồn kho: {product.quantity}</p>
              <button onClick={() => add(product)} disabled={loading || !product.active || product.quantity < 1}>Thêm vào giỏ</button>
            </article>
          ))}
        </div></div>
        <aside>
          <h2>Giỏ hàng</h2>
          {cart.map(item => <div className="cart-row" key={item.productId}><span>{item.name} x {item.quantity}</span><strong>{(item.price * item.quantity).toLocaleString('vi-VN')} VND</strong></div>)}
          <label>Mã khách hàng<input type="number" min="1" value={customerId} onChange={e => setCustomerId(e.target.value)} /></label>
          <label>Địa chỉ giao hàng<input value={address} onChange={e => setAddress(e.target.value)} /></label>
          <h3>Tổng: {total.toLocaleString('vi-VN')} VND</h3>
          <button className="primary" onClick={createOrder} disabled={loading}>{loading ? 'Đang xử lý...' : 'Đặt hàng'}</button>
        </aside>
      </section>
      {message && <div className="message">{message}</div>}
    </ClientLayout>
  );
}

function AdminPage() {
  const user = getCurrentUser();
  const [products, setProducts] = useState([]);
  const [orders, setOrders] = useState([]);
  const [message, setMessage] = useState('');

  async function load() {
    try {
      setProducts(await productService.getAll());
      setOrders(await orderService.getAll());
    } catch (error) {
      setMessage(error.response?.data?.message || error.message);
    }
  }

  useEffect(() => { load(); }, []);

  async function removeProduct(id) {
    if (!window.confirm('Xóa sản phẩm này?')) return;
    try { await productService.remove(id); await load(); } catch (error) { setMessage(error.response?.data?.message || error.message); }
  }

  async function cancelOrder(id) {
    try { await orderService.cancel(id); await load(); } catch (error) { setMessage(error.response?.data?.message || error.message); }
  }

  return (
    <ClientLayout>
      <section className="page">
        <h2>Bảng điều khiển quản trị</h2>
        <p>Tài khoản giả lập: {user.fullName} ({user.role})</p>
        {message && <div className="message">{message}</div>}
        <h3>Sản phẩm</h3>
        <table><thead><tr><th>ID</th><th>Tên</th><th>Giá</th><th>Tồn kho</th><th>Thao tác</th></tr></thead><tbody>
          {products.map(product => <tr key={product.id}><td>{product.id}</td><td>{product.name}</td><td>{Number(product.price).toLocaleString('vi-VN')}</td><td>{product.quantity}</td><td><button onClick={() => removeProduct(product.id)}>Xóa</button></td></tr>)}
        </tbody></table>
        <h3>Đơn hàng</h3>
        <table><thead><tr><th>ID</th><th>Khách hàng</th><th>Trạng thái</th><th>Tổng tiền</th><th>Thao tác</th></tr></thead><tbody>
          {orders.map(order => <tr key={order.id}><td>{order.id}</td><td>{order.customerId}</td><td>{order.status}</td><td>{Number(order.totalAmount).toLocaleString('vi-VN')}</td><td>{order.status !== 'CANCELLED' && order.status !== 'COMPLETED' && <button onClick={() => cancelOrder(order.id)}>Hủy</button>}</td></tr>)}
        </tbody></table>
      </section>
    </ClientLayout>
  );
}

export default function AppRoutes() {
  return <Routes><Route path="/" element={<HomePage />} /><Route path="/products" element={<ProductsPage />} /><Route path="/admin" element={<AdminPage />} /></Routes>;
}
