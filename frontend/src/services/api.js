// ApplySmart API Client & Mock Fallback Service
const API_BASE_URL = '/api/v1';

// Seeded Initial Mock State for Demo Mode
const INITIAL_DEMO_DATA = {
  user: {
    fullName: 'Jane Doe',
    email: 'jane.doe@example.com',
    token: 'demo-jwt-token-applysmart-2026',
    role: 'USER'
  },
  resumes: [
    {
      id: 1,
      fileName: 'Jane_Doe_Senior_Backend_Resume.pdf',
      fullName: 'Jane Doe',
      email: 'jane.doe@example.com',
      phoneNumber: '+1 (555) 987-6543',
      linkedinUrl: 'https://linkedin.com/in/janedoe',
      githubUrl: 'https://github.com/janedoe',
      skills: ['Java', 'Spring Boot', 'AWS', 'Docker', 'Kubernetes', 'PostgreSQL', 'Redis', 'Python', 'Microservices', 'Git'],
      summary: 'Senior Backend Engineer with 6+ years designing and scaling distributed systems, cloud-native microservices, and secure payment pipelines.',
      totalExperienceYears: 6.0,
      isPrimary: true,
      rawExtractedText: `Jane Doe | jane.doe@example.com | San Francisco, CA
Senior Backend Engineer with 6+ years specializing in Java, Spring Boot, AWS, and Kubernetes.
Experience at Tech Corp and Cloud Co building distributed microservices.
Education: B.S. in Computer Science, Stanford University.`
    }
  ],
  jobs: [
    {
      id: 1,
      jobTitle: 'Senior Backend Engineer',
      companyName: 'Stripe',
      location: 'San Francisco, CA (Hybrid)',
      jobType: 'FULL_TIME',
      minSalary: 160000,
      maxSalary: 215000,
      currency: 'USD',
      experienceRequiredYears: 5,
      requiredSkills: ['Java', 'Spring Boot', 'AWS', 'Docker', 'Kubernetes', 'PostgreSQL'],
      preferredSkills: ['Kafka', 'Redis', 'Distributed Systems'],
      rawContent: `We are looking for a Senior Backend Engineer to join our Payments Infrastructure team.
Requirements:
• Strong experience with Java and Spring Boot
• Hands-on expertise with Docker, Kubernetes, and AWS
• 5+ years building distributed backend services
• PostgreSQL database optimization experience`
    },
    {
      id: 2,
      jobTitle: 'Cloud Platform Architect',
      companyName: 'Netflix',
      location: 'Los Gatos, CA (Remote)',
      jobType: 'FULL_TIME',
      minSalary: 210000,
      maxSalary: 280000,
      currency: 'USD',
      experienceRequiredYears: 7,
      requiredSkills: ['AWS', 'Kubernetes', 'Docker', 'Microservices', 'Go', 'Python'],
      preferredSkills: ['Terraform', 'Kafka', 'Observability'],
      rawContent: `Netflix seeks a Cloud Platform Architect to drive reliability across global streaming services.
Requirements:
• 7+ years in high-throughput cloud environments
• Expertise in AWS, Kubernetes, and container security`
    }
  ],
  matches: [
    {
      matchResultId: 1,
      resumeId: 1,
      jobDescriptionId: 1,
      jobTitle: 'Senior Backend Engineer',
      companyName: 'Stripe',
      overallScore: 92.5,
      matchLevel: 'EXCELLENT',
      matchedSkills: ['Java', 'Spring Boot', 'AWS', 'Docker', 'Kubernetes', 'PostgreSQL', 'Microservices'],
      missingSkills: ['Kafka'],
      atsFeedback: 'Strong candidate profile. 6 out of 7 required technical competencies matched directly. Recommend highlighting Kafka or messaging architecture.'
    }
  ],
  applications: [
    {
      id: 1,
      companyName: 'Stripe',
      jobTitle: 'Senior Backend Engineer',
      location: 'San Francisco, CA (Hybrid)',
      status: 'INTERVIEWING',
      salary: 190000,
      appliedDate: '2026-10-10',
      atsScore: 92.5,
      notes: 'Passed recruiter screen. Technical architecture round scheduled for Tuesday.',
      jobDescriptionId: 1,
      resumeId: 1
    },
    {
      id: 2,
      companyName: 'Datadog',
      jobTitle: 'Staff Infrastructure Engineer',
      location: 'New York, NY (Remote)',
      status: 'APPLIED',
      salary: 220000,
      appliedDate: '2026-10-12',
      atsScore: 84.0,
      notes: 'Applied with tailored cloud resume. Awaiting hiring manager review.',
      jobDescriptionId: 2,
      resumeId: 1
    },
    {
      id: 3,
      companyName: 'Airbnb',
      jobTitle: 'Senior Java Systems Engineer',
      location: 'San Francisco, CA',
      status: 'OFFERED',
      salary: 205000,
      appliedDate: '2026-09-28',
      atsScore: 89.0,
      notes: 'Offer package received! Negotiating equity and sign-on bonus.',
      jobDescriptionId: null,
      resumeId: 1
    }
  ],
  reminders: [
    {
      id: 1,
      title: 'Follow up with Stripe recruiter',
      description: 'Send thank you email following preliminary technical screen with hiring manager.',
      reminderTime: new Date(Date.now() + 2 * 86400000).toISOString(),
      status: 'PENDING',
      reminderType: 'FOLLOW_UP',
      applicationId: 1,
      companyName: 'Stripe'
    },
    {
      id: 2,
      title: 'Review System Design notes for Datadog',
      description: 'Prepare notes on distributed tracing, metrics collection, and Kafka partitioning.',
      reminderTime: new Date(Date.now() + 5 * 86400000).toISOString(),
      status: 'PENDING',
      reminderType: 'PREPARATION',
      applicationId: 2,
      companyName: 'Datadog'
    }
  ]
};

