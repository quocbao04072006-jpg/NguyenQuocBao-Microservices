import React, { useEffect, useState } from 'react';
import { Link, Navigate, Route, Routes, useNavigate, useParams } from 'react-router-dom';
import { getCurrentUser } from '../services/authService.js';
import { productService } from '../services/productService.js';
import { orderService } from '../services/orderService.js';
import { customerService } from '../services/customerService.js';
import { promotionService } from '../services/promotionService.js';
import { inventoryService } from '../services/inventoryService.js';

function Layout({ children, admin = false }) {
  return (
    <main>
      <header>
        <h1><Link to="/">Football Store</Link></h1>
        <nav>
          <Link to="/products">Sản phẩm</Link>
          <Link to="/cart">Giỏ hàng</Link>
          <Link to="/contact">Liên hệ</Link>
          <Link to="/news">Tin tức</Link>
          <Link to="/admin">Quản trị</Link>
        </nav>
      </header>
      {admin && <aside className="sidebar"><Link to="/admin">Dashboard</Link><Link to="/admin/products">Sản phẩm</Link><Link to="/admin/orders">Đơn hàng</Link><Link to="/admin/customers">Khách hàng</Link><Link to="/admin/inventory">Kho hàng</Link><Link to="/admin/vouchers">Voucher</Link></aside>}
      {children}
    </main>
  );
}

function ErrorMessage({ message }) {
  return message ? <div className="message">{message}</div> : null;
}

function HomePage() {
  const [products, setProducts] = useState([]);
  useEffect(() => {
    productService.getAll().then(setProducts).catch(() => setProducts([]));
  }, []);
  return (
    <Layout>
      <section className="hero"><div><span>FOOTBALL COLLECTION</span><h2>Trang phục bóng đá chính hãng</h2><p>Áo đấu, giày thi đấu và phụ kiện cho người yêu bóng đá.</p><Link className="primary" to="/products">Khám phá sản phẩm</Link></div></section>
      <section className="page"><h2>Sản phẩm nổi bật</h2><ProductGrid products={products.filter(product => product.active).slice(0, 8)} /></section>
    </Layout>
  );
}

function ProductGrid({ products, onAdd }) {
  if (!products.length) return <p>Chưa có sản phẩm để hiển thị.</p>;
  return (
    <div className="products">
      {products.map(product => (
        <article className="card" key={product.id}>
          <h3><Link to={`/products/${product.id}`}>{product.name}</Link></h3>
          <p>{Number(product.price).toLocaleString('vi-VN')} VND</p>
          {product.salePrice && <p className="sale">{Number(product.salePrice).toLocaleString('vi-VN')} VND</p>}
          <p>Tồn kho: {product.quantity}</p>
          {onAdd && <button onClick={() => onAdd(product)} disabled={!product.active || product.quantity < 1}>Thêm vào giỏ</button>}
        </article>
      ))}
    </div>
  );
}

function ProductsPage() {
  const [products, setProducts] = useState([]);
  const [keyword, setKeyword] = useState('');
  const [brand, setBrand] = useState('');
  const [minPrice, setMinPrice] = useState('');
  const [maxPrice, setMaxPrice] = useState('');
  const [message, setMessage] = useState('');

  async function load() {
    try {
      const data = await productService.search(keyword, 0, 50);
      let filtered = data.content || data;
      if (brand) filtered = filtered.filter(item => String(item.brandId || '').toLowerCase() === brand.toLowerCase());
      if (minPrice) filtered = filtered.filter(item => Number(item.price) >= Number(minPrice));
      if (maxPrice) filtered = filtered.filter(item => Number(item.price) <= Number(maxPrice));
      setProducts(filtered);
    } catch (error) {
      setMessage(error.response?.data?.message || error.message);
    }
  }

  useEffect(() => { load(); }, []);

  function add(product) {
    const cart = JSON.parse(localStorage.getItem('football-cart') || '[]');
    const found = cart.find(item => item.productId === product.id);
    const updated = found
      ? cart.map(item => item.productId === product.id ? { ...item, quantity: item.quantity + 1 } : item)
      : [...cart, { productId: product.id, name: product.name, price: product.price, quantity: 1 }];
    localStorage.setItem('football-cart', JSON.stringify(updated));
  }

  return (
    <Layout>
      <section className="page">
        <h2>Tìm kiếm và lọc sản phẩm</h2>
        <ErrorMessage message={message} />
        <div className="filters">
          <input placeholder="Tên sản phẩm" value={keyword} onChange={e => setKeyword(e.target.value)} />
          <input placeholder="Thương hiệu" value={brand} onChange={e => setBrand(e.target.value)} />
          <input type="number" placeholder="Giá từ" value={minPrice} onChange={e => setMinPrice(e.target.value)} />
          <input type="number" placeholder="Giá đến" value={maxPrice} onChange={e => setMaxPrice(e.target.value)} />
          <button onClick={load}>Tìm kiếm</button>
        </div>
        <ProductGrid products={products} onAdd={add} />
      </section>
    </Layout>
  );
}

