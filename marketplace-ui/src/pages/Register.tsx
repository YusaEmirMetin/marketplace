import React, { useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import axios from 'axios';
import { TriangleAlert } from 'lucide-react';
import toast from 'react-hot-toast';

export const Register = () => {
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [loading, setLoading] = useState(false);
  const navigate = useNavigate();

  const handleRegister = async (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);
    try {
      // Calling our Spring Boot API for Register
      await axios.post('http://localhost:8080/api/auth/register', {
        name,
        email,
        password,
        role: "ROLE_USER" // default role
      });
      toast.success('Başarıyla kayıt olundu! Giriş Yapabilirsiniz.');
      navigate('/login');
    } catch (error: any) {
      toast.error(error.response?.data?.message || 'Kayıt işlemi başarısız oldu.');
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
          <p style={{ color: 'var(--text-secondary)', fontSize: '14px' }}>Yeni bir hesap oluşturun</p>
        </div>

        <form onSubmit={handleRegister} style={{ display: 'flex', flexDirection: 'column', gap: '15px' }}>
          <input 
            type="text" 
            className="input-glass" 
            placeholder="Adınız Soyadınız" 
            value={name}
            onChange={(e) => setName(e.target.value)}
            required
            autoComplete="name"
          />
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
            {loading ? 'Kayıt olunuyor...' : 'Kayıt Ol'}
          </button>
        </form>
        
        <div style={{ textAlign: 'center', fontSize: '13px', color: 'var(--text-secondary)', marginTop: '10px' }}>
          Zaten hesabınız var mı? <Link to="/login" style={{ color: 'var(--accent-teal)', textDecoration: 'none' }}>Giriş Yap</Link>
        </div>
      </div>
    </div>
  );
};
