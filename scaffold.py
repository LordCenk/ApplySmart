import os

# Define folders to create
dirs = [
    "docs/screenshots",
    "postman",
    "uploads/resumes",
    "uploads/job-descriptions",
    "uploads/profile-images",
    "logs",
    "scripts",
    "database/migrations",
    "frontend/public",
    "frontend/src/api",
    "frontend/src/assets",
    "frontend/src/components/common",
    "frontend/src/components/dashboard",
    "frontend/src/components/resume",
    "frontend/src/components/jobs",
    "frontend/src/components/analytics",
    "frontend/src/pages",
    "frontend/src/hooks",
    "frontend/src/context",
    "frontend/src/services",
    "frontend/src/utils",
    "frontend/src/routes",
    "backend/src/main/java/com/shashank/jobautomation/config",
    "backend/src/main/java/com/shashank/jobautomation/controller",
    "backend/src/main/java/com/shashank/jobautomation/service/auth",
    "backend/src/main/java/com/shashank/jobautomation/service/resume",
    "backend/src/main/java/com/shashank/jobautomation/service/jobs",
    "backend/src/main/java/com/shashank/jobautomation/service/parser",
    "backend/src/main/java/com/shashank/jobautomation/service/ocr",
    "backend/src/main/java/com/shashank/jobautomation/service/matching",
    "backend/src/main/java/com/shashank/jobautomation/service/ai",
    "backend/src/main/java/com/shashank/jobautomation/service/analytics",
    "backend/src/main/java/com/shashank/jobautomation/service/dashboard",
    "backend/src/main/java/com/shashank/jobautomation/service/email",
    "backend/src/main/java/com/shashank/jobautomation/service/notification",
    "backend/src/main/java/com/shashank/jobautomation/service/scheduler",
    "backend/src/main/java/com/shashank/jobautomation/repository",
    "backend/src/main/java/com/shashank/jobautomation/entity",
    "backend/src/main/java/com/shashank/jobautomation/dto/request",
    "backend/src/main/java/com/shashank/jobautomation/dto/response",
    "backend/src/main/java/com/shashank/jobautomation/mapper",
    "backend/src/main/java/com/shashank/jobautomation/exception",
    "backend/src/main/java/com/shashank/jobautomation/security",
    "backend/src/main/java/com/shashank/jobautomation/util",
    "backend/src/main/java/com/shashank/jobautomation/validator",
    "backend/src/main/java/com/shashank/jobautomation/scheduler",
    "backend/src/main/java/com/shashank/jobautomation/event",
    "backend/src/main/java/com/shashank/jobautomation/listener",
    "backend/src/main/java/com/shashank/jobautomation/constant",
    "backend/src/main/resources/templates/emails",
    "backend/src/main/resources/static",
    "backend/src/main/resources/prompts"
]