function ProductDetailPage() {
  const { id } = useParams();
  const [product, setProduct] = useState(null);
  const [size, setSize] = useState('');
  const [color, setColor] = useState('');
  const [message, setMessage] = useState('');

  useEffect(() => {
    productService.getById(id).then(setProduct).catch(error => setMessage(error.response?.data?.message || error.message));
  }, [id]);

  function add() {
    if (!size || !color) {
      setMessage('Vui lòng chọn size và màu sắc.');
      return;
    }
    const cart = JSON.parse(localStorage.getItem('football-cart') || '[]');
    cart.push({ productId: Number(id), name: product.name, price: product.price, quantity: 1, size, color });
    localStorage.setItem('football-cart', JSON.stringify(cart));
    setMessage('Đã thêm sản phẩm vào giỏ hàng.');
  }

  if (!product) return <Layout><section className="page">Đang tải sản phẩm...</section></Layout>;
  return (
    <Layout>
      <section className="page detail">
        <div><h2>{product.name}</h2><p>{product.description}</p><h3>{Number(product.price).toLocaleString('vi-VN')} VND</h3><p>Tồn kho: {product.quantity}</p></div>
        <div>
          <label>Size<select value={size} onChange={e => setSize(e.target.value)}><option value="">Chọn size</option><option>S</option><option>M</option><option>L</option><option>XL</option><option>XXL</option></select></label>
          <label>Màu sắc<select value={color} onChange={e => setColor(e.target.value)}><option value="">Chọn màu</option><option>Đỏ</option><option>Trắng</option><option>Đen</option><option>Xanh</option></select></label>
          <button className="primary" onClick={add} disabled={product.quantity < 1}>Thêm vào giỏ</button>
          <ErrorMessage message={message} />
        </div>
      </section>
    </Layout>
  );
}

function CategoryPage() {
  return <Layout><section className="page"><h2>Danh mục sản phẩm</h2><p>Xem danh mục từ dữ liệu categories tại Product Service.</p><Link to="/products">Xem tất cả sản phẩm</Link></section></Layout>;
}

function SearchPage() {
  return <Navigate to="/products" replace />;
}

function CartPage() {
  const [cart, setCart] = useState(() => JSON.parse(localStorage.getItem('football-cart') || '[]'));
  const navigate = useNavigate();

  function updateQuantity(productId, quantity) {
    const updated = cart.map(item => item.productId === productId ? { ...item, quantity: Math.max(1, quantity) } : item);
    setCart(updated);
    localStorage.setItem('football-cart', JSON.stringify(updated));
  }

  function remove(productId) {
    const updated = cart.filter(item => item.productId !== productId);
    setCart(updated);
    localStorage.setItem('football-cart', JSON.stringify(updated));
  }

  const total = cart.reduce((sum, item) => sum + Number(item.price) * item.quantity, 0);
  return (
    <Layout>
      <section className="page">
        <h2>Giỏ hàng</h2>
        {cart.map(item => (
          <div className="cart-row" key={`${item.productId}-${item.size || ''}-${item.color || ''}`}>
            <span>{item.name}{item.size ? ` - Size ${item.size}` : ''}{item.color ? ` - ${item.color}` : ''}</span>
            <input type="number" min="1" value={item.quantity} onChange={e => updateQuantity(item.productId, Number(e.target.value))} />
            <strong>{(item.price * item.quantity).toLocaleString('vi-VN')} VND</strong>
            <button onClick={() => remove(item.productId)}>Xóa</button>
          </div>
        ))}
        <h3>Tổng tiền: {total.toLocaleString('vi-VN')} VND</h3>
        <button className="primary" disabled={!cart.length} onClick={() => navigate('/checkout')}>Tiến hành thanh toán</button>
      </section>
    </Layout>
  );
}

