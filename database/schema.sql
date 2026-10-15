-- ===================================================================
-- ApplySmart Database Schema (PostgreSQL / ANSI SQL Compatible)
-- ===================================================================

DROP TABLE IF EXISTS reminders CASCADE;
DROP TABLE IF EXISTS applications CASCADE;
DROP TABLE IF EXISTS match_results CASCADE;
DROP TABLE IF EXISTS job_skills CASCADE;
DROP TABLE IF EXISTS job_descriptions CASCADE;
DROP TABLE IF EXISTS resume_skills CASCADE;
DROP TABLE IF EXISTS resumes CASCADE;
DROP TABLE IF EXISTS skills CASCADE;
DROP TABLE IF EXISTS users CASCADE;

-- -------------------------------------------------------------------
-- 1. Users Table
-- -------------------------------------------------------------------
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    phone_number VARCHAR(30),
    profile_image_url VARCHAR(500),
    role VARCHAR(20) NOT NULL DEFAULT 'ROLE_USER',
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_users_email ON users(email);

-- -------------------------------------------------------------------
-- 2. Skills Taxonomy Table
-- -------------------------------------------------------------------
CREATE TABLE skills (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    category VARCHAR(30) NOT NULL DEFAULT 'OTHER',
    description VARCHAR(500)
);

CREATE INDEX idx_skills_name ON skills(name);

-- -------------------------------------------------------------------
-- 3. Resumes Table
-- -------------------------------------------------------------------
CREATE TABLE resumes (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    title VARCHAR(150) NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    file_path VARCHAR(500) NOT NULL,
    file_type VARCHAR(50),
    file_size BIGINT,
    parsed_content TEXT,
    summary TEXT,
    years_of_experience NUMERIC(4, 1),
    is_primary BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_resumes_user_id ON resumes(user_id);

-- -------------------------------------------------------------------
-- 4. Resume <-> Skill Join Table
-- -------------------------------------------------------------------
CREATE TABLE resume_skills (
    resume_id BIGINT NOT NULL REFERENCES resumes(id) ON DELETE CASCADE,
    skill_id BIGINT NOT NULL REFERENCES skills(id) ON DELETE CASCADE,
    PRIMARY KEY (resume_id, skill_id)
);

-- -------------------------------------------------------------------
-- 5. Job Descriptions Table
-- -------------------------------------------------------------------
CREATE TABLE job_descriptions (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    job_title VARCHAR(150) NOT NULL,
    company_name VARCHAR(150) NOT NULL,
    location VARCHAR(150),
    job_type VARCHAR(30) DEFAULT 'FULL_TIME',
    job_url VARCHAR(1000),
    raw_content TEXT NOT NULL,
    parsed_requirements TEXT,
    min_salary NUMERIC(12, 2),
    max_salary NUMERIC(12, 2),
    currency VARCHAR(10) DEFAULT 'USD',
    experience_required_years INT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_job_desc_user_id ON job_descriptions(user_id);
CREATE INDEX idx_job_desc_company ON job_descriptions(company_name);
CREATE INDEX idx_job_desc_title ON job_descriptions(job_title);

-- -------------------------------------------------------------------
-- 6. Job <-> Skill Join Table
-- -------------------------------------------------------------------
CREATE TABLE job_skills (
    job_id BIGINT NOT NULL REFERENCES job_descriptions(id) ON DELETE CASCADE,
    skill_id BIGINT NOT NULL REFERENCES skills(id) ON DELETE CASCADE,
    PRIMARY KEY (job_id, skill_id)
);

-- -------------------------------------------------------------------
-- 7. Match Results (ATS Compatibility & Suggestions)
-- -------------------------------------------------------------------
CREATE TABLE match_results (
    id BIGSERIAL PRIMARY KEY,
    resume_id BIGINT NOT NULL REFERENCES resumes(id) ON DELETE CASCADE,
    job_description_id BIGINT NOT NULL REFERENCES job_descriptions(id) ON DELETE CASCADE,
    match_score NUMERIC(5, 2) NOT NULL,
    match_level VARCHAR(20) NOT NULL,
    matching_skills TEXT,
    missing_skills TEXT,
    ats_feedback TEXT,
    tailored_summary TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_match_resume_id ON match_results(resume_id);
CREATE INDEX idx_match_job_id ON match_results(job_description_id);

-- -------------------------------------------------------------------
-- 8. Applications (Pipeline Tracker)
-- -------------------------------------------------------------------
CREATE TABLE applications (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    job_description_id BIGINT REFERENCES job_descriptions(id) ON DELETE SET NULL,
    resume_id BIGINT REFERENCES resumes(id) ON DELETE SET NULL,
    company_name VARCHAR(150) NOT NULL,
    job_title VARCHAR(150) NOT NULL,
    job_url VARCHAR(1000),
    location VARCHAR(150),
    salary VARCHAR(100),
    status VARCHAR(30) NOT NULL DEFAULT 'SAVED',
    applied_date DATE,
    last_contact_date DATE,
    contact_person_name VARCHAR(100),
    contact_email VARCHAR(120),
    notes TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_apps_user_id ON applications(user_id);
CREATE INDEX idx_apps_status ON applications(status);
CREATE INDEX idx_apps_company ON applications(company_name);

-- -------------------------------------------------------------------
-- 9. Reminders (Quartz / Automated Alerts)
-- -------------------------------------------------------------------
CREATE TABLE reminders (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    application_id BIGINT REFERENCES applications(id) ON DELETE CASCADE,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    reminder_type VARCHAR(30) NOT NULL DEFAULT 'FOLLOW_UP',
    reminder_time TIMESTAMP NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    quartz_job_id VARCHAR(100),
    is_email_sent BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_reminders_user_id ON reminders(user_id);
CREATE INDEX idx_reminders_status ON reminders(status);
CREATE INDEX idx_reminders_time ON reminders(reminder_time);