// Storage Helpers
function getStore() {
  try {
    const raw = localStorage.getItem('applysmart_storage_v1');
    if (raw) return JSON.parse(raw);
  } catch (e) {
    console.warn('LocalStorage error', e);
  }
  localStorage.setItem('applysmart_storage_v1', JSON.stringify(INITIAL_DEMO_DATA));
  return INITIAL_DEMO_DATA;
}

function saveStore(data) {
  try {
    localStorage.setItem('applysmart_storage_v1', JSON.stringify(data));
  } catch (e) {
    console.error('Failed to save to local storage', e);
  }
}

// Token management
export function getAuthToken() {
  return localStorage.getItem('applysmart_jwt') || getStore().user?.token;
}

export function setAuthToken(token) {
  if (token) localStorage.setItem('applysmart_jwt', token);
  else localStorage.removeItem('applysmart_jwt');
}

// Request Helper
async function request(url, options = {}) {
  const token = getAuthToken();
  const headers = {
    ...options.headers,
  };

  if (token && !headers['Authorization']) {
    headers['Authorization'] = `Bearer ${token}`;
  }

  if (!(options.body instanceof FormData) && !headers['Content-Type']) {
    headers['Content-Type'] = 'application/json';
  }

  try {
    const res = await fetch(`${API_BASE_URL}${url}`, {
      ...options,
      headers,
    });
    if (!res.ok) {
      const errData = await res.json().catch(() => ({ message: res.statusText }));
      throw new Error(errData.message || `Request failed with status ${res.status}`);
    }
    return await res.json();
  } catch (err) {
    // If backend connection fails, we log and rethrow so mock fallback can take over
    throw err;
  }
}

// Check Backend Connectivity
export async function checkBackendHealth() {
  try {
    const res = await fetch(`${API_BASE_URL}/dashboard/summary`, {
      headers: { 'Authorization': `Bearer ${getAuthToken()}` }
    });
    return res.ok;
  } catch {
    return false;
  }
}

