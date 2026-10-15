import React, { useState, useEffect } from 'react';
import { 
  TrendingUp, 
  FileText, 
  Briefcase, 
  Cpu, 
  Bell, 
  Plus, 
  ArrowUpRight, 
  CheckCircle2, 
  Clock, 
  ExternalLink,
  ChevronRight,
  Filter
} from 'lucide-react';
import { api } from '../services/api';

export default function Dashboard({ onNavigate }) {
  const [summary, setSummary] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadData();
  }, []);

  const loadData = async () => {
    setLoading(true);
    try {
      const data = await api.getDashboardSummary();
      setSummary(data);
    } catch (err) {
      console.error('Failed to load dashboard summary', err);
    } finally {
      setLoading(false);
    }
  };

  const handleCompleteReminder = async (id) => {
    await api.completeReminder(id);
    loadData();
  };

  if (loading) {
    return (
      <div className="container" style={{ padding: '60px 0', textAlign: 'center' }}>
        <div style={{ display: 'inline-block', width: '32px', height: '32px', border: '3px solid var(--border-color)', borderTopColor: 'var(--bg-dark)', borderRadius: '50%', animation: 'spin 0.8s linear infinite' }} />
        <p style={{ marginTop: '16px', color: 'var(--text-muted)' }}>Loading live analytics...</p>
      </div>
    );
  }

  return (
    <div className="animate-fade-in" style={{ padding: '36px 0 80px 0' }}>
      <div className="container">
        
        {/* Top Header / Greeting */}
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-end', marginBottom: '32px' }}>
          <div>
            <span className="badge badge-sage" style={{ marginBottom: '8px' }}>
              ✦ ACTIVE JOB CAMPAIGN
            </span>
            <h1 className="font-serif" style={{ fontSize: '2.4rem', fontWeight: 600 }}>
              Executive Career Dashboard
            </h1>
            <p style={{ color: 'var(--text-secondary)', fontSize: '0.95rem', marginTop: '4px' }}>
              Real-time pipeline metrics, ATS match scores, and automated interview follow-ups.
            </p>
          </div>

          <div style={{ display: 'flex', gap: '10px' }}>
            <button onClick={() => onNavigate('resumes')} className="btn btn-secondary btn-sm">
              <FileText size={16} />
              <span>Upload Resume</span>
            </button>
            <button onClick={() => onNavigate('matcher')} className="btn btn-primary btn-sm">
              <Cpu size={16} color="#34d399" />
              <span>Evaluate Match</span>
            </button>
          </div>
        </div>

        {/* 1. Metrics Grid (5 Stat Cards) */}
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(5, 1fr)', gap: '16px', marginBottom: '36px' }}>
          
          {/* Card 1: Total Apps */}
          <div className="card" style={{ padding: '20px', borderRadius: 'var(--radius-md)' }}>
            <span style={{ fontSize: '0.75rem', fontWeight: 700, textTransform: 'uppercase', color: 'var(--text-muted)' }}>
              Total Applications
            </span>
            <div style={{ display: 'flex', alignItems: 'baseline', justifyContent: 'space-between', marginTop: '8px' }}>
              <span className="font-serif" style={{ fontSize: '2.2rem', fontWeight: 700 }}>
                {summary?.totalApplications || 0}
              </span>
              <span className="badge badge-neutral" style={{ fontSize: '0.7rem' }}>TRACKED</span>
            </div>
          </div>

          {/* Card 2: Interviewing */}
          <div className="card" style={{ padding: '20px', borderRadius: 'var(--radius-md)', backgroundColor: 'var(--bg-sage-subtle)', borderColor: 'var(--border-sage)' }}>
            <span style={{ fontSize: '0.75rem', fontWeight: 700, textTransform: 'uppercase', color: 'var(--text-sage)' }}>
              Active Interviews
            </span>
            <div style={{ display: 'flex', alignItems: 'baseline', justifyContent: 'space-between', marginTop: '8px' }}>
              <span className="font-serif" style={{ fontSize: '2.2rem', fontWeight: 700, color: 'var(--text-sage)' }}>
                {summary?.interviewingCount || 0}
              </span>
              <span className="badge badge-sage" style={{ fontSize: '0.7rem' }}>IN PROGRESS</span>
            </div>
          </div>

          {/* Card 3: Conversion Rate */}
          <div className="card" style={{ padding: '20px', borderRadius: 'var(--radius-md)' }}>
            <span style={{ fontSize: '0.75rem', fontWeight: 700, textTransform: 'uppercase', color: 'var(--text-muted)' }}>
              Interview Rate
            </span>
            <div style={{ display: 'flex', alignItems: 'baseline', justifyContent: 'space-between', marginTop: '8px' }}>
              <span className="font-serif" style={{ fontSize: '2.2rem', fontWeight: 700, color: 'var(--accent-sage)' }}>
                {summary?.interviewRate || 0}%
              </span>
              <span className="badge badge-sage" style={{ fontSize: '0.7rem' }}>CONVERSION</span>
            </div>
          </div>

          {/* Card 4: Avg ATS Score */}
          <div className="card" style={{ padding: '20px', borderRadius: 'var(--radius-md)', backgroundColor: 'var(--bg-lavender)', borderColor: 'var(--border-lavender)' }}>
            <span style={{ fontSize: '0.75rem', fontWeight: 700, textTransform: 'uppercase', color: 'var(--text-lavender)' }}>
              Average ATS Score
            </span>
            <div style={{ display: 'flex', alignItems: 'baseline', justifyContent: 'space-between', marginTop: '8px' }}>
              <span className="font-serif" style={{ fontSize: '2.2rem', fontWeight: 700, color: 'var(--text-lavender)' }}>
                {Math.round(summary?.averageAtsScore || 85)}%
              </span>
              <span className="badge badge-lavender" style={{ fontSize: '0.7rem' }}>COMPATIBLE</span>
            </div>
          </div>

          {/* Card 5: Pending Reminders */}
          <div className="card" style={{ padding: '20px', borderRadius: 'var(--radius-md)', backgroundColor: 'var(--bg-amber)', borderColor: 'var(--border-amber)' }}>
            <span style={{ fontSize: '0.75rem', fontWeight: 700, textTransform: 'uppercase', color: 'var(--text-amber)' }}>
              Follow-Up Queue
            </span>
            <div style={{ display: 'flex', alignItems: 'baseline', justifyContent: 'space-between', marginTop: '8px' }}>
              <span className="font-serif" style={{ fontSize: '2.2rem', fontWeight: 700, color: 'var(--text-amber)' }}>
                {summary?.pendingRemindersCount || 0}
              </span>
              <span className="badge badge-amber" style={{ fontSize: '0.7rem' }}>QUARTZ</span>
            </div>
          </div>

        </div>

        {/* 2. Middle Row: Quick Action Launchpads */}
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(4, 1fr)', gap: '16px', marginBottom: '36px' }}>
          
          <div 
            onClick={() => onNavigate('resumes')}
            className="card card-hover" 
            style={{ padding: '20px', cursor: 'pointer', display: 'flex', alignItems: 'center', gap: '14px' }}
          >
            <div style={{ width: '40px', height: '40px', borderRadius: '10px', backgroundColor: 'var(--bg-sage)', display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
              <FileText size={20} color="var(--text-sage)" />
            </div>
            <div>
              <span style={{ fontSize: '0.9rem', fontWeight: 700, display: 'block' }}>Upload Resume</span>
              <span style={{ fontSize: '0.775rem', color: 'var(--text-muted)' }}>Local Tika / Tess4J OCR</span>
            </div>
          </div>

          <div 
            onClick={() => onNavigate('jobs')}
            className="card card-hover" 
            style={{ padding: '20px', cursor: 'pointer', display: 'flex', alignItems: 'center', gap: '14px' }}
          >
            <div style={{ width: '40px', height: '40px', borderRadius: '10px', backgroundColor: 'var(--bg-lavender)', display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
              <Briefcase size={20} color="var(--text-lavender)" />
            </div>
            <div>
              <span style={{ fontSize: '0.9rem', fontWeight: 700, display: 'block' }}>Parse Job Description</span>
              <span style={{ fontSize: '0.775rem', color: 'var(--text-muted)' }}>Extract salary & skills</span>
            </div>
          </div>

          <div 
            onClick={() => onNavigate('matcher')}
            className="card card-hover" 
            style={{ padding: '20px', cursor: 'pointer', display: 'flex', alignItems: 'center', gap: '14px' }}
          >
            <div style={{ width: '40px', height: '40px', borderRadius: '10px', backgroundColor: 'var(--bg-amber)', display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
              <Cpu size={20} color="var(--text-amber)" />
            </div>
            <div>
              <span style={{ fontSize: '0.9rem', fontWeight: 700, display: 'block' }}>Run ATS Match</span>
              <span style={{ fontSize: '0.775rem', color: 'var(--text-muted)' }}>Gap & keyword analysis</span>
            </div>
          </div>

          <div 
            onClick={() => onNavigate('applications')}
            className="card card-hover" 
            style={{ padding: '20px', cursor: 'pointer', display: 'flex', alignItems: 'center', gap: '14px' }}
          >
            <div style={{ width: '40px', height: '40px', borderRadius: '10px', backgroundColor: 'var(--bg-dark)', display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
              <TrendingUp size={20} color="#34d399" />
            </div>
            <div>
              <span style={{ fontSize: '0.9rem', fontWeight: 700, display: 'block' }}>Kanban Tracker</span>
              <span style={{ fontSize: '0.775rem', color: 'var(--text-muted)' }}>Manage pipeline stages</span>
            </div>
          </div>

        </div>

        {/* 3. Bottom Split: Recent Applications & Follow-up Queue */}
        <div style={{ display: 'grid', gridTemplateColumns: '1.4fr 1fr', gap: '24px' }}>
          
          {/* Recent Applications Feed */}
          <div className="card" style={{ padding: '28px', borderRadius: 'var(--radius-lg)' }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '20px' }}>
              <h3 className="font-serif" style={{ fontSize: '1.4rem', fontWeight: 600 }}>
                Recent Application Pipeline
              </h3>
              <button 
                onClick={() => onNavigate('applications')} 
                style={{ fontSize: '0.825rem', fontWeight: 600, color: 'var(--text-sage)', display: 'flex', alignItems: 'center', gap: '4px' }}
              >
                <span>View All</span>
                <ChevronRight size={16} />
              </button>
            </div>

            {summary?.recentApplications && summary.recentApplications.length > 0 ? (
              <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
                {summary.recentApplications.map((app) => (
                  <div 
                    key={app.id} 
                    style={{
                      display: 'flex',
                      alignItems: 'center',
                      justifyContent: 'space-between',
                      padding: '14px 18px',
                      borderRadius: 'var(--radius-md)',
                      border: '1px solid var(--border-color)',
                      backgroundColor: '#ffffff'
                    }}
                  >
                    <div>
                      <div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
                        <span style={{ fontWeight: 700, fontSize: '0.95rem' }}>{app.companyName}</span>
                        <span style={{ color: 'var(--text-muted)', fontSize: '0.85rem' }}>• {app.jobTitle}</span>
                      </div>
                      <span style={{ fontSize: '0.775rem', color: 'var(--text-muted)', display: 'block', marginTop: '2px' }}>
                        {app.location || 'Remote'} • Applied {app.appliedDate || 'Recently'}
                      </span>
                    </div>

                    <div style={{ display: 'flex', alignItems: 'center', gap: '12px' }}>
                      {app.atsScore && (
                        <span className="badge badge-sage" style={{ fontSize: '0.75rem' }}>
                          {Math.round(app.atsScore)}% ATS
                        </span>
                      )}
                      <span className={`badge ${
                        app.status === 'INTERVIEWING' ? 'badge-sage' :
                        app.status === 'OFFERED' ? 'badge-lavender' :
                        app.status === 'APPLIED' ? 'badge-amber' : 'badge-neutral'
                      }`} style={{ fontSize: '0.75rem' }}>
                        {app.status}
                      </span>
                    </div>
                  </div>
                ))}
              </div>
            ) : (
              <div style={{ textAlign: 'center', padding: '40px 0', color: 'var(--text-muted)' }}>
                <p>No active applications logged yet.</p>
                <button onClick={() => onNavigate('applications')} className="btn btn-secondary btn-sm" style={{ marginTop: '12px' }}>
                  Log First Application
                </button>
              </div>
            )}

          </div>

          {/* Follow-up Queue */}
          <div className="card" style={{ padding: '28px', borderRadius: 'var(--radius-lg)' }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '20px' }}>
              <div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
                <Bell size={18} color="var(--accent-amber)" />
                <h3 className="font-serif" style={{ fontSize: '1.4rem', fontWeight: 600 }}>
                  Automated Reminders
                </h3>
              </div>
              <button 
                onClick={() => onNavigate('reminders')} 
                style={{ fontSize: '0.825rem', fontWeight: 600, color: 'var(--text-amber)', display: 'flex', alignItems: 'center', gap: '4px' }}
              >
                <span>Manage</span>
                <ChevronRight size={16} />
              </button>
            </div>

            <p style={{ fontSize: '0.85rem', color: 'var(--text-muted)', marginBottom: '16px' }}>
              Scheduled automatically by Quartz when applications enter the APPLIED or INTERVIEWING stage.
            </p>

            <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
              <div style={{
                padding: '14px',
                borderRadius: 'var(--radius-sm)',
                backgroundColor: 'var(--bg-amber)',
                border: '1px solid var(--border-amber)'
              }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start' }}>
                  <span style={{ fontSize: '0.85rem', fontWeight: 700, color: 'var(--text-amber)' }}>
                    Follow up with Stripe Recruiter
                  </span>
                  <button 
                    onClick={() => handleCompleteReminder(1)}
                    className="btn btn-emerald btn-sm"
                    style={{ fontSize: '0.7rem', padding: '3px 8px' }}
                  >
                    Done
                  </button>
                </div>
                <span style={{ display: 'block', fontSize: '0.775rem', color: 'var(--text-secondary)', marginTop: '4px' }}>
                  Check on interview feedback (Scheduled for +2 days)
                </span>
              </div>

              <div style={{
                padding: '14px',
                borderRadius: 'var(--radius-sm)',
                backgroundColor: 'var(--bg-lavender)',
                border: '1px solid var(--border-lavender)'
              }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start' }}>
                  <span style={{ fontSize: '0.85rem', fontWeight: 700, color: 'var(--text-lavender)' }}>
                    Datadog System Design Prep
                  </span>
                  <button 
                    onClick={() => handleCompleteReminder(2)}
                    className="btn btn-secondary btn-sm"
                    style={{ fontSize: '0.7rem', padding: '3px 8px' }}
                  >
                    Done
                  </button>
                </div>
                <span style={{ display: 'block', fontSize: '0.775rem', color: 'var(--text-secondary)', marginTop: '4px' }}>
                  Review distributed metrics architecture notes
                </span>
              </div>
            </div>

          </div>

        </div>

      </div>
    </div>
  );
}
