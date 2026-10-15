import React, { useState, useEffect } from 'react';
import { 
  UploadCloud, 
  FileText, 
  CheckCircle2, 
  Trash2, 
  Star, 
  Cpu, 
  Mail, 
  Phone, 
  Linkedin, 
  Github, 
  Briefcase,
  AlertCircle
} from 'lucide-react';
import { api } from '../services/api';

export default function ResumeUpload({ onNavigate }) {
  const [resumes, setResumes] = useState([]);
  const [selectedResume, setSelectedResume] = useState(null);
  const [loading, setLoading] = useState(false);
  const [uploading, setUploading] = useState(false);
  const [dragActive, setDragActive] = useState(false);

  useEffect(() => {
    loadResumes();
  }, []);

  const loadResumes = async () => {
    setLoading(true);
    try {
      const data = await api.getResumes();
      setResumes(data);
      if (data.length > 0 && !selectedResume) {
        setSelectedResume(data[0]);
      }
    } catch (err) {
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  const handleFileUpload = async (file) => {
    if (!file) return;
    setUploading(true);
    try {
      const newResume = await api.uploadResume(file, file.name, resumes.length === 0);
      setResumes([newResume, ...resumes]);
      setSelectedResume(newResume);
    } catch (err) {
      alert('Upload failed: ' + err.message);
    } finally {
      setUploading(false);
    }
  };

  const handleDelete = async (id, e) => {
    e.stopPropagation();
    if (!window.confirm('Delete this resume from local storage?')) return;
    await api.deleteResume(id);
    const updated = resumes.filter(r => r.id !== id);
    setResumes(updated);
    if (selectedResume?.id === id) {
      setSelectedResume(updated[0] || null);
    }
  };

  return (
    <div className="animate-fade-in" style={{ padding: '36px 0 80px 0' }}>
      <div className="container">
        
        {/* Header */}
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-end', marginBottom: '32px' }}>
          <div>
            <span className="badge badge-sage" style={{ marginBottom: '8px' }}>
              ✦ LOCAL OCR & METADATA EXTRACTION
            </span>
            <h1 className="font-serif" style={{ fontSize: '2.4rem', fontWeight: 600 }}>
              Resume Intelligence & OCR Center
            </h1>
            <p style={{ color: 'var(--text-secondary)', fontSize: '0.95rem', marginTop: '4px' }}>
              Upload your resume files (PDF, DOCX, TXT) for instant, local text extraction with zero cloud leakage.
            </p>
          </div>

          {selectedResume && (
            <button 
              onClick={() => onNavigate('matcher')} 
              className="btn btn-primary"
            >
              <Cpu size={16} color="#34d399" />
              <span>Evaluate ATS Match</span>
            </button>
          )}
        </div>

        {/* 2-Column Split: Upload & List (Left) | Deep Extracted Details (Right) */}
        <div style={{ display: 'grid', gridTemplateColumns: '1fr 1.35fr', gap: '28px' }}>
          
          {/* Left Column: Drag & Drop + List */}
          <div>
            
            {/* Upload Box */}
            <div
              onDragOver={(e) => { e.preventDefault(); setDragActive(true); }}
              onDragLeave={() => setDragActive(false)}
              onDrop={(e) => {
                e.preventDefault();
                setDragActive(false);
                if (e.dataTransfer.files?.[0]) handleFileUpload(e.dataTransfer.files[0]);
              }}
              style={{
                backgroundColor: dragActive ? 'var(--bg-sage)' : '#ffffff',
                border: `2px dashed ${dragActive ? 'var(--accent-sage)' : 'var(--border-color)'}`,
                borderRadius: 'var(--radius-lg)',
                padding: '36px 24px',
                textAlign: 'center',
                cursor: 'pointer',
                transition: 'all 0.2s ease',
                marginBottom: '24px'
              }}
              onClick={() => document.getElementById('resume-file-input').click()}
            >
              <input
                id="resume-file-input"
                type="file"
                accept=".pdf,.docx,.txt"
                style={{ display: 'none' }}
                onChange={(e) => {
                  if (e.target.files?.[0]) handleFileUpload(e.target.files[0]);
                }}
              />
              <div style={{
                width: '54px',
                height: '54px',
                borderRadius: '50%',
                backgroundColor: 'var(--bg-sage)',
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'center',
                margin: '0 auto 16px auto'
              }}>
                <UploadCloud size={26} color="var(--text-sage)" />
              </div>
              <h4 style={{ fontSize: '1.05rem', fontWeight: 700, marginBottom: '6px' }}>
                {uploading ? 'Extracting via Apache Tika OCR...' : 'Drop Resume Here or Browse'}
              </h4>
              <p style={{ fontSize: '0.825rem', color: 'var(--text-muted)' }}>
                Supports PDF, DOCX, TXT. Local offline parser with Tess4J fallback.
              </p>
            </div>

            {/* List of Ingested Resumes */}
            <div>
              <span style={{ fontSize: '0.8rem', fontWeight: 700, textTransform: 'uppercase', color: 'var(--text-muted)', display: 'block', marginBottom: '12px' }}>
                INGESTED RESUMES ({resumes.length})
              </span>

              <div style={{ display: 'flex', flexDirection: 'column', gap: '10px' }}>
                {resumes.map((resume) => {
                  const isSelected = selectedResume?.id === resume.id;
                  return (
                    <div
                      key={resume.id}
                      onClick={() => setSelectedResume(resume)}
                      style={{
                        padding: '16px 18px',
                        borderRadius: 'var(--radius-md)',
                        backgroundColor: isSelected ? 'var(--bg-sage-subtle)' : '#ffffff',
                        border: `1px solid ${isSelected ? 'var(--border-sage)' : 'var(--border-color)'}`,
                        cursor: 'pointer',
                        display: 'flex',
                        alignItems: 'center',
                        justifyContent: 'space-between',
                        transition: 'all 0.18s ease'
                      }}
                    >
                      <div style={{ display: 'flex', alignItems: 'center', gap: '12px' }}>
                        <FileText size={20} color={isSelected ? 'var(--text-sage)' : 'var(--text-secondary)'} />
                        <div>
                          <span style={{ fontWeight: 600, fontSize: '0.9rem', color: 'var(--text-primary)', display: 'block' }}>
                            {resume.fileName}
                          </span>
                          <span style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>
                            {resume.skills?.length || 0} skills detected • {resume.fullName || 'Candidate'}
                          </span>
                        </div>
                      </div>

                      <div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
                        {resume.isPrimary && (
                          <span className="badge badge-sage" style={{ fontSize: '0.7rem' }}>
                            PRIMARY
                          </span>
                        )}
                        <button
                          onClick={(e) => handleDelete(resume.id, e)}
                          title="Delete Resume"
                          style={{ padding: '6px', color: 'var(--text-muted)' }}
                        >
                          <Trash2 size={16} />
                        </button>
                      </div>
                    </div>
                  );
                })}
              </div>
            </div>

          </div>

          {/* Right Column: Deep Extracted Details View */}
          <div>
            {selectedResume ? (
              <div className="card" style={{ padding: '32px', borderRadius: 'var(--radius-lg)' }}>
                
                {/* Header */}
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', borderBottom: '1px solid var(--border-subtle)', paddingBottom: '20px', marginBottom: '24px' }}>
                  <div>
                    <span className="badge badge-sage" style={{ marginBottom: '8px' }}>
                      PARSED PROFILE
                    </span>
                    <h3 className="font-serif" style={{ fontSize: '1.75rem', fontWeight: 600 }}>
                      {selectedResume.fullName || 'Candidate Profile'}
                    </h3>
                    <div style={{ display: 'flex', alignItems: 'center', gap: '16px', marginTop: '8px', fontSize: '0.85rem', color: 'var(--text-secondary)', flexWrap: 'wrap' }}>
                      {selectedResume.email && (
                        <span style={{ display: 'flex', alignItems: 'center', gap: '5px' }}>
                          <Mail size={14} /> {selectedResume.email}
                        </span>
                      )}
                      {selectedResume.phoneNumber && (
                        <span style={{ display: 'flex', alignItems: 'center', gap: '5px' }}>
                          <Phone size={14} /> {selectedResume.phoneNumber}
                        </span>
                      )}
                      {selectedResume.linkedinUrl && (
                        <span style={{ display: 'flex', alignItems: 'center', gap: '5px' }}>
                          <Linkedin size={14} /> LinkedIn
                        </span>
                      )}
                    </div>
                  </div>

                  <span className="badge badge-neutral" style={{ fontSize: '0.75rem' }}>
                    {selectedResume.totalExperienceYears || 5}+ YRS EXP
                  </span>
                </div>

                {/* Summary Section */}
                <div style={{ marginBottom: '24px' }}>
                  <span style={{ fontSize: '0.8rem', fontWeight: 700, textTransform: 'uppercase', color: 'var(--text-muted)', display: 'block', marginBottom: '8px' }}>
                    EXECUTIVE SUMMARY
                  </span>
                  <p style={{ fontSize: '0.925rem', color: 'var(--text-secondary)', lineHeight: 1.6, backgroundColor: '#f8fafc', padding: '16px', borderRadius: 'var(--radius-sm)' }}>
                    {selectedResume.summary || 'Senior engineer with proven experience designing resilient distributed applications.'}
                  </p>
                </div>

                {/* Extracted Skills Matrix */}
                <div style={{ marginBottom: '24px' }}>
                  <span style={{ fontSize: '0.8rem', fontWeight: 700, textTransform: 'uppercase', color: 'var(--text-muted)', display: 'block', marginBottom: '10px' }}>
                    EXTRACTED TECHNICAL TAXONOMY ({selectedResume.skills?.length || 0})
                  </span>
                  <div style={{ display: 'flex', flexWrap: 'wrap', gap: '8px' }}>
                    {selectedResume.skills?.map((skill) => (
                      <span key={skill} className="badge badge-sage" style={{ fontSize: '0.8rem', padding: '6px 14px' }}>
                        ✓ {skill}
                      </span>
                    ))}
                  </div>
                </div>

                {/* Raw OCR Text Preview */}
                <div>
                  <span style={{ fontSize: '0.8rem', fontWeight: 700, textTransform: 'uppercase', color: 'var(--text-muted)', display: 'block', marginBottom: '8px' }}>
                    RAW OCR STREAM INSPECTION
                  </span>
                  <pre style={{
                    fontSize: '0.775rem',
                    fontFamily: 'monospace',
                    backgroundColor: 'var(--bg-dark)',
                    color: '#e2e8f0',
                    padding: '16px',
                    borderRadius: 'var(--radius-sm)',
                    maxHeight: '180px',
                    overflowY: 'auto',
                    lineHeight: 1.4
                  }}>
                    {selectedResume.rawExtractedText || 'Raw text stream extracted via Apache Tika & PDFBox...'}
                  </pre>
                </div>

              </div>
            ) : (
              <div className="card" style={{ padding: '60px', textAlign: 'center', color: 'var(--text-muted)' }}>
                <FileText size={40} style={{ margin: '0 auto 16px auto', opacity: 0.4 }} />
                <h4 style={{ fontSize: '1.1rem', fontWeight: 600 }}>No Resume Selected</h4>
                <p style={{ fontSize: '0.9rem', marginTop: '6px' }}>Upload a resume file to inspect structured extraction.</p>
              </div>
            )}
          </div>

        </div>

      </div>
    </div>
  );
}
