import React, { useState, useEffect } from 'react';
import { 
  FileText, 
  Briefcase, 
  Cpu, 
  Kanban, 
  Bell, 
  LayoutDashboard, 
  Home, 
  Wifi, 
  WifiOff, 
  User as UserIcon,
  LogOut,
  Sparkles
} from 'lucide-react';
import { checkBackendHealth, getAuthToken, setAuthToken } from '../services/api';

export default function Navbar({ activeTab, setActiveTab, onOpenAuth, currentUser, setCurrentUser }) {
  const [backendOnline, setBackendOnline] = useState(false);

  useEffect(() => {
    let mounted = true;
    const check = async () => {
      const isOnline = await checkBackendHealth();
      if (mounted) setBackendOnline(isOnline);
    };
    check();
    const interval = setInterval(check, 10000);
    return () => {
      mounted = false;
      clearInterval(interval);
    };
  }, []);

  const navItems = [
    { id: 'landing', label: 'Overview', icon: Home },
    { id: 'dashboard', label: 'Dashboard', icon: LayoutDashboard },
    { id: 'resumes', label: 'Resumes', icon: FileText },
    { id: 'jobs', label: 'Job Parser', icon: Briefcase },
    { id: 'matcher', label: 'ATS Matcher', icon: Cpu },
    { id: 'applications', label: 'Tracker', icon: Kanban },
    { id: 'reminders', label: 'Reminders', icon: Bell },
  ];

  const handleLogout = () => {
    setAuthToken(null);
    setCurrentUser(null);
  };

  return (
    <header style={{
      position: 'sticky',
      top: 0,
      zIndex: 100,
      backgroundColor: 'rgba(255, 255, 255, 0.92)',
      backdropFilter: 'blur(10px)',
      borderBottom: '1px solid var(--border-color)',
      padding: '12px 0'
    }}>
      <div className="container" style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
        
        {/* Brand Logo */}
        <div 
          onClick={() => setActiveTab('landing')}
          style={{ display: 'flex', alignItems: 'center', gap: '10px', cursor: 'pointer' }}
        >
          <div style={{
            width: '38px',
            height: '38px',
            backgroundColor: 'var(--bg-dark)',
            borderRadius: '10px',
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'center',
            color: '#fff',
            boxShadow: 'var(--shadow-sm)'
          }}>
            <Sparkles size={20} color="#34d399" />
          </div>
          <div>
            <span className="font-serif" style={{ fontSize: '1.45rem', fontWeight: 600, letterSpacing: '-0.02em', color: 'var(--text-primary)' }}>
              ApplySmart
            </span>
            <span style={{ 
              display: 'block', 
              fontSize: '0.65rem', 
              textTransform: 'uppercase', 
              letterSpacing: '0.08em', 
              color: 'var(--text-muted)',
              marginTop: '-4px',
              fontWeight: 600
            }}>
              Algorithmic ATS Platform
            </span>
          </div>
        </div>

        {/* Center Navigation Links */}
        <nav style={{ display: 'flex', alignItems: 'center', gap: '6px' }}>
          {navItems.map((item) => {
            const Icon = item.icon;
            const isActive = activeTab === item.id;
            return (
              <button
                key={item.id}
                onClick={() => setActiveTab(item.id)}
                style={{
                  display: 'flex',
                  alignItems: 'center',
                  gap: '7px',
                  padding: '8px 16px',
                  borderRadius: 'var(--radius-pill)',
                  fontSize: '0.875rem',
                  fontWeight: isActive ? 600 : 500,
                  color: isActive ? 'var(--text-primary)' : 'var(--text-secondary)',
                  backgroundColor: isActive ? 'var(--bg-sage)' : 'transparent',
                  border: isActive ? '1px solid var(--border-sage)' : '1px solid transparent',
                  transition: 'all 0.18s ease'
                }}
              >
                <Icon size={16} color={isActive ? 'var(--text-sage)' : 'currentColor'} />
                <span>{item.label}</span>
              </button>
            );
          })}
        </nav>

        {/* Right Actions & Auth */}
        <div style={{ display: 'flex', alignItems: 'center', gap: '12px' }}>
          
          {/* Backend Connectivity Badge */}
          <div 
            title={backendOnline ? "Spring Boot backend live on :8080" : "Offline Demo Mode: LocalStorage simulation active"}
            style={{
              display: 'flex',
              alignItems: 'center',
              gap: '6px',
              padding: '6px 12px',
              borderRadius: 'var(--radius-pill)',
              fontSize: '0.75rem',
              fontWeight: 600,
              backgroundColor: backendOnline ? 'var(--bg-sage-subtle)' : '#f8fafc',
              border: backendOnline ? '1px solid var(--border-sage)' : '1px solid var(--border-color)',
              color: backendOnline ? 'var(--text-sage)' : 'var(--text-muted)',
            }}
          >
            {backendOnline ? (
              <>
                <span style={{ width: '8px', height: '8px', borderRadius: '50%', backgroundColor: '#10b981', display: 'inline-block' }} />
                <span>API Online</span>
              </>
            ) : (
              <>
                <span style={{ width: '8px', height: '8px', borderRadius: '50%', backgroundColor: '#f59e0b', display: 'inline-block' }} />
                <span>Local Mode</span>
              </>
            )}
          </div>

          {/* User Auth Info */}
          {currentUser ? (
            <div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
              <div 
                onClick={() => setActiveTab('dashboard')}
                style={{
                  display: 'flex',
                  alignItems: 'center',
                  gap: '8px',
                  padding: '6px 14px',
                  backgroundColor: '#f1f5f9',
                  borderRadius: 'var(--radius-pill)',
                  fontSize: '0.85rem',
                  fontWeight: 600,
                  cursor: 'pointer'
                }}
              >
                <div style={{
                  width: '24px',
                  height: '24px',
                  borderRadius: '50%',
                  backgroundColor: 'var(--bg-dark)',
                  color: '#fff',
                  display: 'flex',
                  alignItems: 'center',
                  justifyContent: 'center',
                  fontSize: '0.75rem'
                }}>
                  {currentUser.fullName ? currentUser.fullName[0].toUpperCase() : 'U'}
                </div>
                <span>{currentUser.fullName || 'User'}</span>
              </div>
              <button
                onClick={handleLogout}
                title="Log Out"
                style={{
                  padding: '8px',
                  borderRadius: '50%',
                  color: 'var(--text-muted)'
                }}
              >
                <LogOut size={16} />
              </button>
            </div>
          ) : (
            <div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
              <button 
                onClick={() => onOpenAuth('login')}
                className="btn btn-outline btn-sm"
              >
                Sign In
              </button>
              <button 
                onClick={() => onOpenAuth('register')}
                className="btn btn-primary btn-sm"
              >
                Get Started
              </button>
            </div>
          )}

        </div>

      </div>
    </header>
  );
}
