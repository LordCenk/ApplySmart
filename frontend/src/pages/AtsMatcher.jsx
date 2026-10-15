import React, { useState, useEffect } from 'react';
import { 
  Cpu, 
  CheckCircle2, 
  AlertTriangle, 
  ArrowRight, 
  FileText, 
  Briefcase, 
  Sparkles, 
  HelpCircle,
  TrendingUp,
  PlusCircle
} from 'lucide-react';
import { api } from '../services/api';

export default function AtsMatcher({ onNavigate }) {
  const [resumes, setResumes] = useState([]);
  const [jobs, setJobs] = useState([]);
  const [selectedResumeId, setSelectedResumeId] = useState('');
  const [selectedJobId, setSelectedJobId] = useState('');
  const [matchResult, setMatchResult] = useState(null);
  const [evaluating, setEvaluating] = useState(false);

  useEffect(() => {
    loadData();
  }, []);

  const loadData = async () => {
    try {
      const [resumesData, jobsData] = await Promise.all([
        api.getResumes(),
        api.getJobs()
      ]);
      setResumes(resumesData);
      setJobs(jobsData);
      if (resumesData.length > 0) setSelectedResumeId(resumesData[0].id);
      if (jobsData.length > 0) setSelectedJobId(jobsData[0].id);
    } catch (err) {
      console.error(err);
    }
  };

  const handleEvaluate = async () => {
    if (!selectedResumeId || !selectedJobId) return;
    setEvaluating(true);
    try {
      const result = await api.evaluateMatch(selectedResumeId, selectedJobId);
      setMatchResult(result);
    } catch (err) {
      alert('ATS Evaluation failed: ' + err.message);
    } finally {
      setEvaluating(false);
    }
  };

  const handleApplyWithScore = async () => {
    if (!matchResult) return;
    const targetJob = jobs.find(j => j.id === Number(selectedJobId));
    try {
      await api.createApplication({
        companyName: targetJob?.companyName || matchResult.companyName,
        jobTitle: targetJob?.jobTitle || matchResult.jobTitle,
        jobDescriptionId: selectedJobId,
        resumeId: selectedResumeId,
        location: targetJob?.location || 'Remote',
        salary: targetJob?.minSalary || 160000,
        status: 'APPLIED',
        atsScore: matchResult.overallScore,
        notes: `Applied with ATS Match score of ${matchResult.overallScore}%. Missing keyword targets: ${matchResult.missingSkills?.join(', ')}`
      });
      alert('Application logged! Automatic 7-day follow-up reminder scheduled in Quartz.');
      onNavigate('applications');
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
            <span className="badge badge-amber" style={{ marginBottom: '8px' }}>
              ✦ DETERMINISTIC ATS AUDIT ENGINE
            </span>
            <h1 className="font-serif" style={{ fontSize: '2.4rem', fontWeight: 600 }}>
              ATS Compatibility & Gap Analysis
            </h1>
            <p style={{ color: 'var(--text-secondary)', fontSize: '0.95rem', marginTop: '4px' }}>
              Compare your extracted resume against target job postings to identify keyword gaps and boost interview screening rates.
            </p>
          </div>

          {matchResult && (
            <button 
              onClick={handleApplyWithScore}
              className="btn btn-primary"
            >
              <PlusCircle size={16} color="#34d399" />
              <span>Track Application with this Score</span>
            </button>
          )}
        </div>

        {/* 1. Selector Bar */}
        <div className="card" style={{ padding: '24px', borderRadius: 'var(--radius-lg)', marginBottom: '32px' }}>
          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr auto', gap: '20px', alignItems: 'flex-end' }}>
            
            {/* Select Resume */}
            <div>
              <label style={{ display: 'block', fontSize: '0.85rem', fontWeight: 600, marginBottom: '8px' }}>
                1. Select Candidate Resume
              </label>
              <select
                value={selectedResumeId}
                onChange={(e) => setSelectedResumeId(e.target.value)}
                style={{
                  width: '100%',
                  padding: '12px 14px',
                  borderRadius: 'var(--radius-sm)',
                  border: '1px solid var(--border-color)',
                  fontSize: '0.9rem',
                  backgroundColor: '#ffffff'
                }}
              >
                {resumes.map((r) => (
                  <option key={r.id} value={r.id}>
                    {r.fileName} ({r.skills?.length || 0} skills) {r.isPrimary ? '★ Primary' : ''}
                  </option>
                ))}
              </select>
            </div>

            {/* Select Job */}
            <div>
              <label style={{ display: 'block', fontSize: '0.85rem', fontWeight: 600, marginBottom: '8px' }}>
                2. Select Target Job Description
              </label>
              <select
                value={selectedJobId}
                onChange={(e) => setSelectedJobId(e.target.value)}
                style={{
                  width: '100%',
                  padding: '12px 14px',
                  borderRadius: 'var(--radius-sm)',
                  border: '1px solid var(--border-color)',
                  fontSize: '0.9rem',
                  backgroundColor: '#ffffff'
                }}
              >
                {jobs.map((j) => (
                  <option key={j.id} value={j.id}>
                    {j.companyName} — {j.jobTitle}
                  </option>
                ))}
              </select>
            </div>

            {/* Run Button */}
            <button
              onClick={handleEvaluate}
              disabled={evaluating || !selectedResumeId || !selectedJobId}
              className="btn btn-primary btn-lg"
              style={{ height: '48px' }}
            >
              <Cpu size={18} color="#34d399" />
              <span>{evaluating ? 'Computing Overlap...' : 'Run ATS Evaluation'}</span>
            </button>

          </div>
        </div>

        {/* 2. Match Results Display */}
        {matchResult ? (
          <div style={{ display: 'grid', gridTemplateColumns: '0.85fr 1.15fr', gap: '28px' }}>
            
            {/* Left Card: Score Meter & Level */}
            <div className="card" style={{ padding: '36px', borderRadius: 'var(--radius-lg)', textAlign: 'center' }}>
              <span className="badge badge-sage" style={{ marginBottom: '16px' }}>
                AUDIT VERDICT: {matchResult.matchLevel}
              </span>

              {/* Large Circular Gauge Simulation */}
              <div style={{
                width: '180px',
                height: '180px',
                borderRadius: '50%',
                border: `8px solid ${matchResult.overallScore >= 80 ? 'var(--accent-sage)' : matchResult.overallScore >= 65 ? 'var(--accent-amber)' : 'var(--accent-rose)'}`,
                margin: '20px auto',
                display: 'flex',
                flexDirection: 'column',
                alignItems: 'center',
                justifyContent: 'center',
                backgroundColor: 'var(--bg-sage-subtle)'
              }}>
                <span className="font-serif" style={{ fontSize: '3.4rem', fontWeight: 700, color: 'var(--text-primary)', lineHeight: 1 }}>
                  {Math.round(matchResult.overallScore)}%
                </span>
                <span style={{ fontSize: '0.75rem', fontWeight: 700, textTransform: 'uppercase', color: 'var(--text-muted)', marginTop: '4px' }}>
                  ATS Score
                </span>
              </div>

              <h3 className="font-serif" style={{ fontSize: '1.4rem', fontWeight: 600, marginTop: '8px' }}>
                {matchResult.companyName}
              </h3>
              <p style={{ color: 'var(--text-secondary)', fontSize: '0.9rem', marginTop: '2px' }}>
                {matchResult.jobTitle}
              </p>

              <div style={{
                marginTop: '24px',
                padding: '14px',
                borderRadius: 'var(--radius-sm)',
                backgroundColor: '#f8fafc',
                border: '1px solid var(--border-color)',
                fontSize: '0.85rem',
                color: 'var(--text-secondary)'
              }}>
                <strong>Score Breakdown:</strong> Based on 70% technical keyword overlap, 20% experience length, and 10% educational requirements.
              </div>
            </div>

            {/* Right Card: Skills Matrix & Missing Keyword Gaps */}
            <div className="card" style={{ padding: '36px', borderRadius: 'var(--radius-lg)' }}>
              
              {/* Matched Skills */}
              <div style={{ marginBottom: '28px' }}>
                <div style={{ display: 'flex', alignItems: 'center', gap: '8px', marginBottom: '12px' }}>
                  <CheckCircle2 size={18} color="#059669" />
                  <span style={{ fontSize: '0.9rem', fontWeight: 700, textTransform: 'uppercase', color: 'var(--text-sage)' }}>
                    MATCHED TECHNICAL COMPETENCIES ({matchResult.matchedSkills?.length || 0})
                  </span>
                </div>
                <div style={{ display: 'flex', flexWrap: 'wrap', gap: '8px' }}>
                  {matchResult.matchedSkills?.map((skill) => (
                    <span key={skill} className="badge badge-sage" style={{ fontSize: '0.825rem', padding: '6px 14px' }}>
                      ✓ {skill}
                    </span>
                  ))}
                </div>
              </div>

              {/* Missing Skills / Keywords Gap */}
              <div style={{ marginBottom: '28px' }}>
                <div style={{ display: 'flex', alignItems: 'center', gap: '8px', marginBottom: '12px' }}>
                  <AlertTriangle size={18} color="#d97706" />
                  <span style={{ fontSize: '0.9rem', fontWeight: 700, textTransform: 'uppercase', color: 'var(--text-amber)' }}>
                    CRITICAL KEYWORD GAPS ({matchResult.missingSkills?.length || 0})
                  </span>
                </div>
                {matchResult.missingSkills && matchResult.missingSkills.length > 0 ? (
                  <div style={{ display: 'flex', flexWrap: 'wrap', gap: '8px' }}>
                    {matchResult.missingSkills.map((skill) => (
                      <span key={skill} className="badge badge-amber" style={{ fontSize: '0.825rem', padding: '6px 14px' }}>
                        ⚠ Missing: {skill}
                      </span>
                    ))}
                  </div>
                ) : (
                  <p style={{ fontSize: '0.875rem', color: 'var(--text-sage)' }}>
                    🎉 Zero keyword gaps! All mandatory job posting competencies are present in your resume.
                  </p>
                )}
              </div>

              {/* Tailored ATS Optimization Advice */}
              <div>
                <span style={{ fontSize: '0.8rem', fontWeight: 700, textTransform: 'uppercase', color: 'var(--text-muted)', display: 'block', marginBottom: '8px' }}>
                  ACTIONABLE OPTIMIZATION RECOMMENDATION
                </span>
                <p style={{
                  fontSize: '0.925rem',
                  color: 'var(--text-secondary)',
                  lineHeight: 1.6,
                  backgroundColor: 'var(--bg-lavender)',
                  padding: '18px',
                  borderRadius: 'var(--radius-sm)',
                  border: '1px solid var(--border-lavender)'
                }}>
                  {matchResult.atsFeedback}
                </p>
              </div>

            </div>

          </div>
        ) : (
          <div className="card" style={{ padding: '64px', textAlign: 'center', color: 'var(--text-muted)' }}>
            <Cpu size={48} style={{ margin: '0 auto 16px auto', opacity: 0.4 }} />
            <h4 style={{ fontSize: '1.2rem', fontWeight: 600 }}>Ready to Run Local ATS Audit</h4>
            <p style={{ fontSize: '0.925rem', marginTop: '6px' }}>Select an ingested resume and target job above, then click <strong>"Run ATS Evaluation"</strong>.</p>
          </div>
        )}

      </div>
    </div>
  );
}