function CheckoutPage() {
  const [cart] = useState(() => JSON.parse(localStorage.getItem('football-cart') || '[]'));
  const [customerId, setCustomerId] = useState(1);
  const [address, setAddress] = useState('');
  const [voucherCode, setVoucherCode] = useState('');
  const [voucher, setVoucher] = useState(null);
  const [message, setMessage] = useState('');
  const [loading, setLoading] = useState(false);
  const navigate = useNavigate();
  const total = cart.reduce((sum, item) => sum + Number(item.price) * item.quantity, 0);

  async function validateVoucher() {
    if (!voucherCode) return;
    try {
      const result = await promotionService.validate({ code: voucherCode, orderAmount: total });
      setVoucher(result);
      setMessage(result.message);
    } catch (error) {
      setVoucher(null);
      setMessage(error.response?.data?.message || 'Voucher không hợp lệ');
    }
  }

  async function submitOrder() {
    if (!address || !cart.length) {
      setMessage('Vui lòng nhập địa chỉ và có ít nhất một sản phẩm.');
      return;
    }
    setLoading(true);
    try {
      const result = await orderService.create({
        customerId: Number(customerId),
        shippingAddress: address,
        voucherCode: voucherCode || null,
        items: cart.map(item => ({ productId: item.productId, quantity: item.quantity }))
      });
      localStorage.removeItem('football-cart');
      navigate('/order-success', { state: { order: result } });
    } catch (error) {
      setMessage(error.response?.data?.message || 'Không thể đặt hàng');
    } finally {
      setLoading(false);
    }
  }

  return (
    <Layout>
      <section className="page checkout">
        <h2>Thanh toán</h2>
        <label>Mã khách hàng<input type="number" min="1" value={customerId} onChange={e => setCustomerId(e.target.value)} /></label>
        <label>Địa chỉ giao hàng<input value={address} onChange={e => setAddress(e.target.value)} /></label>
        <label>Voucher<input value={voucherCode} onChange={e => setVoucherCode(e.target.value)} /><button onClick={validateVoucher}>Kiểm tra</button></label>
        {voucher && <p>Giảm giá: {Number(voucher.discountAmount).toLocaleString('vi-VN')} VND - Thanh toán: {Number(voucher.finalAmount).toLocaleString('vi-VN')} VND</p>}
        <h3>Tổng: {total.toLocaleString('vi-VN')} VND</h3>
        <button className="primary" onClick={submitOrder} disabled={loading}>{loading ? 'Đang xử lý...' : 'Đặt hàng'}</button>
        <ErrorMessage message={message} />
      </section>
    </Layout>
  );
}