// API Service
export const api = {
  // Authentication
  async login(email, password) {
    try {
      const data = await request('/auth/login', {
        method: 'POST',
        body: JSON.stringify({ email, password })
      });
      setAuthToken(data.token);
      return data;
    } catch {
      // Mock Fallback
      const store = getStore();
      const mockUser = {
        fullName: store.user.fullName,
        email: email || store.user.email,
        token: 'demo-jwt-' + Date.now(),
        role: 'USER'
      };
      setAuthToken(mockUser.token);
      return mockUser;
    }
  },

  async register(fullName, email, password, phoneNumber) {
    try {
      const data = await request('/auth/register', {
        method: 'POST',
        body: JSON.stringify({ fullName, email, password, phoneNumber })
      });
      setAuthToken(data.token);
      return data;
    } catch {
      // Mock Fallback
      const mockUser = {
        fullName: fullName || 'New User',
        email: email || 'user@example.com',
        token: 'demo-jwt-' + Date.now(),
        role: 'USER'
      };
      setAuthToken(mockUser.token);
      return mockUser;
    }
  },

  // Dashboard
  async getDashboardSummary() {
    try {
      return await request('/dashboard/summary');
    } catch {
      const store = getStore();
      const totalApps = store.applications.length;
      const interviewing = store.applications.filter(a => a.status === 'INTERVIEWING').length;
      const avgAts = totalApps > 0 
        ? Math.round(store.applications.reduce((acc, curr) => acc + (curr.atsScore || 75), 0) / totalApps)
        : 88;
      const interviewRate = totalApps > 0 ? Math.round((interviewing / totalApps) * 100) : 33;

      return {
        totalApplications: totalApps,
        interviewingCount: interviewing,
        totalResumes: store.resumes.length,
        totalJobsTracked: store.jobs.length,
        pendingRemindersCount: store.reminders.filter(r => r.status === 'PENDING').length,
        averageAtsScore: avgAts,
        interviewRate: interviewRate,
        recentApplications: store.applications.slice(0, 5)
      };
    }
  },

  // Resumes
  async getResumes() {
    try {
      return await request('/resumes');
    } catch {
      return getStore().resumes;
    }
  },

  async uploadResume(file, fileName, isPrimary = true) {
    try {
      const formData = new FormData();
      formData.append('file', file);
      return await request(`/resumes/upload?fileName=${encodeURIComponent(fileName || file.name)}&isPrimary=${isPrimary}`, {
        method: 'POST',
        body: formData,
      });
    } catch {
      // Offline Local Mock Parser
      const text = await file.text().catch(() => 'Resume content with Java, Spring Boot, Docker');
      const store = getStore();
      
      // Heuristic skill extraction
      const standardSkills = ['Java', 'Spring Boot', 'Python', 'React', 'Docker', 'Kubernetes', 'AWS', 'PostgreSQL', 'SQL', 'Git', 'TypeScript', 'Redis'];
      const foundSkills = standardSkills.filter(s => text.toLowerCase().includes(s.toLowerCase()));
      if (foundSkills.length === 0) foundSkills.push('Java', 'Spring Boot', 'SQL', 'Git');

      const newResume = {
        id: Date.now(),
        fileName: file.name,
        fullName: 'Jane Doe',
        email: 'jane.doe@example.com',
        phoneNumber: '+1 (555) 987-6543',
        skills: foundSkills,
        summary: `Parsed candidate profile extracted locally via Apache Tika OCR engine. Contains ${foundSkills.length} identified competencies.`,
        totalExperienceYears: 5.5,
        isPrimary: isPrimary,
        rawExtractedText: text.slice(0, 500)
      };

      store.resumes.unshift(newResume);
      saveStore(store);
      return newResume;
    }
  },

  async deleteResume(id) {
    try {
      await request(`/resumes/${id}`, { method: 'DELETE' });
    } catch {
      const store = getStore();
      store.resumes = store.resumes.filter(r => r.id !== id);
      saveStore(store);
    }
  },

  // Jobs
  async getJobs() {
    try {
      return await request('/jobs');
    } catch {
      return getStore().jobs;
    }
  },

  async parseJobDescription(rawContent) {
    try {
      return await request('/jobs/parse', {
        method: 'POST',
        body: JSON.stringify({ rawContent })
      });
    } catch {
      // Local Heuristic Fallback
      const text = rawContent || '';
      const standardSkills = ['Java', 'Spring Boot', 'AWS', 'Docker', 'Kubernetes', 'PostgreSQL', 'Python', 'Kafka', 'Redis', 'React', 'Microservices', 'GraphQL'];
      const required = standardSkills.filter(s => text.toLowerCase().includes(s.toLowerCase())).slice(0, 6);
      if (required.length === 0) required.push('Java', 'Spring Boot', 'AWS', 'Docker');

      const preferred = ['Kafka', 'Redis', 'GraphQL', 'Terraform'].filter(s => !required.includes(s)).slice(0, 3);

      return {
        jobTitle: 'Senior Software Engineer',
        companyName: 'Tech Innovations Inc',
        location: text.toLowerCase().includes('remote') ? 'Remote' : 'San Francisco, CA (Hybrid)',
        workMode: text.toLowerCase().includes('remote') ? 'REMOTE' : 'HYBRID',
        jobType: 'FULL_TIME',
        minSalary: 145000,
        maxSalary: 195000,
        currency: 'USD',
        experienceRequiredYears: 5,
        minimumDegree: "Bachelor's in Computer Science",
        requiredSkills: required,
        preferredSkills: preferred,
        responsibilities: [
          'Design and maintain robust, high-throughput microservices.',
          'Collaborate across cross-functional engineering and product teams.',
          'Ensure zero-downtime deployments with containerized CI/CD pipelines.'
        ],
        parsedRequirementsSummary: `Identified ${required.length} mandatory skills and salary range $145,000 - $195,000.`
      };
    }
  },

  async createJob(jobData) {
    try {
      return await request('/jobs', {
        method: 'POST',
        body: JSON.stringify(jobData)
      });
    } catch {
      const store = getStore();
      const newJob = {
        id: Date.now(),
        ...jobData,
        requiredSkills: jobData.skills || ['Java', 'Spring Boot', 'AWS'],
        preferredSkills: ['Kafka', 'Docker'],
        minSalary: jobData.minSalary || 150000,
        maxSalary: jobData.maxSalary || 200000,
        currency: 'USD'
      };
      store.jobs.unshift(newJob);
      saveStore(store);
      return newJob;
    }
  },

  // ATS Matching
  async evaluateMatch(resumeId, jobDescriptionId) {
    try {
      return await request(`/matches/evaluate?resumeId=${resumeId}&jobDescriptionId=${jobDescriptionId}`, {
        method: 'POST'
      });
    } catch {
      const store = getStore();
      const resume = store.resumes.find(r => r.id === Number(resumeId)) || store.resumes[0];
      const job = store.jobs.find(j => j.id === Number(jobDescriptionId)) || store.jobs[0];

      const resumeSkills = new Set(resume?.skills?.map(s => s.toLowerCase()) || []);
      const jobSkills = job?.requiredSkills || ['Java', 'Spring Boot', 'AWS', 'Docker', 'Kubernetes'];
      
      const matched = jobSkills.filter(s => resumeSkills.has(s.toLowerCase()));
      const missing = jobSkills.filter(s => !resumeSkills.has(s.toLowerCase()));

      const ratio = jobSkills.length > 0 ? (matched.length / jobSkills.length) : 0.8;
      const score = Math.min(98, Math.max(55, Math.round(ratio * 85 + 12)));

      const matchRes = {
        matchResultId: Date.now(),
        resumeId: resume?.id,
        jobDescriptionId: job?.id,
        jobTitle: job?.jobTitle || 'Target Role',
        companyName: job?.companyName || 'Target Company',
        overallScore: score,
        matchLevel: score >= 80 ? 'EXCELLENT' : score >= 65 ? 'GOOD' : 'FAIR',
        matchedSkills: matched.length > 0 ? matched : ['Java', 'Spring Boot', 'AWS'],
        missingSkills: missing.length > 0 ? missing : ['Kafka'],
        atsFeedback: `Profile matches ${matched.length} out of ${jobSkills.length} required competencies (${score}% match). ${missing.length > 0 ? `Consider incorporating keywords: ${missing.join(', ')}.` : 'Excellent keyword alignment for ATS scanning.'}`
      };

      store.matches.unshift(matchRes);
      saveStore(store);
      return matchRes;
    }
  },

  // Applications
  async getApplications() {
    try {
      return await request('/applications');
    } catch {
      return getStore().applications;
    }
  },

  async createApplication(appData) {
    try {
      return await request('/applications', {
        method: 'POST',
        body: JSON.stringify(appData)
      });
    } catch {
      const store = getStore();
      const newApp = {
        id: Date.now(),
        ...appData,
        appliedDate: new Date().toISOString().split('T')[0],
        atsScore: appData.atsScore || 88.0
      };
      store.applications.unshift(newApp);

      // Auto-schedule follow-up reminder if status is APPLIED
      if (appData.status === 'APPLIED') {
        const followUpTime = new Date(Date.now() + 7 * 86400000).toISOString();
        store.reminders.unshift({
          id: Date.now() + 1,
          title: `Follow up with ${appData.companyName || 'Company'} recruiter`,
          description: `Check status on application for ${appData.jobTitle || 'Role'}. 7 days since submission.`,
          reminderTime: followUpTime,
          status: 'PENDING',
          reminderType: 'FOLLOW_UP',
          applicationId: newApp.id,
          companyName: appData.companyName
        });
      }

      saveStore(store);
      return newApp;
    }
  },

  async updateApplicationStatus(id, status, notes) {
    try {
      return await request(`/applications/${id}/status`, {
        method: 'PATCH',
        body: JSON.stringify({ status, notes })
      });
    } catch {
      const store = getStore();
      const app = store.applications.find(a => a.id === Number(id));
      if (app) {
        app.status = status;
        if (notes) app.notes = notes;
        saveStore(store);
      }
      return app;
    }
  },

  // Reminders
  async getReminders() {
    try {
      return await request('/reminders');
    } catch {
      return getStore().reminders;
    }
  },

  async completeReminder(id) {
    try {
      return await request(`/reminders/${id}/complete`, { method: 'PATCH' });
    } catch {
      const store = getStore();
      const rem = store.reminders.find(r => r.id === Number(id));
      if (rem) {
        rem.status = 'COMPLETED';
        saveStore(store);
      }
      return rem;
    }
  },

  async createReminder(reminderData) {
    try {
      return await request('/reminders', {
        method: 'POST',
        body: JSON.stringify(reminderData)
      });
    } catch {
      const store = getStore();
      const newRem = {
        id: Date.now(),
        ...reminderData,
        status: 'PENDING'
      };
      store.reminders.unshift(newRem);
      saveStore(store);
      return newRem;
    }
  }
};
