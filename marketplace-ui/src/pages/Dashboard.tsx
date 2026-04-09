import React, { useState, useEffect } from 'react';
import axios from 'axios';
import { Link, useNavigate } from 'react-router-dom';
import { Search, Truck, Package, CheckCircle, TriangleAlert, LayoutDashboard, ShoppingBag, Heart, Settings, LogIn, LogOut, UserPlus } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import toast from 'react-hot-toast';
import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client/dist/sockjs';

interface Product {
  id: number;
  name: string;
  price: number;
  category: string;
  description: string;
  stock: number;
  imageUrl?: string;
}

export const Dashboard = () => {
  const [searchTerm, setSearchTerm] = useState('');
  const [products, setProducts] = useState<Product[]>([]);
  const [loading, setLoading] = useState(true);
  const [recentOrders, setRecentOrders] = useState<any[]>([]);
  
  const { user, logout } = useAuth(); // Context for token checks when adding to cart
  const navigate = useNavigate();

  const loadProducts = async (query = '') => {
    try {
      setLoading(true);
      let url = 'http://localhost:8080/api/products';
      if (query.trim() !== '') {
        url = `http://localhost:8080/api/products/search?keyword=${encodeURIComponent(query)}`;
      }
      const response = await axios.get(url);
      setProducts(response.data);
    } catch (error) {
      console.error("Ürünler yüklenirken hata oluştu:", error);
    } finally {
      setLoading(false);
    }
  };

  const loadRecentOrdersAndConnectWS = async () => {
    if (!user) return;
    try {
      const res = await axios.get('http://localhost:8080/api/orders');
      const latestOrders = res.data.slice(0, 3); // Son 3 siparişi göster
      setRecentOrders(latestOrders);
      
      if (latestOrders.length > 0) {
        const socket = new SockJS('http://localhost:8080/ws');
        const client = new Client({
          webSocketFactory: () => socket,
          reconnectDelay: 5000,
        });

        client.onConnect = () => {
          latestOrders.forEach((o: any) => {
            client.subscribe(`/topic/orders/${o.id}`, (message) => {
               const updated = JSON.parse(message.body);
               setRecentOrders(prev => prev.map(old => old.id === updated.id ? updated : old));
               toast.success(`Sipariş #${updated.id} Durumu: ${updated.status}`, { icon: '📦' });
            });
          });
        };
        client.activate();
      }
    } catch (err) {
      console.log('Siparişler yüklenirken hata:', err);
    }
  };

  useEffect(() => {
    loadProducts();
    loadRecentOrdersAndConnectWS();
  }, [user]);

  const handleSearch = () => {
    loadProducts(searchTerm);
  };

  const handleKeyDown = (e: React.KeyboardEvent) => {
    if (e.key === 'Enter') {
      handleSearch();
    }
  };

  const handleAddToCart = async (productId: number) => {
    if (!user) {
      toast.error('Sepete ürün eklemek için lütfen giriş yapın!');
      return;
    }
    try {
      // POST /api/cart/add?productId=X&quantity=1
      await axios.post(`http://localhost:8080/api/cart/add?productId=${productId}&quantity=1`);
      toast.success('Ürün sepete başarıyla eklendi!');
    } catch (error: any) {
      toast.error('Ürün sepete eklenemedi.');
    }
  };

  const renderStars = (rating: number) => {
    return Array(5).fill(0).map((_, i) => (
      <span key={i} style={{ color: i < rating ? '#F5A623' : '#333', fontSize: '14px' }}>★</span>
    ));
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
          <Link to="/" className="nav-item active"><LayoutDashboard size={20} /> Dashboard</Link>
          <Link to="/cart" className="nav-item"><ShoppingBag size={20} /> Sepetim</Link>
          <Link to="/orders" className="nav-item"><Truck size={20} /> Siparişlerim</Link>

          {/* Dinamik Kullanıcı Menüsü */}
          <div style={{ marginTop: 'auto', borderTop: '1px solid rgba(255,255,255,0.1)', paddingTop: '15px' }}></div>
          
          {user ? (
            <>
              <div className="nav-item" style={{ color: 'var(--accent-teal)' }}><Settings size={20} /> Profilim</div>
              <div className="nav-item" onClick={() => { logout(); toast.success('Çıkış yapıldı'); }}><LogOut size={20} /> Çıkış Yap</div>
            </>
          ) : (
             <>
              <Link to="/login" className="nav-item"><LogIn size={20} /> Giriş Yap</Link>
              <Link to="/register" className="nav-item"><UserPlus size={20} /> Kayıt Ol</Link>
             </>
          )}
        </nav>
      </aside>

      {/* MAIN CENTER CONTENT */}
      <main className="main-content">
        <header className="glass-panel glass-header">
           <div className="top-nav">
             <span className="active">En Yeniler</span>
             <span onClick={() => loadProducts('Laptop')} style={{cursor:'pointer'}}>Laptop</span>
             <span onClick={() => loadProducts('Aksesuar')} style={{cursor:'pointer'}}>Aksesuarlar</span>
             <span onClick={() => loadProducts('')} style={{cursor:'pointer'}}>Tümü</span>
           </div>

           <div className="search-container">
             <Search className="search-icon" size={20} />
             <input 
               type="text" 
               className="input-glass search-input" 
               placeholder="Arama yapın..." 
               value={searchTerm}
               onChange={(e) => setSearchTerm(e.target.value)}
               onKeyDown={handleKeyDown}
             />
             <button onClick={handleSearch} className="btn-primary search-btn">Arama</button>
           </div>
        </header>

        <div>
          <h2 className="section-title">Dashboard</h2>
          {loading ? (
             <div style={{ textAlign: 'center', marginTop: '50px', color: 'var(--accent-teal)' }}>
                Yükleniyor...
             </div>
          ) : (
            <div className="product-grid">
              {products.length === 0 && <p>Henüz ürün eklenmemiş.</p>}
              {products.map((p) => {
                const defaultImage = 'https://images.unsplash.com/photo-1550520286-630cd712c9cb?auto=format&fit=crop&q=80&w=400';
                const imgSrc = p.imageUrl || defaultImage;

                return (
                  <div key={p.id} className="glass-panel product-card">
                    <img src={imgSrc} alt={p.name} className="product-img" style={{ height: '200px', objectFit: 'cover' }} />
                    <div className="product-info">
                      <span style={{fontSize: '14px', fontWeight: 600}}>{p.name}</span>
                      <span style={{fontSize: '12px', color: 'var(--text-secondary)'}}>{p.category || 'Kategori Yok'}</span>
                      <div className="product-price">${Number(p.price).toFixed(2)}</div>
                      <div>{renderStars(4)}</div>
                    </div>
                    <button onClick={() => handleAddToCart(p.id)} className="btn-primary" style={{marginTop: 'auto'}}>Add to Cart</button>
                  </div>
                );
              })}
            </div>
          )}
        </div>
      </main>

      {/* RIGHT STATUS WIDGET */}
      <aside>
        <div className="glass-panel status-widget">
          <h3 style={{fontSize: '16px', fontWeight: 600}}>Canlı Sipariş Takibi</h3>
          
          {!user ? (
             <div style={{ color: 'var(--text-secondary)', fontSize: '12px', marginTop: '10px' }}>
                Canlı siparişlerinizi görmek için giriş yapın.
             </div>
          ) : recentOrders.length === 0 ? (
             <div style={{ color: 'var(--text-secondary)', fontSize: '12px', marginTop: '10px' }}>
                Son siparişiniz bulunmamaktadır.
             </div>
          ) : (
             recentOrders.map(order => (
                <div key={order.id} className="status-item">
                  <div className={`status-dot ${order.status === 'HAZIRLANIYOR' || order.status === 'ODEME_BEKLIYOR' ? 'processing' : order.status === 'KARGODA' ? 'shipped' : 'delivered'}`}></div>
                  <div className="status-details">
                    <span className="status-id">Sipariş #{order.id}</span>
                    <span className="status-state" style={{color: order.status === 'TESLIM_EDILDI' ? '#7ED321' : order.status === 'KARGODA' ? 'var(--accent-teal)' : '#F5A623'}}>
                       {order.status === 'ODEME_BEKLIYOR' ? 'Ödeme Onaylandı' : order.status}
                    </span>
                  </div>
                  {order.status === 'TESLIM_EDILDI' ? <CheckCircle size={20} color="var(--text-secondary)" /> : order.status === 'KARGODA' ? <Truck size={20} color="var(--text-secondary)" /> : <Package size={20} color="var(--text-secondary)" />}
                </div>
             ))
          )}
        </div>
      </aside>

    </div>
  );
};
