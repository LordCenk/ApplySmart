import React, { useState, useEffect } from 'react';
import Navbar from './components/Navbar';
import AuthModal from './components/AuthModal';
import Landing from './pages/Landing';
import Dashboard from './pages/Dashboard';
import ResumeUpload from './pages/ResumeUpload';
import JobUpload from './pages/JobUpload';
import AtsMatcher from './pages/AtsMatcher';
import Applications from './pages/Applications';
import Reminders from './pages/Reminders';
import { getAuthToken } from './services/api';

export default function App() {
  const [activeTab, setActiveTab] = useState('landing');
  const [authModalOpen, setAuthModalOpen] = useState(false);
  const [authMode, setAuthMode] = useState('login');
  const [currentUser, setCurrentUser] = useState(null);

  useEffect(() => {
    // Check initial user session
    const token = getAuthToken();
    if (token) {
      setCurrentUser({
        fullName: 'Jane Doe',
        email: 'jane.doe@example.com',
        role: 'USER'
      });
    }
  }, []);

  const handleOpenAuth = (mode = 'login') => {
    setAuthMode(mode);
    setAuthModalOpen(true);
  };

  const handleAuthSuccess = (user) => {
    setCurrentUser(user);
    setActiveTab('dashboard');
  };

  return (
    <div style={{ minHeight: '100vh', display: 'flex', flexDirection: 'column' }}>
      
      {/* Sticky Embark Style Top Navigation */}
      <Navbar
        activeTab={activeTab}
        setActiveTab={setActiveTab}
        onOpenAuth={handleOpenAuth}
        currentUser={currentUser}
        setCurrentUser={setCurrentUser}
      />

      {/* Main Content Area */}
      <main style={{ flex: 1 }}>
        {activeTab === 'landing' && (
          <Landing
            onNavigate={setActiveTab}
            onOpenAuth={handleOpenAuth}
          />
        )}

        {activeTab === 'dashboard' && (
          <Dashboard onNavigate={setActiveTab} />
        )}

        {activeTab === 'resumes' && (
          <ResumeUpload onNavigate={setActiveTab} />
        )}

        {activeTab === 'jobs' && (
          <JobUpload onNavigate={setActiveTab} />
        )}

        {activeTab === 'matcher' && (
          <AtsMatcher onNavigate={setActiveTab} />
        )}

        {activeTab === 'applications' && (
          <Applications onNavigate={setActiveTab} />
        )}

        {activeTab === 'reminders' && (
          <Reminders onNavigate={setActiveTab} />
        )}
      </main>

      {/* Authentication Modal */}
      <AuthModal
        isOpen={authModalOpen}
        onClose={() => setAuthModalOpen(false)}
        initialMode={authMode}
        onAuthSuccess={handleAuthSuccess}
      />

    </div>
  );
}
