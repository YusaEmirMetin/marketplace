import React, { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import axios from 'axios';
import { TriangleAlert, LayoutDashboard, ShoppingBag, Heart, Settings, Trash2, CreditCard } from 'lucide-react';
import toast from 'react-hot-toast';
import { useAuth } from '../context/AuthContext';

interface CartItem {
  id: number;
  productId: number;
  productName: string;
  quantity: number;
  price: number;
}

interface CartResponse {
  email: string;
  items: CartItem[];
  totalPrice: number;
}

export const Cart = () => {
  const [cart, setCart] = useState<CartResponse | null>(null);
  const [loading, setLoading] = useState(true);
  const { user } = useAuth();
  const navigate = useNavigate();

  const fetchCart = async () => {
    try {
      setLoading(true);
      const res = await axios.get('http://localhost:8080/api/cart');
      setCart(res.data);
    } catch (err) {
      toast.error('Sepet bilgileri alınamadı.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchCart();
  }, [user]);

  const handleRemove = async (productId: number) => {
    try {
      await axios.delete(`http://localhost:8080/api/cart/remove/${productId}`);
      toast.success('Ürün sepetten silindi.');
      fetchCart();
    } catch (err) {
      toast.error('Ürün silinirken hata oluştu.');
    }
  };

  const handleCheckout = async () => {
    try {
      await axios.post('http://localhost:8080/api/orders/checkout');
      toast.success('Sipariş başarıyla oluşturuldu! ✅');
      navigate('/orders');
    } catch (err) {
      toast.error('Checkout işlemi başarısız.');
    }
  };

  return (
    <div className="layout-container">
      {/* SIDEBAR */}
      <aside className="sidebar">
        <div className="logo">
          <div className="logo-icon">
            <TriangleAlert size={20} color="white" />
          </div>
          <span>AURA<span style={{fontWeight: 300, fontSize: '12px', display:'block', color: 'var(--text-secondary)'}}>MARKET</span></span>
        </div>

        <nav className="nav-menu">
          <Link to="/" className="nav-item"><LayoutDashboard size={20} /> Dashboard</Link>
          <Link to="/cart" className="nav-item active"><ShoppingBag size={20} /> Sepetim</Link>
          <Link to="/orders" className="nav-item"><Heart size={20} /> Siparişlerim</Link>
          
          <div style={{ marginTop: 'auto', borderTop: '1px solid rgba(255,255,255,0.1)', paddingTop: '15px' }}></div>
          <div className="nav-item" style={{ color: 'var(--accent-teal)' }}><Settings size={20} /> Profilim</div>
        </nav>
      </aside>

      <main className="main-content">
        <header className="glass-panel glass-header" style={{ padding: '20px' }}>
            <h2 className="section-title" style={{ margin: 0 }}>Sepetim</h2>
        </header>

        <div style={{ marginTop: '20px' }}>
          {loading ? (
             <div style={{ textAlign: 'center', color: 'var(--accent-teal)' }}>Yükleniyor...</div>
          ) : !cart || cart.items.length === 0 ? (
            <div className="glass-panel" style={{ padding: '40px', textAlign: 'center' }}>
                <ShoppingBag size={48} color="var(--text-secondary)" style={{ marginBottom: '20px' }} />
                <h3>Sepetiniz şu an boş.</h3>
                <p style={{ color: 'var(--text-secondary)', marginBottom: '20px' }}>Aura Market'in eşsiz ürünlerine göz atmak için alışverişe başlayın.</p>
                <Link to="/" className="btn-primary" style={{ display: 'inline-block', textDecoration: 'none' }}>Alışverişe Devam Et</Link>
            </div>
          ) : (
            <div style={{ display: 'grid', gridTemplateColumns: '2fr 1fr', gap: '20px' }}>
                <div style={{ display: 'flex', flexDirection: 'column', gap: '15px' }}>
                    {cart.items.map(item => (
                        <div key={item.id} className="glass-panel" style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', padding: '20px' }}>
                            <div>
                                <h4 style={{ margin: '0 0 5px 0' }}>{item.productName}</h4>
                                <span style={{ color: 'var(--text-secondary)', fontSize: '13px' }}>Birim Fiyat: ${item.price}</span>
                            </div>
                            <div style={{ display: 'flex', alignItems: 'center', gap: '20px' }}>
                                <span style={{ fontWeight: 'bold' }}>x{item.quantity}</span>
                                <span style={{ color: 'var(--accent-teal)', fontSize: '18px', fontWeight: 'bold' }}>${(item.quantity * item.price).toFixed(2)}</span>
                                <button onClick={() => handleRemove(item.productId)} style={{ background: 'transparent', border: 'none', color: '#EF4444', cursor: 'pointer' }}>
                                    <Trash2 size={20} />
                                </button>
                            </div>
                        </div>
                    ))}
                </div>

                <div className="glass-panel" style={{ maxHeight: '250px', padding: '25px' }}>
                    <h3 style={{ marginBottom: '20px' }}>Sipariş Özeti</h3>
                    <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '10px' }}>
                        <span>Ara Toplam</span>
                        <span>${cart.totalPrice.toFixed(2)}</span>
                    </div>
                    <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '20px', color: 'var(--text-secondary)' }}>
                        <span>Kargo</span>
                        <span>Ücretsiz</span>
                    </div>
                    <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '20px', fontSize: '18px', fontWeight: 'bold', color: 'var(--accent-teal)' }}>
                        <span>Toplam</span>
                        <span>${cart.totalPrice.toFixed(2)}</span>
                    </div>
                    <button onClick={handleCheckout} className="btn-primary" style={{ width: '100%', display: 'flex', justifyContent: 'center', gap: '8px' }}>
                        <CreditCard size={20} /> Satın Al (Checkout)
                    </button>
                </div>
            </div>
          )}
        </div>
      </main>
    </div>
  );
};
