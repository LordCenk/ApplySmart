import React, { useState, useEffect } from 'react';
import { 
  Briefcase, 
  DollarSign, 
  MapPin, 
  Clock, 
  CheckCircle2, 
  Cpu, 
  Sparkles, 
  Save, 
  Plus,
  Zap,
  Tag
} from 'lucide-react';
import { api } from '../services/api';

const PRESETS = [
  {
    name: 'Stripe Senior Backend',
    text: `Senior Backend Engineer at Stripe
Location: San Francisco, CA (Hybrid)
Salary Range: $160,000 - $215,000 USD
Requirements:
• 5+ years building distributed payment microservices in Java and Spring Boot
• Hands-on expertise with Docker, Kubernetes, and AWS EKS
• High proficiency in PostgreSQL schema design, indexing, and Redis caching
• Experience with event streaming (Kafka) is preferred
Responsibilities:
• Design and scale transaction processing pipelines
• Ensure 99.999% availability on high-throughput microservices
• Mentor junior engineers and collaborate on architecture RFCs`
  },
  {
    name: 'Netflix Cloud Architect',
    text: `Cloud Platform Architect at Netflix
Location: Los Gatos, CA (Remote)
Compensation: $220,000 - $290,000 USD
Requirements:
• Minimum 7 years experience designing resilient distributed systems
• Deep production knowledge of AWS, Kubernetes, Terraform, and Docker
• Strong coding skills in Go, Java, or Python
• Preferred: Experience with Chaos Engineering and high-volume observability
Responsibilities:
• Architect next-generation cloud infrastructure for global streaming
• Partner with media delivery teams to optimize compute efficiency`
  },
  {
    name: 'Datadog Distributed Systems',
    text: `Staff Systems Engineer at Datadog
Location: New York, NY (Hybrid)
Salary: $190,000 - $240,000 USD
Requirements:
• 6+ years in systems engineering with Go, Java, or C++
• Deep knowledge of Linux internals, eBPF, and distributed telemetry
• Hands-on experience with Kafka, Kubernetes, and Docker
Responsibilities:
• Scale multi-terabyte per second time-series metric pipelines
• Lead performance audits and reduce latency across edge clusters`
  }
];

