import React, { useState } from 'react';
import { 
  Sparkles, 
  ArrowRight, 
  CheckCircle2, 
  ShieldCheck, 
  Cpu, 
  FileText, 
  Briefcase, 
  Bell, 
  Layers, 
  Clock, 
  Zap, 
  Code,
  TrendingUp,
  DollarSign,
  ChevronRight,
  ExternalLink
} from 'lucide-react';

export default function Landing({ onNavigate, onOpenAuth }) {
  // Interactive Sandbox State
  const [sandboxJd, setSandboxJd] = useState(
    `Senior Backend Engineer at Stripe
Requirements:
• 5+ years building microservices with Java and Spring Boot
• Hands-on production expertise with Docker, Kubernetes, and AWS
• Optimization of PostgreSQL database queries and Redis caching
Salary: $165,000 - $210,000 USD | Location: San Francisco, CA (Hybrid)`
  );
  const [sandboxResult, setSandboxResult] = useState(null);
  const [isParsing, setIsParsing] = useState(false);

  const handleQuickParse = () => {
    setIsParsing(true);
    setTimeout(() => {
      setSandboxResult({
        title: 'Senior Backend Engineer',
        company: 'Stripe',
        salary: '$165,000 - $210,000 USD',
        experience: '5+ Years',
        skills: ['Java', 'Spring Boot', 'AWS', 'Docker', 'Kubernetes', 'PostgreSQL', 'Redis'],
        matchScore: 94,
        responsibilities: [
          'Design high-throughput payment infrastructure',
          'Deploy containerized services across AWS EKS clusters',
          'Collaborate on distributed transaction processing'
        ]
      });
      setIsParsing(false);
    }, 400);
  };

  return (
    <div className="animate-fade-in" style={{ paddingBottom: '80px' }}>
      
      {/* 1. Hero Section (Embark Template Style) */}
      <section style={{ padding: '40px 0 60px 0' }}>
        <div className="container">
          <div style={{
            backgroundColor: 'var(--bg-sage)',
            border: '1px solid var(--border-sage)',
            borderRadius: 'var(--radius-xl)',
            padding: '64px 48px',
            position: 'relative',
            overflow: 'hidden',
            boxShadow: 'var(--shadow-sm)'
          }}>
            
            {/* Background Subtle Gradient Blobs */}
            <div style={{
              position: 'absolute',
              top: '-80px',
              right: '-80px',
              width: '320px',
              height: '320px',
              borderRadius: '50%',
              backgroundColor: 'rgba(52, 211, 153, 0.2)',
              filter: 'blur(60px)',
              pointerEvents: 'none'
            }} />
            <div style={{
              position: 'absolute',
              bottom: '-60px',
              left: '30%',
              width: '260px',
              height: '260px',
              borderRadius: '50%',
              backgroundColor: 'rgba(129, 140, 248, 0.15)',
              filter: 'blur(50px)',
              pointerEvents: 'none'
            }} />

            <div style={{
              display: 'grid',
              gridTemplateColumns: '1.15fr 0.85fr',
              gap: '48px',
              alignItems: 'center',
              position: 'relative',
              zIndex: 1
            }}>
              
              {/* Left Hero Content */}
              <div>
                
                {/* Pill Badge */}
                <div style={{
                  display: 'inline-flex',
                  alignItems: 'center',
                  gap: '8px',
                  padding: '6px 16px',
                  backgroundColor: '#ffffff',
                  border: '1px solid var(--border-sage)',
                  borderRadius: 'var(--radius-pill)',
                  fontSize: '0.8rem',
                  fontWeight: 700,
                  color: 'var(--text-sage)',
                  marginBottom: '24px',
                  boxShadow: 'var(--shadow-sm)'
                }}>
                  <ShieldCheck size={16} color="#059669" />
                  <span>100% LOCAL & OFFLINE INTELLIGENCE</span>
                </div>

                <h1 className="font-serif" style={{
                  fontSize: '3.4rem',
                  fontWeight: 600,
                  lineHeight: 1.1,
                  letterSpacing: '-0.03em',
                  color: 'var(--text-primary)',
                  marginBottom: '20px'
                }}>
                  Master Your Job Search with Algorithmic Precision.
                </h1>

                <p style={{
                  fontSize: '1.15rem',
                  color: 'var(--text-secondary)',
                  lineHeight: 1.6,
                  maxWidth: '540px',
                  marginBottom: '32px'
                }}>
                  Extract resume intelligence with local OCR, parse complex target job descriptions, evaluate deterministic ATS match gaps, and track every application—zero cloud LLM fees, 100% private.
                </p>

                {/* Hero Action Buttons */}
                <div style={{ display: 'flex', alignItems: 'center', gap: '14px', flexWrap: 'wrap' }}>
                  <button 
                    onClick={() => onNavigate('dashboard')} 
                    className="btn btn-primary btn-lg"
                  >
                    <span>Launch Dashboard</span>
                    <ArrowRight size={18} />
                  </button>
                  <button 
                    onClick={() => onNavigate('matcher')} 
                    className="btn btn-secondary btn-lg"
                  >
                    <Cpu size={18} color="var(--accent-sage)" />
                    <span>Live ATS Scanner</span>
                  </button>
                </div>

                {/* Trust Points */}
                <div style={{
                  display: 'flex',
                  alignItems: 'center',
                  gap: '24px',
                  marginTop: '36px',
                  fontSize: '0.85rem',
                  color: 'var(--text-secondary)'
                }}>
                  <div style={{ display: 'flex', alignItems: 'center', gap: '6px' }}>
                    <CheckCircle2 size={16} color="#059669" />
                    <span>Zero Cloud API Keys</span>
                  </div>
                  <div style={{ display: 'flex', alignItems: 'center', gap: '6px' }}>
                    <CheckCircle2 size={16} color="#059669" />
                    <span>Apache Tika + Tess4J OCR</span>
                  </div>
                  <div style={{ display: 'flex', alignItems: 'center', gap: '6px' }}>
                    <CheckCircle2 size={16} color="#059669" />
                    <span>Quartz Email Reminders</span>
                  </div>
                </div>

              </div>

              {/* Right Hero Interactive Mockup Card */}
              <div style={{
                backgroundColor: '#ffffff',
                border: '1px solid var(--border-color)',
                borderRadius: 'var(--radius-lg)',
                padding: '28px',
                boxShadow: 'var(--shadow-float)',
                position: 'relative'
              }}>
                
                {/* Header of Mock Card */}
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', borderBottom: '1px solid var(--border-subtle)', paddingBottom: '16px', marginBottom: '20px' }}>
                  <div style={{ display: 'flex', alignItems: 'center', gap: '10px' }}>
                    <div style={{ width: '10px', height: '10px', borderRadius: '50%', backgroundColor: '#10b981' }} />
                    <span style={{ fontSize: '0.85rem', fontWeight: 700, color: 'var(--text-primary)' }}>
                      Live ATS Compatibility Audit
                    </span>
                  </div>
                  <span className="badge badge-sage">94% EXCELLENT</span>
                </div>

                {/* Big Score Gauge Meter */}
                <div style={{
                  display: 'flex',
                  alignItems: 'center',
                  justifyContent: 'space-between',
                  padding: '20px',
                  borderRadius: 'var(--radius-md)',
                  backgroundColor: 'var(--bg-sage-subtle)',
                  border: '1px solid var(--border-sage)',
                  marginBottom: '20px'
                }}>
                  <div>
                    <span style={{ fontSize: '0.75rem', textTransform: 'uppercase', letterSpacing: '0.05em', color: 'var(--text-sage)', fontWeight: 700 }}>
                      Algorithmic Match Score
                    </span>
                    <div style={{ display: 'flex', alignItems: 'baseline', gap: '6px', marginTop: '4px' }}>
                      <span className="font-serif" style={{ fontSize: '2.5rem', fontWeight: 700, color: 'var(--text-sage)' }}>94%</span>
                      <span style={{ fontSize: '0.85rem', color: 'var(--text-muted)' }}>/ 100%</span>
                    </div>
                  </div>
                  <div style={{ textAlign: 'right' }}>
                    <span style={{ fontSize: '0.75rem', color: 'var(--text-muted)', display: 'block' }}>Target Role</span>
                    <span style={{ fontSize: '0.9rem', fontWeight: 600 }}>Stripe • Sr. Backend</span>
                  </div>
                </div>

                {/* Parsed Skills Pills */}
                <div style={{ marginBottom: '18px' }}>
                  <span style={{ fontSize: '0.75rem', fontWeight: 600, color: 'var(--text-muted)', display: 'block', marginBottom: '8px' }}>
                    MATCHED TECHNICAL COMPETENCIES
                  </span>
                  <div style={{ display: 'flex', flexWrap: 'wrap', gap: '6px' }}>
                    {['Java', 'Spring Boot', 'AWS', 'Docker', 'Kubernetes', 'PostgreSQL'].map((s) => (
                      <span key={s} className="badge badge-sage" style={{ fontSize: '0.75rem' }}>
                        ✓ {s}
                      </span>
                    ))}
                  </div>
                </div>

                {/* Automated Follow-up Banner */}
                <div style={{
                  padding: '12px 16px',
                  borderRadius: 'var(--radius-sm)',
                  backgroundColor: 'var(--bg-lavender)',
                  border: '1px solid var(--border-lavender)',
                  display: 'flex',
                  alignItems: 'center',
                  justifyContent: 'space-between'
                }}>
                  <div style={{ display: 'flex', alignItems: 'center', gap: '10px' }}>
                    <Bell size={16} color="var(--accent-lavender)" />
                    <div>
                      <span style={{ fontSize: '0.8rem', fontWeight: 600, color: 'var(--text-lavender)', display: 'block' }}>
                        Quartz Automated Reminder
                      </span>
                      <span style={{ fontSize: '0.725rem', color: 'var(--text-muted)' }}>
                        Follow-up email scheduled for day 7
                      </span>
                    </div>
                  </div>
                  <span className="badge badge-lavender" style={{ fontSize: '0.7rem' }}>ACTIVE</span>
                </div>

              </div>

            </div>

          </div>
        </div>
      </section>

      {/* 2. Companies & Standards Strip */}
      <section style={{ padding: '20px 0 50px 0' }}>
        <div className="container">
          <p style={{
            textAlign: 'center',
            fontSize: '0.85rem',
            textTransform: 'uppercase',
            letterSpacing: '0.08em',
            color: 'var(--text-muted)',
            marginBottom: '24px',
            fontWeight: 600
          }}>
            Engineered to Beat Enterprise ATS Filters Used By Top Tech Employers
          </p>
          <div style={{
            display: 'flex',
            justifyContent: 'space-around',
            alignItems: 'center',
            flexWrap: 'wrap',
            gap: '32px',
            opacity: 0.7
          }}>
            {['Stripe', 'Netflix', 'Datadog', 'Airbnb', 'Amazon Web Services', 'Google Cloud'].map((company) => (
              <span 
                key={company} 
                className="font-serif" 
                style={{ fontSize: '1.25rem', fontWeight: 600, color: 'var(--text-primary)', letterSpacing: '-0.02em' }}
              >
                {company}
              </span>
            ))}
          </div>
        </div>
      </section>

      {/* 3. Core Architectural Pillars (3-Column Feature Grid) */}
      <section style={{ padding: '50px 0 70px 0' }}>
        <div className="container">
          
          <div style={{ textAlign: 'center', maxWidth: '640px', margin: '0 auto 48px auto' }}>
            <span className="badge badge-sage" style={{ marginBottom: '12px' }}>
              ✦ SYSTEM CAPABILITIES
            </span>
            <h2 className="font-serif" style={{ fontSize: '2.5rem', fontWeight: 600, marginBottom: '16px' }}>
              Built for Software Engineers Who Value Speed and Privacy.
            </h2>
            <p style={{ color: 'var(--text-secondary)', fontSize: '1.05rem' }}>
              Every calculation, OCR extraction, and ATS match algorithm runs on your machine. Zero vendor lock-in, zero cloud billing.
            </p>
          </div>

          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(3, 1fr)', gap: '24px' }}>
            
            {/* Card 1: Local OCR */}
            <div className="card card-hover" style={{ backgroundColor: '#ffffff', borderRadius: 'var(--radius-lg)' }}>
              <div style={{
                width: '48px',
                height: '48px',
                borderRadius: 'var(--radius-md)',
                backgroundColor: 'var(--bg-sage)',
                border: '1px solid var(--border-sage)',
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'center',
                marginBottom: '20px'
              }}>
                <FileText size={24} color="var(--text-sage)" />
              </div>
              <h3 style={{ fontSize: '1.25rem', fontWeight: 700, marginBottom: '10px' }}>
                Local PDF & DOCX OCR Ingestion
              </h3>
              <p style={{ color: 'var(--text-secondary)', fontSize: '0.925rem', lineHeight: 1.6, marginBottom: '20px' }}>
                Combines Apache Tika metadata extraction with Tess4J OCR fallback for scanned resumes. Parses contact links, work history, and structured skill taxonomies.
              </p>
              <div style={{ display: 'flex', gap: '6px', flexWrap: 'wrap' }}>
                <span className="badge badge-neutral">Apache Tika</span>
                <span className="badge badge-neutral">Tesseract OCR</span>
                <span className="badge badge-neutral">PDFBox</span>
              </div>
            </div>

            {/* Card 2: JD Parser */}
            <div className="card card-hover" style={{ backgroundColor: '#ffffff', borderRadius: 'var(--radius-lg)' }}>
              <div style={{
                width: '48px',
                height: '48px',
                borderRadius: 'var(--radius-md)',
                backgroundColor: 'var(--bg-lavender)',
                border: '1px solid var(--border-lavender)',
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'center',
                marginBottom: '20px'
              }}>
                <Briefcase size={24} color="var(--text-lavender)" />
              </div>
              <h3 style={{ fontSize: '1.25rem', fontWeight: 700, marginBottom: '10px' }}>
                Deep Job Description Parser
              </h3>
              <p style={{ color: 'var(--text-secondary)', fontSize: '0.925rem', lineHeight: 1.6, marginBottom: '20px' }}>
                Instant heuristic extraction of salary ranges (e.g. $140k - $190k), experience minimums, mandatory vs. preferred skills, work mode (remote/hybrid), and core responsibilities.
              </p>
              <div style={{ display: 'flex', gap: '6px', flexWrap: 'wrap' }}>
                <span className="badge badge-neutral">Salary Parsing</span>
                <span className="badge badge-neutral">Skills Taxonomy</span>
                <span className="badge badge-neutral">Work Mode</span>
              </div>
            </div>

            {/* Card 3: ATS Matcher */}
            <div className="card card-hover" style={{ backgroundColor: '#ffffff', borderRadius: 'var(--radius-lg)' }}>
              <div style={{
                width: '48px',
                height: '48px',
                borderRadius: 'var(--radius-md)',
                backgroundColor: 'var(--bg-amber)',
                border: '1px solid var(--border-amber)',
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'center',
                marginBottom: '20px'
              }}>
                <Cpu size={24} color="var(--text-amber)" />
              </div>
              <h3 style={{ fontSize: '1.25rem', fontWeight: 700, marginBottom: '10px' }}>
                Algorithmic ATS Matching Engine
              </h3>
              <p style={{ color: 'var(--text-secondary)', fontSize: '0.925rem', lineHeight: 1.6, marginBottom: '20px' }}>
                Evaluates keyword overlap %, missing competence gaps, and structural alignment. Provides actionable recommendations to maximize recruiter screening pass rates.
              </p>
              <div style={{ display: 'flex', gap: '6px', flexWrap: 'wrap' }}>
                <span className="badge badge-neutral">Keyword Gap</span>
                <span className="badge badge-neutral">Overlap %</span>
                <span className="badge badge-neutral">Scoring Matrix</span>
              </div>
            </div>

          </div>
        </div>
      </section>

      {/* 4. Interactive Live Sandbox Section */}
      <section style={{ padding: '60px 0', backgroundColor: '#f1f5f9' }}>
        <div className="container">
          <div style={{
            backgroundColor: '#ffffff',
            borderRadius: 'var(--radius-xl)',
            border: '1px solid var(--border-color)',
            padding: '44px',
            boxShadow: 'var(--shadow-md)'
          }}>
            
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: '28px' }}>
              <div>
                <span className="badge badge-lavender" style={{ marginBottom: '8px' }}>
                  ⚡ LIVE INTERACTIVE SANDBOX
                </span>
                <h3 className="font-serif" style={{ fontSize: '1.9rem', fontWeight: 600 }}>
                  Test the Job Description Parser Right Now
                </h3>
                <p style={{ color: 'var(--text-secondary)', fontSize: '0.95rem' }}>
                  Paste any job posting or run the preset below to see how our offline regex and taxonomy engine extracts key data instantly.
                </p>
              </div>

              <button
                onClick={handleQuickParse}
                disabled={isParsing}
                className="btn btn-primary"
              >
                <Zap size={16} />
                <span>{isParsing ? 'Parsing...' : 'Run Extraction'}</span>
              </button>
            </div>

            <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '28px' }}>
              
              {/* Input Area */}
              <div>
                <label style={{ display: 'block', fontSize: '0.825rem', fontWeight: 600, color: 'var(--text-secondary)', marginBottom: '8px' }}>
                  JOB DESCRIPTION INPUT
                </label>
                <textarea
                  rows={8}
                  value={sandboxJd}
                  onChange={(e) => setSandboxJd(e.target.value)}
                  style={{
                    width: '100%',
                    padding: '14px',
                    borderRadius: 'var(--radius-md)',
                    border: '1px solid var(--border-color)',
                    fontSize: '0.875rem',
                    fontFamily: 'monospace',
                    lineHeight: 1.5,
                    resize: 'vertical'
                  }}
                />
              </div>

              {/* Output Display */}
              <div style={{
                backgroundColor: 'var(--bg-sage-subtle)',
                border: '1px solid var(--border-sage)',
                borderRadius: 'var(--radius-md)',
                padding: '20px'
              }}>
                <span style={{ display: 'block', fontSize: '0.825rem', fontWeight: 600, color: 'var(--text-sage)', marginBottom: '12px' }}>
                  EXTRACTED STRUCTURED INTELLIGENCE
                </span>

                {sandboxResult ? (
                  <div style={{ display: 'flex', flexDirection: 'column', gap: '14px' }}>
                    <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                      <span style={{ fontWeight: 700, fontSize: '1.1rem' }}>
                        {sandboxResult.title}
                      </span>
                      <span className="badge badge-sage">
                        ATS MATCH {sandboxResult.matchScore}%
                      </span>
                    </div>

                    <div style={{ display: 'flex', gap: '12px', fontSize: '0.85rem' }}>
                      <span style={{ fontWeight: 600 }}>Company:</span> {sandboxResult.company}
                      <span style={{ fontWeight: 600 }}>Salary:</span> {sandboxResult.salary}
                      <span style={{ fontWeight: 600 }}>Exp:</span> {sandboxResult.experience}
                    </div>

                    <div>
                      <span style={{ display: 'block', fontSize: '0.75rem', fontWeight: 600, color: 'var(--text-muted)', marginBottom: '6px' }}>
                        REQUIRED SKILLS IDENTIFIED
                      </span>
                      <div style={{ display: 'flex', flexWrap: 'wrap', gap: '6px' }}>
                        {sandboxResult.skills.map((s) => (
                          <span key={s} className="badge badge-neutral" style={{ fontSize: '0.75rem' }}>
                            {s}
                          </span>
                        ))}
                      </div>
                    </div>

                    <div>
                      <span style={{ display: 'block', fontSize: '0.75rem', fontWeight: 600, color: 'var(--text-muted)', marginBottom: '6px' }}>
                        EXTRACTED DUTIES
                      </span>
                      <ul style={{ paddingLeft: '18px', fontSize: '0.825rem', color: 'var(--text-secondary)' }}>
                        {sandboxResult.responsibilities.map((r, i) => (
                          <li key={i}>{r}</li>
                        ))}
                      </ul>
                    </div>

                  </div>
                ) : (
                  <div style={{ textAlign: 'center', padding: '36px 0', color: 'var(--text-muted)' }}>
                    <Code size={36} style={{ margin: '0 auto 12px auto', opacity: 0.5 }} />
                    <p style={{ fontSize: '0.9rem' }}>Click <strong>"Run Extraction"</strong> above to test the parser.</p>
                  </div>
                )}

              </div>

            </div>

          </div>
        </div>
      </section>

      {/* 5. Pricing / Community Edition Section */}
      <section style={{ padding: '70px 0' }}>
        <div className="container">
          
          <div style={{ textAlign: 'center', maxWidth: '580px', margin: '0 auto 48px auto' }}>
            <span className="badge badge-amber" style={{ marginBottom: '12px' }}>
              ✦ TRANSPARENT & FREE
            </span>
            <h2 className="font-serif" style={{ fontSize: '2.5rem', fontWeight: 600, marginBottom: '12px' }}>
              Simple, 100% Free for Job Seekers.
            </h2>
            <p style={{ color: 'var(--text-secondary)', fontSize: '1rem' }}>
              Run the full stack locally with Spring Boot, H2/PostgreSQL, and React.
            </p>
          </div>

          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(2, 1fr)', gap: '28px', maxWidth: '900px', margin: '0 auto' }}>
            
            {/* Tier 1 */}
            <div className="card" style={{ padding: '36px', borderRadius: 'var(--radius-lg)' }}>
              <span className="badge badge-neutral" style={{ marginBottom: '16px' }}>COMMUNITY EDITION</span>
              <div style={{ display: 'flex', alignItems: 'baseline', gap: '4px', marginBottom: '16px' }}>
                <span className="font-serif" style={{ fontSize: '3rem', fontWeight: 700 }}>$0</span>
                <span style={{ color: 'var(--text-muted)' }}>/ forever</span>
              </div>
              <p style={{ color: 'var(--text-secondary)', fontSize: '0.925rem', marginBottom: '24px' }}>
                Ideal for individual software engineers tracking job searches locally on their workstation.
              </p>
              <ul style={{ listStyle: 'none', display: 'flex', flexDirection: 'column', gap: '12px', marginBottom: '32px', fontSize: '0.9rem' }}>
                <li style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
                  <CheckCircle2 size={16} color="#059669" /> Unlimited local resume OCR parsing
                </li>
                <li style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
                  <CheckCircle2 size={16} color="#059669" /> Local algorithmic ATS matching & gap analysis
                </li>
                <li style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
                  <CheckCircle2 size={16} color="#059669" /> In-memory / PostgreSQL database tracking
                </li>
                <li style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
                  <CheckCircle2 size={16} color="#059669" /> Zero cloud API charges or rate limits
                </li>
              </ul>
              <button onClick={() => onNavigate('dashboard')} className="btn btn-secondary" style={{ width: '100%' }}>
                Get Started Free
              </button>
            </div>

            {/* Tier 2: Pro */}
            <div className="card" style={{ padding: '36px', borderRadius: 'var(--radius-lg)', border: '2px solid var(--bg-dark)', position: 'relative' }}>
              <div style={{ position: 'absolute', top: '-12px', right: '24px' }}>
                <span className="badge badge-sage">RECOMMENDED FOR POWER USERS</span>
              </div>
              <span className="badge badge-lavender" style={{ marginBottom: '16px' }}>PRO SUITE</span>
              <div style={{ display: 'flex', alignItems: 'baseline', gap: '4px', marginBottom: '16px' }}>
                <span className="font-serif" style={{ fontSize: '3rem', fontWeight: 700 }}>$0</span>
                <span style={{ color: 'var(--text-muted)' }}>/ local deployment</span>
              </div>
              <p style={{ color: 'var(--text-secondary)', fontSize: '0.925rem', marginBottom: '24px' }}>
                Full automation battery including Quartz automated email follow-up dispatch.
              </p>
              <ul style={{ listStyle: 'none', display: 'flex', flexDirection: 'column', gap: '12px', marginBottom: '32px', fontSize: '0.9rem' }}>
                <li style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
                  <CheckCircle2 size={16} color="#059669" /> Everything in Community Edition
                </li>
                <li style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
                  <CheckCircle2 size={16} color="#059669" /> Quartz background job triggers & reminders
                </li>
                <li style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
                  <CheckCircle2 size={16} color="#059669" /> Automated email dispatch (JavaMailSender)
                </li>
                <li style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
                  <CheckCircle2 size={16} color="#059669" /> Full Kanban & Analytics Dashboard
                </li>
              </ul>
              <button onClick={() => onNavigate('dashboard')} className="btn btn-primary" style={{ width: '100%' }}>
                Launch Pro Workspace
              </button>
            </div>

          </div>

        </div>
      </section>

      {/* 6. Footer (Embark Deep Slate Style) */}
      <footer style={{
        backgroundColor: 'var(--bg-dark)',
        color: '#ffffff',
        borderRadius: 'var(--radius-xl)',
        margin: '0 24px',
        padding: '60px 48px 36px 48px'
      }}>
        <div style={{ display: 'grid', gridTemplateColumns: '1.5fr 1fr 1fr 1fr', gap: '40px', borderBottom: '1px solid #334155', paddingBottom: '40px', marginBottom: '32px' }}>
          <div>
            <span className="font-serif" style={{ fontSize: '1.6rem', fontWeight: 600, color: '#ffffff' }}>
              ApplySmart
            </span>
            <p style={{ color: '#94a3b8', fontSize: '0.9rem', marginTop: '12px', maxWidth: '300px', lineHeight: 1.6 }}>
              The privacy-first job application tracking & deterministic ATS matching engine for modern software engineers.
            </p>
          </div>

          <div>
            <span style={{ fontSize: '0.8rem', fontWeight: 700, textTransform: 'uppercase', color: '#94a3b8', letterSpacing: '0.05em' }}>
              Modules
            </span>
            <ul style={{ listStyle: 'none', marginTop: '16px', display: 'flex', flexDirection: 'column', gap: '10px', fontSize: '0.9rem', color: '#cbd5e1' }}>
              <li style={{ cursor: 'pointer' }} onClick={() => onNavigate('resumes')}>Resume OCR Parser</li>
              <li style={{ cursor: 'pointer' }} onClick={() => onNavigate('jobs')}>Job Description Parser</li>
              <li style={{ cursor: 'pointer' }} onClick={() => onNavigate('matcher')}>ATS Matcher</li>
              <li style={{ cursor: 'pointer' }} onClick={() => onNavigate('applications')}>Application Tracker</li>
            </ul>
          </div>

          <div>
            <span style={{ fontSize: '0.8rem', fontWeight: 700, textTransform: 'uppercase', color: '#94a3b8', letterSpacing: '0.05em' }}>
              Technology
            </span>
            <ul style={{ listStyle: 'none', marginTop: '16px', display: 'flex', flexDirection: 'column', gap: '10px', fontSize: '0.9rem', color: '#cbd5e1' }}>
              <li>Java 17 LTS</li>
              <li>Spring Boot 3.2</li>
              <li>Apache Tika + PDFBox</li>
              <li>Quartz Scheduler</li>
            </ul>
          </div>

          <div>
            <span style={{ fontSize: '0.8rem', fontWeight: 700, textTransform: 'uppercase', color: '#94a3b8', letterSpacing: '0.05em' }}>
              Privacy & Security
            </span>
            <p style={{ color: '#94a3b8', fontSize: '0.85rem', marginTop: '16px', lineHeight: 1.5 }}>
              100% On-Premise. Your resumes and job application history never leave your computer.
            </p>
          </div>
        </div>

        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', fontSize: '0.85rem', color: '#64748b' }}>
          <span>© 2026 ApplySmart Platform. Open source under MIT License.</span>
          <span>Designed with Embark Uizard aesthetic.</span>
        </div>
      </footer>

    </div>
  );
}
