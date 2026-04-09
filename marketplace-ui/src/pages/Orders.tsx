import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import axios from 'axios';
import { TriangleAlert, LayoutDashboard, ShoppingBag, Heart, Settings, Package, Truck, CheckCircle } from 'lucide-react';
import toast from 'react-hot-toast';
import { useAuth } from '../context/AuthContext';
import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client/dist/sockjs';

interface OrderItem {
  id: number;
  productId: number;
  productName: string;
  quantity: number;
  price: number;
}

interface Order {
  id: number;
  orderDate: string;
  status: string;
  totalPrice: number;
  items: OrderItem[];
}

export const Orders = () => {
  const [orders, setOrders] = useState<Order[]>([]);
  const [loading, setLoading] = useState(true);
  const { user } = useAuth();

  useEffect(() => {
    fetchOrders();
  }, [user]);

  const fetchOrders = async () => {
    try {
      setLoading(true);
      const res = await axios.get('http://localhost:8080/api/orders');
      setOrders(res.data);
      setupWebSockets(res.data);
    } catch (err) {
      toast.error('Siparişleriniz alınamadı.');
    } finally {
      setLoading(false);
    }
  };

  const setupWebSockets = (userOrders: Order[]) => {
    if (userOrders.length === 0) return;

    const socket = new SockJS('http://localhost:8080/ws');
    const client = new Client({
      webSocketFactory: () => socket,
      debug: (str) => { console.log(str); },
      reconnectDelay: 5000,
    });

    client.onConnect = () => {
      userOrders.forEach(order => {
        client.subscribe(`/topic/orders/${order.id}`, (message) => {
          const updatedOrder = JSON.parse(message.body);
          setOrders(prev => prev.map(o => o.id === updatedOrder.id ? updatedOrder : o));
          toast.success(`Sipariş #${updatedOrder.id} durumu güncellendi: ${updatedOrder.status}`);
        });
      });
    };

    client.activate();

    return () => {
      client.deactivate();
    };
  };

  const renderStatusIcon = (status: string) => {
    switch(status) {
      case 'ODEME_BEKLIYOR': return <Package color="#F5A623" />;
      case 'HAZIRLANIYOR': return <Package color="#F5A623" />;
      case 'KARGODA': return <Truck color="var(--accent-teal)" />;
      case 'TESLIM_EDILDI': return <CheckCircle color="#7ED321" />;
      default: return <Package color="var(--text-secondary)" />;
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
          <Link to="/cart" className="nav-item"><ShoppingBag size={20} /> Sepetim</Link>
          <Link to="/orders" className="nav-item active"><Heart size={20} /> Siparişlerim</Link>
          
          <div style={{ marginTop: 'auto', borderTop: '1px solid rgba(255,255,255,0.1)', paddingTop: '15px' }}></div>
          <div className="nav-item" style={{ color: 'var(--accent-teal)' }}><Settings size={20} /> Profilim</div>
        </nav>
      </aside>

      <main className="main-content">
        <header className="glass-panel glass-header" style={{ padding: '20px' }}>
            <h2 className="section-title" style={{ margin: 0 }}>Siparişlerim (Canlı Takip)</h2>
        </header>

        <div style={{ marginTop: '20px', display: 'flex', flexDirection: 'column', gap: '20px' }}>
          {loading ? (
             <div style={{ textAlign: 'center', color: 'var(--accent-teal)' }}>Yükleniyor...</div>
          ) : orders.length === 0 ? (
            <div className="glass-panel" style={{ padding: '40px', textAlign: 'center' }}>
                <Package size={48} color="var(--text-secondary)" style={{ marginBottom: '20px' }} />
                <h3>Henüz siparişiniz bulunmuyor.</h3>
                <Link to="/" className="btn-primary" style={{ display: 'inline-block', textDecoration: 'none', marginTop: '20px' }}>Alışverişe Başla</Link>
            </div>
          ) : (
            orders.map(order => (
                <div key={order.id} className="glass-panel" style={{ padding: '30px' }}>
                    <div style={{ display: 'flex', justifyContent: 'space-between', borderBottom: '1px solid var(--glass-border)', paddingBottom: '20px', marginBottom: '20px' }}>
                        <div>
                            <h3 style={{ margin: '0 0 5px 0' }}>Sipariş #{order.id}</h3>
                            <span style={{ color: 'var(--text-secondary)', fontSize: '14px' }}>Tarih: {new Date(order.orderDate).toLocaleString('tr-TR')}</span>
                        </div>
                        <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'flex-end', gap: '5px' }}>
                            <div style={{ display: 'flex', alignItems: 'center', gap: '10px' }}>
                                <span>{order.status}</span>
                                {renderStatusIcon(order.status)}
                            </div>
                            <span style={{ fontSize: '18px', fontWeight: 'bold', color: 'var(--accent-teal)' }}>Top: ${order.totalPrice.toFixed(2)}</span>
                        </div>
                    </div>

                    <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(250px, 1fr))', gap: '20px' }}>
                        {order.items.map(item => (
                            <div key={item.id} style={{ padding: '15px', background: 'rgba(255,255,255,0.03)', borderRadius: '12px' }}>
                                <div style={{ fontWeight: 'bold', marginBottom: '5px' }}>{item.productName}</div>
                                <div style={{ color: 'var(--text-secondary)', fontSize: '13px' }}>x{item.quantity} adet</div>
                            </div>
                        ))}
                    </div>
                </div>
            ))
          )}
        </div>
      </main>
    </div>
  );
};
