import React, { useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import axios from 'axios';
import { useAuth } from '../context/AuthContext';
import { TriangleAlert } from 'lucide-react';
import toast from 'react-hot-toast';

export const Login = () => {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [loading, setLoading] = useState(false);
  const navigate = useNavigate();
  const { login } = useAuth();

  const handleLogin = async (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);
    try {
      // Calling our Spring Boot API
      const response = await axios.post('http://localhost:8080/api/auth/login', {
        email,
        password
      });
      // response.data should contain the token (from AuthResponse in Sprint 1)
      login(response.data.token, email);
      toast.success('Başarıyla giriş yapıldı!');
      navigate('/');
    } catch (error: any) {
      toast.error(error.response?.data?.message || 'Giriş başarısız. Lütfen bilgilerinizi kontrol edin.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div style={{ display: 'flex', justifyContent: 'center', alignItems: 'center', minHeight: '100vh', width: '100%' }}>
      <div className="glass-panel" style={{ padding: '40px', width: '100%', maxWidth: '400px', display: 'flex', flexDirection: 'column', gap: '20px' }}>
        <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', gap: '10px', marginBottom: '10px' }}>
          <div className="logo-icon" style={{ width: '48px', height: '48px' }}>
             <TriangleAlert size={28} color="white" />
          </div>
          <h2 style={{ letterSpacing: '1px' }}>AURA<span style={{ fontWeight: 300 }}>MARKET</span></h2>
          <p style={{ color: 'var(--text-secondary)', fontSize: '14px' }}>Lütfen hesabınıza giriş yapın</p>
        </div>

        <form onSubmit={handleLogin} style={{ display: 'flex', flexDirection: 'column', gap: '15px' }}>
          <input 
            type="email" 
            className="input-glass" 
            placeholder="E-posta adresiniz" 
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            required
            autoComplete="email"
          />
          <input 
            type="password" 
            className="input-glass" 
            placeholder="Şifreniz" 
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            required
          />
          <button type="submit" className="btn-primary" style={{ marginTop: '10px', padding: '12px' }} disabled={loading}>
            {loading ? 'Giriş yapılıyor...' : 'Giriş Yap'}
          </button>
        </form>
        
        <div style={{ textAlign: 'center', fontSize: '13px', color: 'var(--text-secondary)', marginTop: '10px' }}>
          Hesabınız yok mu? <Link to="/register" style={{ color: 'var(--accent-teal)', textDecoration: 'none' }}>Kayıt Ol</Link>
        </div>
      </div>
    </div>
  );
};
