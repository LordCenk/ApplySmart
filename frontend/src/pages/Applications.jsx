import React, { useState, useEffect } from 'react';
import { 
  Kanban, 
  List, 
  Plus, 
  Building2, 
  MapPin, 
  DollarSign, 
  Calendar, 
  CheckCircle2, 
  Clock, 
  MoreVertical,
  X,
  FileText,
  AlertCircle
} from 'lucide-react';
import { api } from '../services/api';

const STAGES = [
  { id: 'SAVED', label: 'Saved', color: 'badge-neutral', bg: '#f8fafc' },
  { id: 'APPLIED', label: 'Applied', color: 'badge-amber', bg: 'var(--bg-amber)' },
  { id: 'INTERVIEWING', label: 'Interviewing', color: 'badge-sage', bg: 'var(--bg-sage-subtle)' },
  { id: 'OFFERED', label: 'Offered', color: 'badge-lavender', bg: 'var(--bg-lavender)' },
  { id: 'REJECTED', label: 'Archived', color: 'badge-rose', bg: 'var(--bg-rose)' },
];

export default function Applications({ onNavigate }) {
  const [applications, setApplications] = useState([]);
  const [viewMode, setViewMode] = useState('kanban'); // 'kanban' | 'table'
  const [loading, setLoading] = useState(true);
  const [showAddModal, setShowAddModal] = useState(false);

  // New Application Form State
  const [companyName, setCompanyName] = useState('');
  const [jobTitle, setJobTitle] = useState('');
  const [location, setLocation] = useState('Remote');
  const [salary, setSalary] = useState(160000);
  const [status, setStatus] = useState('APPLIED');
  const [notes, setNotes] = useState('');

  useEffect(() => {
    loadApplications();
  }, []);

  const loadApplications = async () => {
    setLoading(true);
    try {
      const data = await api.getApplications();
      setApplications(data);
    } catch (err) {
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  const handleStatusChange = async (id, newStatus) => {
    try {
      await api.updateApplicationStatus(id, newStatus);
      setApplications(applications.map(a => a.id === id ? { ...a, status: newStatus } : a));
      if (newStatus === 'APPLIED') {
        alert('Status updated to APPLIED: Quartz auto-scheduled a follow-up reminder for 7 days!');
      }
    } catch (err) {
      alert('Failed to update status: ' + err.message);
    }
  };

  const handleCreateApplication = async (e) => {
    e.preventDefault();
    try {
      const created = await api.createApplication({
        companyName,
        jobTitle,
        location,
        salary: Number(salary),
        status,
        notes,
        atsScore: 88.0
      });
      setApplications([created, ...applications]);
      setShowAddModal(false);
      setCompanyName('');
      setJobTitle('');
      setNotes('');
    } catch (err) {
      alert('Error creating application: ' + err.message);
    }
  };

  return (
    <div className="animate-fade-in" style={{ padding: '36px 0 80px 0' }}>
      <div className="container">
        
        {/* Header */}
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-end', marginBottom: '32px' }}>
          <div>
            <span className="badge badge-sage" style={{ marginBottom: '8px' }}>
              ✦ UNIFIED RECRUITMENT PIPELINE
            </span>
            <h1 className="font-serif" style={{ fontSize: '2.4rem', fontWeight: 600 }}>
              Job Application Tracker
            </h1>
            <p style={{ color: 'var(--text-secondary)', fontSize: '0.95rem', marginTop: '4px' }}>
              Track applications across interview rounds. Moving items to APPLIED automatically schedules Quartz follow-ups.
            </p>
          </div>

          <div style={{ display: 'flex', gap: '12px', alignItems: 'center' }}>
            <div style={{ display: 'flex', backgroundColor: '#f1f5f9', borderRadius: 'var(--radius-pill)', padding: '3px' }}>
              <button
                onClick={() => setViewMode('kanban')}
                style={{
                  display: 'flex',
                  alignItems: 'center',
                  gap: '6px',
                  padding: '6px 14px',
                  borderRadius: 'var(--radius-pill)',
                  fontSize: '0.8rem',
                  fontWeight: 600,
                  backgroundColor: viewMode === 'kanban' ? '#ffffff' : 'transparent',
                  boxShadow: viewMode === 'kanban' ? 'var(--shadow-sm)' : 'none'
                }}
              >
                <Kanban size={14} />
                <span>Kanban</span>
              </button>
              <button
                onClick={() => setViewMode('table')}
                style={{
                  display: 'flex',
                  alignItems: 'center',
                  gap: '6px',
                  padding: '6px 14px',
                  borderRadius: 'var(--radius-pill)',
                  fontSize: '0.8rem',
                  fontWeight: 600,
                  backgroundColor: viewMode === 'table' ? '#ffffff' : 'transparent',
                  boxShadow: viewMode === 'table' ? 'var(--shadow-sm)' : 'none'
                }}
              >
                <List size={14} />
                <span>Table</span>
              </button>
            </div>

            <button 
              onClick={() => setShowAddModal(true)} 
              className="btn btn-primary btn-sm"
            >
              <Plus size={16} />
              <span>Log Application</span>
            </button>
          </div>
        </div>

        {/* 1. Kanban Board View */}
        {viewMode === 'kanban' ? (
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(5, 1fr)', gap: '16px', alignItems: 'flex-start' }}>
            {STAGES.map((stage) => {
              const stageApps = applications.filter(a => a.status === stage.id);
              return (
                <div 
                  key={stage.id} 
                  style={{
                    backgroundColor: '#ffffff',
                    border: '1px solid var(--border-color)',
                    borderRadius: 'var(--radius-lg)',
                    padding: '16px',
                    minHeight: '480px'
                  }}
                >
                  {/* Column Header */}
                  <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '16px', paddingBottom: '10px', borderBottom: '1px solid var(--border-subtle)' }}>
                    <div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
                      <span style={{ fontSize: '0.85rem', fontWeight: 700, color: 'var(--text-primary)' }}>
                        {stage.label}
                      </span>
                      <span className={`badge ${stage.color}`} style={{ fontSize: '0.7rem' }}>
                        {stageApps.length}
                      </span>
                    </div>
                  </div>

                  {/* Cards inside column */}
                  <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
                    {stageApps.map((app) => (
                      <div
                        key={app.id}
                        className="card card-hover"
                        style={{ padding: '16px', borderRadius: 'var(--radius-md)', border: '1px solid var(--border-color)' }}
                      >
                        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: '8px' }}>
                          <span style={{ fontWeight: 700, fontSize: '0.95rem' }}>
                            {app.companyName}
                          </span>
                          {app.atsScore && (
                            <span className="badge badge-sage" style={{ fontSize: '0.7rem' }}>
                              {Math.round(app.atsScore)}% ATS
                            </span>
                          )}
                        </div>

                        <span style={{ fontSize: '0.85rem', color: 'var(--text-secondary)', display: 'block', marginBottom: '6px' }}>
                          {app.jobTitle}
                        </span>

                        <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)', display: 'flex', gap: '10px', marginBottom: '12px' }}>
                          <span>📍 {app.location || 'Remote'}</span>
                          {app.salary && <span>💰 ${(app.salary / 1000).toFixed(0)}k</span>}
                        </div>

                        {app.notes && (
                          <p style={{ fontSize: '0.75rem', color: 'var(--text-muted)', backgroundColor: '#f8fafc', padding: '6px 10px', borderRadius: '6px', marginBottom: '10px', fontStyle: 'italic' }}>
                            "{app.notes}"
                          </p>
                        )}

                        {/* Move Stage Selector */}
                        <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', borderTop: '1px solid var(--border-subtle)', paddingTop: '8px' }}>
                          <span style={{ fontSize: '0.7rem', color: 'var(--text-muted)' }}>Move stage:</span>
                          <select
                            value={app.status}
                            onChange={(e) => handleStatusChange(app.id, e.target.value)}
                            style={{
                              fontSize: '0.75rem',
                              padding: '2px 6px',
                              borderRadius: '4px',
                              border: '1px solid var(--border-color)',
                              backgroundColor: '#ffffff'
                            }}
                          >
                            {STAGES.map(s => (
                              <option key={s.id} value={s.id}>{s.label}</option>
                            ))}
                          </select>
                        </div>

                      </div>
                    ))}

                    {stageApps.length === 0 && (
                      <div style={{ padding: '32px 0', textAlign: 'center', color: 'var(--text-light)', fontSize: '0.8rem' }}>
                        No items
                      </div>
                    )}
                  </div>

                </div>
              );
            })}
          </div>
        ) : (
          /* 2. Table View */
          <div className="card" style={{ padding: '0', borderRadius: 'var(--radius-lg)', overflow: 'hidden' }}>
            <table style={{ width: '100%', borderCollapse: 'collapse', textAlign: 'left', fontSize: '0.9rem' }}>
              <thead>
                <tr style={{ backgroundColor: '#f8fafc', borderBottom: '1px solid var(--border-color)', color: 'var(--text-muted)', fontSize: '0.775rem', textTransform: 'uppercase', letterSpacing: '0.04em' }}>
                  <th style={{ padding: '16px 20px' }}>Company & Role</th>
                  <th style={{ padding: '16px 20px' }}>Location</th>
                  <th style={{ padding: '16px 20px' }}>Compensation</th>
                  <th style={{ padding: '16px 20px' }}>ATS Match</th>
                  <th style={{ padding: '16px 20px' }}>Status Stage</th>
                  <th style={{ padding: '16px 20px' }}>Applied Date</th>
                </tr>
              </thead>
              <tbody>
                {applications.map((app) => (
                  <tr key={app.id} style={{ borderBottom: '1px solid var(--border-subtle)' }}>
                    <td style={{ padding: '16px 20px' }}>
                      <span style={{ fontWeight: 700, display: 'block' }}>{app.companyName}</span>
                      <span style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>{app.jobTitle}</span>
                    </td>
                    <td style={{ padding: '16px 20px', color: 'var(--text-secondary)' }}>{app.location || 'Remote'}</td>
                    <td style={{ padding: '16px 20px', fontWeight: 600 }}>
                      {app.salary ? `$${(app.salary / 1000).toFixed(0)}k` : '—'}
                    </td>
                    <td style={{ padding: '16px 20px' }}>
                      {app.atsScore ? (
                        <span className="badge badge-sage">{Math.round(app.atsScore)}% Match</span>
                      ) : '—'}
                    </td>
                    <td style={{ padding: '16px 20px' }}>
                      <select
                        value={app.status}
                        onChange={(e) => handleStatusChange(app.id, e.target.value)}
                        style={{
                          fontSize: '0.8rem',
                          padding: '4px 10px',
                          borderRadius: 'var(--radius-pill)',
                          border: '1px solid var(--border-color)',
                          fontWeight: 600
                        }}
                      >
                        {STAGES.map(s => (
                          <option key={s.id} value={s.id}>{s.label}</option>
                        ))}
                      </select>
                    </td>
                    <td style={{ padding: '16px 20px', color: 'var(--text-muted)', fontSize: '0.825rem' }}>
                      {app.appliedDate || '2026-10-14'}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}

        {/* Add Application Modal */}
        {showAddModal && (
          <div className="modal-overlay" onClick={() => setShowAddModal(false)}>
            <div className="modal-content" onClick={(e) => e.stopPropagation()} style={{ maxWidth: '500px', padding: '32px' }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '20px' }}>
                <h3 className="font-serif" style={{ fontSize: '1.5rem', fontWeight: 600 }}>
                  Log Tracked Job Application
                </h3>
                <button onClick={() => setShowAddModal(false)}>
                  <X size={20} />
                </button>
              </div>

              <form onSubmit={handleCreateApplication} style={{ display: 'flex', flexDirection: 'column', gap: '16px' }}>
                <div>
                  <label style={{ display: 'block', fontSize: '0.825rem', fontWeight: 600, marginBottom: '6px' }}>
                    Company Name
                  </label>
                  <input
                    type="text"
                    required
                    value={companyName}
                    onChange={(e) => setCompanyName(e.target.value)}
                    placeholder="e.g. Stripe, Netflix, Google"
                    style={{ width: '100%', padding: '10px 12px', borderRadius: 'var(--radius-sm)', border: '1px solid var(--border-color)' }}
                  />
                </div>

                <div>
                  <label style={{ display: 'block', fontSize: '0.825rem', fontWeight: 600, marginBottom: '6px' }}>
                    Job Title
                  </label>
                  <input
                    type="text"
                    required
                    value={jobTitle}
                    onChange={(e) => setJobTitle(e.target.value)}
                    placeholder="e.g. Senior Backend Engineer"
                    style={{ width: '100%', padding: '10px 12px', borderRadius: 'var(--radius-sm)', border: '1px solid var(--border-color)' }}
                  />
                </div>

                <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '12px' }}>
                  <div>
                    <label style={{ display: 'block', fontSize: '0.825rem', fontWeight: 600, marginBottom: '6px' }}>
                      Location
                    </label>
                    <input
                      type="text"
                      value={location}
                      onChange={(e) => setLocation(e.target.value)}
                      placeholder="San Francisco / Remote"
                      style={{ width: '100%', padding: '10px 12px', borderRadius: 'var(--radius-sm)', border: '1px solid var(--border-color)' }}
                    />
                  </div>

                  <div>
                    <label style={{ display: 'block', fontSize: '0.825rem', fontWeight: 600, marginBottom: '6px' }}>
                      Salary ($ USD)
                    </label>
                    <input
                      type="number"
                      value={salary}
                      onChange={(e) => setSalary(e.target.value)}
                      placeholder="180000"
                      style={{ width: '100%', padding: '10px 12px', borderRadius: 'var(--radius-sm)', border: '1px solid var(--border-color)' }}
                    />
                  </div>
                </div>

                <div>
                  <label style={{ display: 'block', fontSize: '0.825rem', fontWeight: 600, marginBottom: '6px' }}>
                    Initial Pipeline Status
                  </label>
                  <select
                    value={status}
                    onChange={(e) => setStatus(e.target.value)}
                    style={{ width: '100%', padding: '10px 12px', borderRadius: 'var(--radius-sm)', border: '1px solid var(--border-color)' }}
                  >
                    {STAGES.map(s => (
                      <option key={s.id} value={s.id}>{s.label}</option>
                    ))}
                  </select>
                </div>

                <div>
                  <label style={{ display: 'block', fontSize: '0.825rem', fontWeight: 600, marginBottom: '6px' }}>
                    Notes / Next Steps
                  </label>
                  <textarea
                    rows={3}
                    value={notes}
                    onChange={(e) => setNotes(e.target.value)}
                    placeholder="Applied via company portal with tailored resume..."
                    style={{ width: '100%', padding: '10px 12px', borderRadius: 'var(--radius-sm)', border: '1px solid var(--border-color)' }}
                  />
                </div>

                <button type="submit" className="btn btn-primary btn-lg" style={{ width: '100%', marginTop: '8px' }}>
                  Save Application
                </button>
              </form>
            </div>
          </div>
        )}

      </div>
    </div>
  );
}