# Define files to create
files = [
    "README.md",
    "LICENSE",
    ".gitignore",
    "docker-compose.yml",
    "Dockerfile",
    "pom.xml",
    "mvnw",
    "mvnw.cmd",
    "docs/architecture.md",
    "docs/api-spec.md",
    "docs/database-design.md",
    "docs/workflow.md",
    "docs/setup.md",
    "postman/JobAutomation.postman_collection.json",
    "scripts/backup.sh",
    "scripts/backup.bat",
    "scripts/cleanup.sh",
    "scripts/cleanup.bat",
    "database/schema.sql",
    "database/seed.sql",
    "frontend/package.json",
    "frontend/vite.config.js",
    "frontend/src/pages/Login.jsx",
    "frontend/src/pages/Dashboard.jsx",
    "frontend/src/pages/ResumeUpload.jsx",
    "frontend/src/pages/JobUpload.jsx",
    "frontend/src/pages/Applications.jsx",
    "frontend/src/pages/Analytics.jsx",
    "frontend/src/pages/Settings.jsx",
    "frontend/src/App.jsx",
    "frontend/src/main.jsx",
    "backend/pom.xml",
    "backend/src/main/java/com/shashank/jobautomation/JobAutomationApplication.java",
    "backend/src/main/java/com/shashank/jobautomation/config/SecurityConfig.java",
    "backend/src/main/java/com/shashank/jobautomation/config/SwaggerConfig.java",
    "backend/src/main/java/com/shashank/jobautomation/config/MailConfig.java",
    "backend/src/main/java/com/shashank/jobautomation/config/QuartzConfig.java",
    "backend/src/main/java/com/shashank/jobautomation/config/AIConfig.java",
    "backend/src/main/java/com/shashank/jobautomation/controller/AuthController.java",
    "backend/src/main/java/com/shashank/jobautomation/controller/ResumeController.java",
    "backend/src/main/java/com/shashank/jobautomation/controller/JobController.java",
    "backend/src/main/java/com/shashank/jobautomation/controller/MatchController.java",
    "backend/src/main/java/com/shashank/jobautomation/controller/ApplicationController.java",
    "backend/src/main/java/com/shashank/jobautomation/controller/AnalyticsController.java",
    "backend/src/main/java/com/shashank/jobautomation/controller/DashboardController.java",
    "backend/src/main/java/com/shashank/jobautomation/repository/UserRepository.java",
    "backend/src/main/java/com/shashank/jobautomation/repository/ResumeRepository.java",
    "backend/src/main/java/com/shashank/jobautomation/repository/JobRepository.java",
    "backend/src/main/java/com/shashank/jobautomation/repository/MatchRepository.java",
    "backend/src/main/java/com/shashank/jobautomation/repository/ApplicationRepository.java",
    "backend/src/main/java/com/shashank/jobautomation/repository/SkillRepository.java",
    "backend/src/main/java/com/shashank/jobautomation/entity/User.java",
    "backend/src/main/java/com/shashank/jobautomation/entity/Resume.java",
    "backend/src/main/java/com/shashank/jobautomation/entity/JobDescription.java",
    "backend/src/main/java/com/shashank/jobautomation/entity/Skill.java",
    "backend/src/main/java/com/shashank/jobautomation/entity/MatchResult.java",
    "backend/src/main/java/com/shashank/jobautomation/entity/Application.java",
    "backend/src/main/java/com/shashank/jobautomation/entity/Reminder.java",
    "backend/src/main/resources/application.properties",
    "backend/src/main/resources/application-dev.properties",
    "backend/src/main/resources/application-prod.properties",
    "backend/src/main/resources/application-test.properties",
    "backend/src/main/resources/prompts/resume-analysis.txt",
    "backend/src/main/resources/prompts/jd-analysis.txt",
    "backend/src/main/resources/prompts/ats-improvement.txt",
    "backend/src/main/resources/prompts/resume-generation.txt"
]

base_dir = r"d:\ApplySmart"

for d in dirs:
    os.makedirs(os.path.join(base_dir, d), exist_ok=True)

for f in files:
    path = os.path.join(base_dir, f)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    if not os.path.exists(path):
        with open(path, "w", encoding="utf-8") as fp:
            if f.endswith(".java"):
                parts = f.replace("\\", "/").split("/")
                if "com/shashank/jobautomation" in f.replace("\\", "/"):
                    pkg_parts = parts[parts.index("com"): -1]
                    pkg = ".".join(pkg_parts)
                    class_name = parts[-1].replace(".java", "")
                    fp.write(f"package {pkg};\n\npublic class {class_name} {{\n}}\n")
            elif f.endswith(".jsx"):
                class_name = os.path.basename(f).replace(".jsx", "")
                fp.write(f"import React from 'react';\n\nexport default function {class_name}() {{\n  return <div>{class_name}</div>;\n}}\n")
            elif f.endswith(".json") and "package.json" in f:
                fp.write("{\n  \"name\": \"frontend\",\n  \"version\": \"1.0.0\",\n  \"private\": true\n}\n")
            elif f.endswith(".md"):
                title = os.path.basename(f).replace(".md", "").capitalize()
                fp.write(f"# {title}\n")

if __name__ == "__main__":
    print("Scaffolding complete.")