function OrderSuccessPage() {
  const state = window.history.state?.usr;
  const order = state?.order;
  return <Layout><section className="page"><h2>Đặt hàng thành công</h2>{order ? <p>Mã đơn: #{order.id} - Tổng tiền: {Number(order.totalAmount).toLocaleString('vi-VN')} VND</p> : <p>Đơn hàng đã được tiếp nhận.</p>}<Link to="/orders">Xem đơn hàng</Link></section></Layout>;
}

function LoginPage() {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [message, setMessage] = useState('');
  async function login() {
    try {
      const customers = await customerService.getAll();
      const user = customers.find(item => item.email === email);
      if (!user || user.status !== 'active') throw new Error('Tài khoản hoặc mật khẩu không hợp lệ');
      localStorage.setItem('football-user', JSON.stringify({ id: user.id, name: user.name, email: user.email, role: user.role }));
      setMessage('Đăng nhập thành công.');
    } catch (error) {
      setMessage(error.message);
    }
  }
  return <Layout><section className="page auth"><h2>Đăng nhập</h2><label>Email<input value={email} onChange={e => setEmail(e.target.value)} /></label><label>Mật khẩu<input type="password" value={password} onChange={e => setPassword(e.target.value)} /></label><button onClick={login}>Đăng nhập</button><ErrorMessage message={message} /></section></Layout>;
}

function RegisterPage() {
  const [form, setForm] = useState({ name: '', email: '', phone: '', password: '', role: 'customer', status: 'active' });
  const [message, setMessage] = useState('');
  async function register() {
    try {
      await customerService.register(form);
      setMessage('Đăng ký tài khoản thành công.');
    } catch (error) {
      setMessage(error.response?.data?.message || 'Không thể đăng ký');
    }
  }
  return <Layout><section className="page auth"><h2>Đăng ký</h2>{Object.keys(form).filter(key => key !== 'role' && key !== 'status').map(key => <label key={key}>{key}<input type={key === 'password' ? 'password' : 'text'} value={form[key]} onChange={e => setForm({ ...form, [key]: e.target.value })} /></label>)}<button onClick={register}>Đăng ký</button><ErrorMessage message={message} /></section></Layout>;
}

function ProfilePage() {
  const stored = JSON.parse(localStorage.getItem('football-user') || 'null');
  return <Layout><section className="page"><h2>Thông tin cá nhân</h2>{stored ? <div><p>Họ tên: {stored.name}</p><p>Email: {stored.email}</p><p>Vai trò: {stored.role}</p></div> : <p>Chưa đăng nhập.</p>}</section></Layout>;
}

function OrdersPage() {
  const [orders, setOrders] = useState([]);
  useEffect(() => { orderService.getAll().then(setOrders).catch(() => setOrders([])); }, []);
  return <Layout><section className="page"><h2>Lịch sử đơn hàng</h2>{orders.map(order => <div className="order" key={order.id}><Link to={`/orders/${order.id}`}>#{order.id} - {order.status} - {Number(order.totalAmount).toLocaleString('vi-VN')} VND</Link></div>)}</section></Layout>;
}

function OrderDetailPage() {
  const { id } = useParams();
  const [order, setOrder] = useState(null);
  useEffect(() => { orderService.getById(id).then(setOrder).catch(() => setOrder(null)); }, [id]);
  return <Layout><section className="page"><h2>Chi tiết đơn hàng</h2>{order ? <div><p>Mã đơn: #{order.id}</p><p>Trạng thái: {order.status}</p><p>Thanh toán: {order.paymentStatus || 'Chưa cập nhật'}</p><p>Tổng tiền: {Number(order.totalAmount).toLocaleString('vi-VN')} VND</p></div> : <p>Không tìm thấy đơn hàng.</p>}</section></Layout>;
}

function ContactPage() {
  const [form, setForm] = useState({ name: '', email: '', phone: '', subject: '', message: '' });
  const [status, setStatus] = useState('');
  async function submit() {
    try {
      await customerService.sendContact(form);
      setStatus('Gửi liên hệ thành công.');
      setForm({ name: '', email: '', phone: '', subject: '', message: '' });
    } catch (error) {
      setStatus(error.response?.data?.message || 'Không thể gửi liên hệ');
    }
  }
  return <Layout><section className="page auth"><h2>Liên hệ</h2>{Object.keys(form).map(key => <label key={key}>{key}{key === 'message' ? <textarea value={form[key]} onChange={e => setForm({ ...form, [key]: e.target.value })} /> : <input value={form[key]} onChange={e => setForm({ ...form, [key]: e.target.value })} />}</label>)}<button onClick={submit}>Gửi liên hệ</button><ErrorMessage message={status} /></section></Layout>;
}

function NewsPage() {
  return <Layout><section className="page"><h2>Tin tức</h2><article className="card"><h3>Cách chọn áo bóng đá phù hợp</h3><p>Ưu tiên chất liệu nhẹ, thoáng khí và kích cỡ phù hợp.</p></article><article className="card"><h3>Bảo quản giày bóng đá</h3><p>Loại bỏ bùn cát, lau khô và để giày tự nhiên ở nơi thoáng mát.</p></article></section></Layout>;
}

function AdminLayout({ children }) {
  return <Layout admin>{children}</Layout>;
}

function AdminDashboard() {
  const [products, setProducts] = useState([]);
  const [orders, setOrders] = useState([]);
  const [customers, setCustomers] = useState([]);
  const [inventory, setInventory] = useState([]);
  useEffect(() => {
    Promise.all([productService.getAll(), orderService.getAll(), customerService.getAll(), inventoryService.getAll()])
      .then(([p, o, c, i]) => { setProducts(p); setOrders(o); setCustomers(c); setInventory(i); })
      .catch(() => {});
  }, []);
  const pending = orders.filter(order => order.status === 'PENDING').length;
  const revenue = orders.filter(order => order.status !== 'CANCELLED').reduce((sum, order) => sum + Number(order.totalAmount || 0), 0);
  return <AdminLayout><section className="page"><h2>Dashboard</h2><div className="stats"><article><b>{products.length}</b><span>Sản phẩm</span></article><article><b>{customers.length}</b><span>Khách hàng</span></article><article><b>{orders.length}</b><span>Đơn hàng</span></article><article><b>{pending}</b><span>Chờ xử lý</span></article><article><b>{revenue.toLocaleString('vi-VN')} VND</b><span>Doanh thu</span></article><article><b>{inventory.filter(item => item.quantity - item.reservedQuantity <= item.reorderLevel).length}</b><span>Sắp hết hàng</span></article></div></section></AdminLayout>;
}

function AdminProducts() {
  const [products, setProducts] = useState([]);
  useEffect(() => { productService.getAll().then(setProducts).catch(() => setProducts([])); }, []);
  return <AdminLayout><section className="page"><h2>Quản lý sản phẩm</h2><table><thead><tr><th>ID</th><th>Tên</th><th>Giá</th><th>Tồn kho</th></tr></thead><tbody>{products.map(product => <tr key={product.id}><td>{product.id}</td><td>{product.name}</td><td>{Number(product.price).toLocaleString('vi-VN')}</td><td>{product.quantity}</td></tr>)}</tbody></table></section></AdminLayout>;
}

function AdminOrders() {
  const [orders, setOrders] = useState([]);
  useEffect(() => { orderService.getAll().then(setOrders).catch(() => setOrders([])); }, []);
  return <AdminLayout><section className="page"><h2>Quản lý đơn hàng</h2><table><thead><tr><th>ID</th><th>Khách hàng</th><th>Trạng thái</th><th>Tổng tiền</th></tr></thead><tbody>{orders.map(order => <tr key={order.id}><td>{order.id}</td><td>{order.customerId}</td><td>{order.status}</td><td>{Number(order.totalAmount).toLocaleString('vi-VN')}</td></tr>)}</tbody></table></section></AdminLayout>;
}

function AdminCustomers() {
  const [customers, setCustomers] = useState([]);
  useEffect(() => { customerService.getAll().then(setCustomers).catch(() => setCustomers([])); }, []);
  return <AdminLayout><section className="page"><h2>Quản lý khách hàng</h2><table><thead><tr><th>ID</th><th>Tên</th><th>Email</th><th>Vai trò</th><th>Trạng thái</th></tr></thead><tbody>{customers.map(customer => <tr key={customer.id}><td>{customer.id}</td><td>{customer.name}</td><td>{customer.email}</td><td>{customer.role}</td><td>{customer.status}</td></tr>)}</tbody></table></section></AdminLayout>;
}

function AdminInventory() {
  const [inventory, setInventory] = useState([]);
  useEffect(() => { inventoryService.getAll().then(setInventory).catch(() => setInventory([])); }, []);
  return <AdminLayout><section className="page"><h2>Quản lý tồn kho</h2><table><thead><tr><th>Biến thể</th><th>Tồn kho</th><th>Giữ chỗ</th><th>Mức cảnh báo</th></tr></thead><tbody>{inventory.map(item => <tr key={item.id}><td>{item.variantId}</td><td>{item.quantity}</td><td>{item.reservedQuantity}</td><td>{item.reorderLevel}</td></tr>)}</tbody></table></section></AdminLayout>;
}

function AdminVouchers() {
  const [vouchers, setVouchers] = useState([]);
  useEffect(() => { promotionService.getAll().then(setVouchers).catch(() => setVouchers([])); }, []);
  return <AdminLayout><section className="page"><h2>Quản lý voucher</h2><table><thead><tr><th>ID</th><th>Mã</th><th>Loại</th><th>Giá trị</th><th>Trạng thái</th></tr></thead><tbody>{vouchers.map(voucher => <tr key={voucher.id}><td>{voucher.id}</td><td>{voucher.code}</td><td>{voucher.discountType}</td><td>{voucher.discountValue}</td><td>{voucher.active ? 'Hoạt động' : 'Tắt'}</td></tr>)}</tbody></table></section></AdminLayout>;
}

export default function AppRoutes() {
  return (
    <Routes>
      <Route path="/" element={<HomePage />} />
      <Route path="/products" element={<ProductsPage />} />
      <Route path="/products/:id" element={<ProductDetailPage />} />
      <Route path="/categories" element={<CategoryPage />} />
      <Route path="/search" element={<SearchPage />} />
      <Route path="/cart" element={<CartPage />} />
      <Route path="/checkout" element={<CheckoutPage />} />
      <Route path="/order-success" element={<OrderSuccessPage />} />
      <Route path="/login" element={<LoginPage />} />
      <Route path="/register" element={<RegisterPage />} />
      <Route path="/profile" element={<ProfilePage />} />
      <Route path="/orders" element={<OrdersPage />} />
      <Route path="/orders/:id" element={<OrderDetailPage />} />
      <Route path="/contact" element={<ContactPage />} />
      <Route path="/news" element={<NewsPage />} />
      <Route path="/admin" element={<AdminDashboard />} />
      <Route path="/admin/products" element={<AdminProducts />} />
      <Route path="/admin/orders" element={<AdminOrders />} />
      <Route path="/admin/customers" element={<AdminCustomers />} />
      <Route path="/admin/inventory" element={<AdminInventory />} />
      <Route path="/admin/vouchers" element={<AdminVouchers />} />
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}