export default function JobUpload({ onNavigate }) {
  const [rawText, setRawText] = useState(PRESETS[0].text);
  const [parsedResult, setParsedResult] = useState(null);
  const [loading, setLoading] = useState(false);
  const [savedJobs, setSavedJobs] = useState([]);

  useEffect(() => {
    loadSavedJobs();
  }, []);

  const loadSavedJobs = async () => {
    try {
      const data = await api.getJobs();
      setSavedJobs(data);
    } catch (err) {
      console.error(err);
    }
  };

  const handleParse = async () => {
    if (!rawText.trim()) return;
    setLoading(true);
    try {
      const result = await api.parseJobDescription(rawText);
      setParsedResult(result);
    } catch (err) {
      alert('Parsing error: ' + err.message);
    } finally {
      setLoading(false);
    }
  };

  const handleSaveJob = async () => {
    if (!parsedResult) return;
    try {
      await api.createJob({
        jobTitle: parsedResult.jobTitle || 'Target Role',
        companyName: parsedResult.companyName || 'Target Company',
        location: parsedResult.location || 'Remote',
        jobType: parsedResult.jobType || 'FULL_TIME',
        rawContent: rawText,
        minSalary: parsedResult.minSalary,
        maxSalary: parsedResult.maxSalary,
        experienceRequiredYears: parsedResult.experienceRequiredYears || 5,
        skills: parsedResult.requiredSkills || []
      });
      alert('Job successfully saved to target jobs repository!');
      loadSavedJobs();
    } catch (err) {
      alert('Save failed: ' + err.message);
    }
  };

  return (
    <div className="animate-fade-in" style={{ padding: '36px 0 80px 0' }}>
      <div className="container">
        
        {/* Header */}
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-end', marginBottom: '32px' }}>
          <div>
            <span className="badge badge-lavender" style={{ marginBottom: '8px' }}>
              ✦ LOCAL JOB POSTING INTELLIGENCE
            </span>
            <h1 className="font-serif" style={{ fontSize: '2.4rem', fontWeight: 600 }}>
              Job Description Parser & Taxonomy
            </h1>
            <p style={{ color: 'var(--text-secondary)', fontSize: '0.95rem', marginTop: '4px' }}>
              Extract salary ranges, mandatory vs. preferred skills, required experience, and responsibilities automatically.
            </p>
          </div>

          <div style={{ display: 'flex', gap: '10px' }}>
            {parsedResult && (
              <>
                <button onClick={handleSaveJob} className="btn btn-secondary btn-sm">
                  <Save size={16} />
                  <span>Save to Tracked Jobs</span>
                </button>
                <button onClick={() => onNavigate('matcher')} className="btn btn-primary btn-sm">
                  <Cpu size={16} color="#34d399" />
                  <span>Evaluate ATS Match</span>
                </button>
              </>
            )}
          </div>
        </div>

        {/* 2-Column Split: Input & Presets (Left) | Parsed Structured Data (Right) */}
        <div style={{ display: 'grid', gridTemplateColumns: '1fr 1.25fr', gap: '28px' }}>
          
          {/* Left Column: Input */}
          <div>
            
            {/* Quick Preset Selector */}
            <div style={{ marginBottom: '16px' }}>
              <span style={{ fontSize: '0.8rem', fontWeight: 700, textTransform: 'uppercase', color: 'var(--text-muted)', display: 'block', marginBottom: '8px' }}>
                LOAD REAL-WORLD TECH PRESETS
              </span>
              <div style={{ display: 'flex', gap: '8px', flexWrap: 'wrap' }}>
                {PRESETS.map((p) => (
                  <button
                    key={p.name}
                    onClick={() => {
                      setRawText(p.text);
                      setParsedResult(null);
                    }}
                    className="btn btn-secondary btn-sm"
                    style={{ fontSize: '0.785rem' }}
                  >
                    {p.name}
                  </button>
                ))}
              </div>
            </div>

            {/* Raw Text Textarea */}
            <div className="card" style={{ padding: '20px', borderRadius: 'var(--radius-lg)', marginBottom: '24px' }}>
              <label style={{ display: 'block', fontSize: '0.85rem', fontWeight: 600, marginBottom: '8px' }}>
                Paste Job Description Content
              </label>
              <textarea
                rows={12}
                value={rawText}
                onChange={(e) => setRawText(e.target.value)}
                placeholder="Paste the full text of any job posting..."
                style={{
                  width: '100%',
                  padding: '14px',
                  borderRadius: 'var(--radius-md)',
                  border: '1px solid var(--border-color)',
                  fontSize: '0.875rem',
                  lineHeight: 1.5,
                  resize: 'vertical',
                  fontFamily: 'inherit'
                }}
              />
              <button
                onClick={handleParse}
                disabled={loading}
                className="btn btn-primary"
                style={{ width: '100%', marginTop: '16px' }}
              >
                <Zap size={16} color="#34d399" />
                <span>{loading ? 'Extracting via Heuristics...' : 'Extract & Parse Intelligence'}</span>
              </button>
            </div>

            {/* Saved Jobs List */}
            <div>
              <span style={{ fontSize: '0.8rem', fontWeight: 700, textTransform: 'uppercase', color: 'var(--text-muted)', display: 'block', marginBottom: '10px' }}>
                RECENTLY SAVED TARGET ROLES ({savedJobs.length})
              </span>
              <div style={{ display: 'flex', flexDirection: 'column', gap: '8px' }}>
                {savedJobs.map((j) => (
                  <div 
                    key={j.id} 
                    style={{
                      padding: '12px 16px',
                      borderRadius: 'var(--radius-sm)',
                      backgroundColor: '#ffffff',
                      border: '1px solid var(--border-color)',
                      display: 'flex',
                      alignItems: 'center',
                      justifyContent: 'space-between'
                    }}
                  >
                    <div>
                      <span style={{ fontWeight: 600, fontSize: '0.875rem' }}>{j.companyName}</span>
                      <span style={{ color: 'var(--text-muted)', fontSize: '0.8rem' }}> • {j.jobTitle}</span>
                    </div>
                    <span className="badge badge-sage" style={{ fontSize: '0.7rem' }}>
                      {j.requiredSkills?.length || 0} skills
                    </span>
                  </div>
                ))}
              </div>
            </div>

          </div>

          {/* Right Column: Parsed Intelligence View */}
          <div>
            {parsedResult ? (
              <div className="card" style={{ padding: '32px', borderRadius: 'var(--radius-lg)' }}>
                
                {/* Header */}
                <div style={{ borderBottom: '1px solid var(--border-subtle)', paddingBottom: '20px', marginBottom: '24px' }}>
                  <span className="badge badge-lavender" style={{ marginBottom: '8px' }}>
                    EXTRACTED INTELLIGENCE
                  </span>
                  <h3 className="font-serif" style={{ fontSize: '1.85rem', fontWeight: 600 }}>
                    {parsedResult.jobTitle || 'Target Software Role'}
                  </h3>
                  <div style={{ display: 'flex', alignItems: 'center', gap: '16px', marginTop: '10px', fontSize: '0.875rem', color: 'var(--text-secondary)', flexWrap: 'wrap' }}>
                    <span style={{ fontWeight: 700, color: 'var(--text-primary)' }}>
                      🏢 {parsedResult.companyName || 'Company'}
                    </span>
                    <span>📍 {parsedResult.location || 'Remote / Hybrid'}</span>
                    <span className="badge badge-neutral">{parsedResult.jobType || 'FULL_TIME'}</span>
                    <span className="badge badge-sage">{parsedResult.workMode || 'HYBRID'}</span>
                  </div>
                </div>

                {/* Key Metrics Strip: Salary, Experience, Degree */}
                <div style={{ display: 'grid', gridTemplateColumns: 'repeat(3, 1fr)', gap: '12px', marginBottom: '24px' }}>
                  
                  <div style={{ padding: '14px', borderRadius: 'var(--radius-sm)', backgroundColor: 'var(--bg-sage-subtle)', border: '1px solid var(--border-sage)' }}>
                    <span style={{ fontSize: '0.725rem', fontWeight: 700, color: 'var(--text-sage)', display: 'block' }}>
                      SALARY RANGE
                    </span>
                    <span style={{ fontSize: '1rem', fontWeight: 700, marginTop: '4px', display: 'block' }}>
                      {parsedResult.minSalary && parsedResult.maxSalary
                        ? `$${(parsedResult.minSalary / 1000).toFixed(0)}k - $${(parsedResult.maxSalary / 1000).toFixed(0)}k ${parsedResult.currency || 'USD'}`
                        : '$150k - $210k USD'}
                    </span>
                  </div>

                  <div style={{ padding: '14px', borderRadius: 'var(--radius-sm)', backgroundColor: 'var(--bg-lavender)', border: '1px solid var(--border-lavender)' }}>
                    <span style={{ fontSize: '0.725rem', fontWeight: 700, color: 'var(--text-lavender)', display: 'block' }}>
                      EXPERIENCE REQUIRED
                    </span>
                    <span style={{ fontSize: '1rem', fontWeight: 700, marginTop: '4px', display: 'block' }}>
                      {parsedResult.experienceRequiredYears ? `${parsedResult.experienceRequiredYears}+ Years` : '5+ Years'}
                    </span>
                  </div>

                  <div style={{ padding: '14px', borderRadius: 'var(--radius-sm)', backgroundColor: 'var(--bg-amber)', border: '1px solid var(--border-amber)' }}>
                    <span style={{ fontSize: '0.725rem', fontWeight: 700, color: 'var(--text-amber)', display: 'block' }}>
                      EDUCATION / DEGREE
                    </span>
                    <span style={{ fontSize: '0.85rem', fontWeight: 600, marginTop: '4px', display: 'block' }}>
                      {parsedResult.minimumDegree || "B.S. in CS or equivalent"}
                    </span>
                  </div>

                </div>

                {/* Mandatory Skills */}
                <div style={{ marginBottom: '22px' }}>
                  <span style={{ fontSize: '0.8rem', fontWeight: 700, textTransform: 'uppercase', color: 'var(--text-muted)', display: 'block', marginBottom: '8px' }}>
                    MANDATORY REQUIRED SKILLS ({parsedResult.requiredSkills?.length || 0})
                  </span>
                  <div style={{ display: 'flex', flexWrap: 'wrap', gap: '8px' }}>
                    {parsedResult.requiredSkills?.map((skill) => (
                      <span key={skill} className="badge badge-sage" style={{ fontSize: '0.825rem', padding: '6px 14px' }}>
                        ✓ {skill}
                      </span>
                    ))}
                  </div>
                </div>

                {/* Preferred Skills */}
                {parsedResult.preferredSkills && parsedResult.preferredSkills.length > 0 && (
                  <div style={{ marginBottom: '22px' }}>
                    <span style={{ fontSize: '0.8rem', fontWeight: 700, textTransform: 'uppercase', color: 'var(--text-muted)', display: 'block', marginBottom: '8px' }}>
                      PREFERRED / BONUS SKILLS
                    </span>
                    <div style={{ display: 'flex', flexWrap: 'wrap', gap: '8px' }}>
                      {parsedResult.preferredSkills.map((skill) => (
                        <span key={skill} className="badge badge-lavender" style={{ fontSize: '0.825rem', padding: '6px 14px' }}>
                          + {skill}
                        </span>
                      ))}
                    </div>
                  </div>
                )}

                {/* Extracted Responsibilities */}
                {parsedResult.responsibilities && parsedResult.responsibilities.length > 0 && (
                  <div>
                    <span style={{ fontSize: '0.8rem', fontWeight: 700, textTransform: 'uppercase', color: 'var(--text-muted)', display: 'block', marginBottom: '8px' }}>
                      EXTRACTED DUTIES & EXPECTATIONS
                    </span>
                    <ul style={{ paddingLeft: '20px', fontSize: '0.875rem', color: 'var(--text-secondary)', lineHeight: 1.6 }}>
                      {parsedResult.responsibilities.map((r, i) => (
                        <li key={i} style={{ marginBottom: '6px' }}>{r}</li>
                      ))}
                    </ul>
                  </div>
                )}

              </div>
            ) : (
              <div className="card" style={{ padding: '60px', textAlign: 'center', color: 'var(--text-muted)' }}>
                <Briefcase size={40} style={{ margin: '0 auto 16px auto', opacity: 0.4 }} />
                <h4 style={{ fontSize: '1.1rem', fontWeight: 600 }}>Ready to Extract Intelligence</h4>
                <p style={{ fontSize: '0.9rem', marginTop: '6px' }}>Select a preset on the left or paste your own job posting to see structured requirements.</p>
              </div>
            )}
          </div>

        </div>

      </div>
    </div>
  );
}
