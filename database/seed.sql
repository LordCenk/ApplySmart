-- ===================================================================
-- ApplySmart Seed Data: Core Skills Taxonomy & Initial Seed
-- ===================================================================

-- 1. Programming Languages
INSERT INTO skills (name, category, description) VALUES
('Java', 'PROGRAMMING_LANGUAGE', 'Core Java, Collections, Multithreading, Streams API'),
('Python', 'PROGRAMMING_LANGUAGE', 'Python 3, scripting, data structures, backend frameworks'),
('JavaScript', 'PROGRAMMING_LANGUAGE', 'ES6+, asynchronous programming, closures, DOM manipulation'),
('TypeScript', 'PROGRAMMING_LANGUAGE', 'Typed superset of JavaScript, interfaces, generics'),
('Go', 'PROGRAMMING_LANGUAGE', 'Golang, goroutines, concurrency, microservices'),
('C++', 'PROGRAMMING_LANGUAGE', 'Modern C++, memory management, algorithms'),
('SQL', 'PROGRAMMING_LANGUAGE', 'Relational database queries, joins, indexes, stored procedures');

-- 2. Frameworks & Libraries
INSERT INTO skills (name, category, description) VALUES
('Spring Boot', 'FRAMEWORK', 'Spring Boot 3, Spring MVC, Spring Data JPA, Spring Security'),
('Spring Security', 'FRAMEWORK', 'Authentication, authorization, JWT, OAuth2'),
('React', 'FRAMEWORK', 'React 18+, hooks, state management, Virtual DOM'),
('Node.js', 'FRAMEWORK', 'Node runtime, event loop, asynchronous IO'),
('Express.js', 'FRAMEWORK', 'REST API routing and middleware for Node'),
('Next.js', 'FRAMEWORK', 'React framework with SSR, SSG, and API routes'),
('Django', 'FRAMEWORK', 'High-level Python web framework, ORM, admin site');

-- 3. Databases & Storage
INSERT INTO skills (name, category, description) VALUES
('PostgreSQL', 'DATABASE', 'Advanced open-source relational database, JSONB, indexing'),
('MySQL', 'DATABASE', 'Popular open-source relational database management system'),
('MongoDB', 'DATABASE', 'NoSQL document database, aggregation pipelines'),
('Redis', 'DATABASE', 'In-memory data structure store, caching, pub/sub'),
('Elasticsearch', 'DATABASE', 'Distributed search and analytics engine');

-- 4. Cloud, Containers & DevOps
INSERT INTO skills (name, category, description) VALUES
('Docker', 'CLOUD_DEVOPS', 'Containerization, Dockerfile, multi-stage builds, compose'),
('Kubernetes', 'CLOUD_DEVOPS', 'Container orchestration, deployments, pods, services, ingress'),
('AWS', 'CLOUD_DEVOPS', 'Amazon Web Services: EC2, S3, RDS, Lambda, IAM'),
('CI/CD', 'CLOUD_DEVOPS', 'Continuous Integration & Continuous Deployment pipelines'),
('Git', 'TOOL', 'Version control system, branching, rebasing, pull requests'),
('Linux', 'CLOUD_DEVOPS', 'Linux CLI, shell scripting, process management, permissions');

-- 5. Soft Skills & Methodologies
INSERT INTO skills (name, category, description) VALUES
('Agile / Scrum', 'METHODOLOGY', 'Sprint planning, retrospectives, standups, Jira/Confluence'),
('Problem Solving', 'SOFT_SKILL', 'Analytical thinking, troubleshooting, debugging complex systems'),
('System Design', 'METHODOLOGY', 'Distributed systems architecture, scalability, load balancing'),
('Team Collaboration', 'SOFT_SKILL', 'Cross-functional teamwork, code reviews, technical mentorship');
