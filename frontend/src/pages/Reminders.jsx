import React, { useState, useEffect } from 'react';
import { 
  Bell, 
  CheckCircle2, 
  Clock, 
  Calendar, 
  Plus, 
  Send, 
  Building2, 
  Check, 
  X,
  AlertCircle
} from 'lucide-react';
import { api } from '../services/api';

export default function Reminders() {
  const [reminders, setReminders] = useState([]);
  const [filter, setFilter] = useState('ALL'); // 'ALL' | 'PENDING' | 'COMPLETED'
  const [loading, setLoading] = useState(true);
  const [showAddModal, setShowAddModal] = useState(false);

  // Form
  const [title, setTitle] = useState('');
  const [description, setDescription] = useState('');
  const [daysFromNow, setDaysFromNow] = useState(7);
  const [reminderType, setReminderType] = useState('FOLLOW_UP');

  useEffect(() => {
    loadReminders();
  }, []);

  const loadReminders = async () => {
    setLoading(true);
    try {
      const data = await api.getReminders();
      setReminders(data);
    } catch (err) {
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  const handleComplete = async (id) => {
    await api.completeReminder(id);
    setReminders(reminders.map(r => r.id === id ? { ...r, status: 'COMPLETED' } : r));
  };

  const handleCreateReminder = async (e) => {
    e.preventDefault();
    const targetDate = new Date(Date.now() + daysFromNow * 86400000).toISOString();
    try {
      const created = await api.createReminder({
        title,
        description,
        reminderTime: targetDate,
        reminderType
      });
      setReminders([created, ...reminders]);
      setShowAddModal(false);
      setTitle('');
      setDescription('');
    } catch (err) {
      alert('Error scheduling reminder: ' + err.message);
    }
  };

  const filtered = reminders.filter(r => {
    if (filter === 'PENDING') return r.status === 'PENDING';
    if (filter === 'COMPLETED') return r.status === 'COMPLETED';
    return true;
  });

  return (
    <div className="animate-fade-in" style={{ padding: '36px 0 80px 0' }}>
      <div className="container">
        
        {/* Header */}
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-end', marginBottom: '32px' }}>
          <div>
            <span className="badge badge-amber" style={{ marginBottom: '8px' }}>
              ✦ AUTOMATED QUARTZ SCHEDULER
            </span>
            <h1 className="font-serif" style={{ fontSize: '2.4rem', fontWeight: 600 }}>
              Interview & Follow-up Reminders
            </h1>
            <p style={{ color: 'var(--text-secondary)', fontSize: '0.95rem', marginTop: '4px' }}>
              Automated reminders triggered by the Quartz background engine to ensure you never miss an interview follow-up or prep milestone.
            </p>
          </div>

          <div style={{ display: 'flex', gap: '12px' }}>
            <div style={{ display: 'flex', backgroundColor: '#f1f5f9', borderRadius: 'var(--radius-pill)', padding: '3px' }}>
              {['ALL', 'PENDING', 'COMPLETED'].map((f) => (
                <button
                  key={f}
                  onClick={() => setFilter(f)}
                  style={{
                    padding: '6px 14px',
                    borderRadius: 'var(--radius-pill)',
                    fontSize: '0.8rem',
                    fontWeight: 600,
                    backgroundColor: filter === f ? '#ffffff' : 'transparent',
                    boxShadow: filter === f ? 'var(--shadow-sm)' : 'none'
                  }}
                >
                  {f}
                </button>
              ))}
            </div>

            <button 
              onClick={() => setShowAddModal(true)} 
              className="btn btn-primary btn-sm"
            >
              <Plus size={16} />
              <span>Schedule Reminder</span>
            </button>
          </div>
        </div>

        {/* Reminders List */}
        <div style={{ display: 'flex', flexDirection: 'column', gap: '14px' }}>
          {filtered.map((reminder) => {
            const isCompleted = reminder.status === 'COMPLETED';
            return (
              <div
                key={reminder.id}
                className="card card-hover"
                style={{
                  padding: '22px 28px',
                  borderRadius: 'var(--radius-lg)',
                  display: 'flex',
                  alignItems: 'center',
                  justifyContent: 'space-between',
                  opacity: isCompleted ? 0.65 : 1,
                  backgroundColor: isCompleted ? '#f8fafc' : '#ffffff'
                }}
              >
                <div style={{ display: 'flex', alignItems: 'flex-start', gap: '18px' }}>
                  <div style={{
                    width: '42px',
                    height: '42px',
                    borderRadius: '50%',
                    backgroundColor: isCompleted ? '#e2e8f0' : 'var(--bg-amber)',
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'center',
                    flexShrink: 0
                  }}>
                    <Bell size={20} color={isCompleted ? '#64748b' : 'var(--text-amber)'} />
                  </div>

                  <div>
                    <div style={{ display: 'flex', alignItems: 'center', gap: '10px' }}>
                      <span style={{
                        fontSize: '1.05rem',
                        fontWeight: 700,
                        textDecoration: isCompleted ? 'line-through' : 'none',
                        color: 'var(--text-primary)'
                      }}>
                        {reminder.title}
                      </span>
                      <span className={`badge ${isCompleted ? 'badge-neutral' : 'badge-amber'}`} style={{ fontSize: '0.7rem' }}>
                        {reminder.reminderType || 'FOLLOW_UP'}
                      </span>
                    </div>

                    <p style={{ fontSize: '0.875rem', color: 'var(--text-secondary)', marginTop: '4px', lineHeight: 1.5 }}>
                      {reminder.description}
                    </p>

                    <div style={{ display: 'flex', alignItems: 'center', gap: '16px', marginTop: '8px', fontSize: '0.775rem', color: 'var(--text-muted)' }}>
                      <span style={{ display: 'flex', alignItems: 'center', gap: '4px' }}>
                        <Clock size={13} /> Scheduled: {reminder.reminderTime ? new Date(reminder.reminderTime).toLocaleDateString() : 'In 2 days'}
                      </span>
                      {reminder.companyName && (
                        <span>🏢 {reminder.companyName}</span>
                      )}
                    </div>
                  </div>
                </div>

                <div>
                  {!isCompleted ? (
                    <button
                      onClick={() => handleComplete(reminder.id)}
                      className="btn btn-emerald btn-sm"
                    >
                      <Check size={16} />
                      <span>Mark Complete</span>
                    </button>
                  ) : (
                    <span className="badge badge-sage" style={{ fontSize: '0.75rem' }}>
                      ✓ COMPLETED
                    </span>
                  )}
                </div>

              </div>
            );
          })}

          {filtered.length === 0 && (
            <div className="card" style={{ padding: '60px', textAlign: 'center', color: 'var(--text-muted)' }}>
              <Bell size={40} style={{ margin: '0 auto 16px auto', opacity: 0.4 }} />
              <h4 style={{ fontSize: '1.1rem', fontWeight: 600 }}>No Reminders Found</h4>
              <p style={{ fontSize: '0.9rem', marginTop: '4px' }}>
                {filter === 'COMPLETED' ? 'No completed reminders yet.' : 'All pending tasks are up to date!'}
              </p>
            </div>
          )}
        </div>

        {/* Add Reminder Modal */}
        {showAddModal && (
          <div className="modal-overlay" onClick={() => setShowAddModal(false)}>
            <div className="modal-content" onClick={(e) => e.stopPropagation()} style={{ maxWidth: '480px', padding: '32px' }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '20px' }}>
                <h3 className="font-serif" style={{ fontSize: '1.5rem', fontWeight: 600 }}>
                  Schedule Follow-Up Reminder
                </h3>
                <button onClick={() => setShowAddModal(false)}>
                  <X size={20} />
                </button>
              </div>

              <form onSubmit={handleCreateReminder} style={{ display: 'flex', flexDirection: 'column', gap: '16px' }}>
                <div>
                  <label style={{ display: 'block', fontSize: '0.825rem', fontWeight: 600, marginBottom: '6px' }}>
                    Title
                  </label>
                  <input
                    type="text"
                    required
                    value={title}
                    onChange={(e) => setTitle(e.target.value)}
                    placeholder="e.g. Follow up on Stripe system design round"
                    style={{ width: '100%', padding: '10px 12px', borderRadius: 'var(--radius-sm)', border: '1px solid var(--border-color)' }}
                  />
                </div>

                <div>
                  <label style={{ display: 'block', fontSize: '0.825rem', fontWeight: 600, marginBottom: '6px' }}>
                    Action Items / Description
                  </label>
                  <textarea
                    rows={3}
                    value={description}
                    onChange={(e) => setDescription(e.target.value)}
                    placeholder="Email recruiter asking for update on interview results..."
                    style={{ width: '100%', padding: '10px 12px', borderRadius: 'var(--radius-sm)', border: '1px solid var(--border-color)' }}
                  />
                </div>

                <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '12px' }}>
                  <div>
                    <label style={{ display: 'block', fontSize: '0.825rem', fontWeight: 600, marginBottom: '6px' }}>
                      Remind After (Days)
                    </label>
                    <input
                      type="number"
                      min="1"
                      max="30"
                      value={daysFromNow}
                      onChange={(e) => setDaysFromNow(Number(e.target.value))}
                      style={{ width: '100%', padding: '10px 12px', borderRadius: 'var(--radius-sm)', border: '1px solid var(--border-color)' }}
                    />
                  </div>

                  <div>
                    <label style={{ display: 'block', fontSize: '0.825rem', fontWeight: 600, marginBottom: '6px' }}>
                      Type
                    </label>
                    <select
                      value={reminderType}
                      onChange={(e) => setReminderType(e.target.value)}
                      style={{ width: '100%', padding: '10px 12px', borderRadius: 'var(--radius-sm)', border: '1px solid var(--border-color)' }}
                    >
                      <option value="FOLLOW_UP">Follow Up</option>
                      <option value="PREPARATION">Interview Prep</option>
                      <option value="THANK_YOU">Thank You Note</option>
                    </select>
                  </div>
                </div>

                <button type="submit" className="btn btn-primary btn-lg" style={{ width: '100%', marginTop: '8px' }}>
                  Schedule with Quartz
                </button>
              </form>
            </div>
          </div>
        )}

      </div>
    </div>
  );
}
