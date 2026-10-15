# ===================================================================
# ApplySmart - Multi-Stage Backend Dockerfile
# ===================================================================

# Stage 1: Build JAR with Maven & Eclipse Temurin JDK 17
FROM maven:3.9-eclipse-temurin-17 AS builder
WORKDIR /app

# Copy root and backend POMs for dependency caching
COPY pom.xml .
COPY backend/pom.xml backend/
RUN mvn dependency:go-offline -B -f backend/pom.xml

# Copy backend source and compile package
COPY backend/src backend/src
RUN mvn clean package -DskipTests -f backend/pom.xml

# Stage 2: Runtime Image with Eclipse Temurin JRE 17
FROM eclipse-temurin:17-jre-jammy
WORKDIR /app

# Install Tesseract OCR engine for document processing
RUN apt-get update && \
    apt-get install -y --no-install-recommends tesseract-ocr tesseract-ocr-eng && \
    rm -rf /var/lib/apt/lists/*

# Pre-create runtime directories
RUN mkdir -p uploads/resumes uploads/job-descriptions uploads/profile-images logs

# Copy executable jar from builder stage
COPY --from=builder /app/backend/target/applysmart-backend-*.jar app.jar

# Configuration defaults
ENV SPRING_PROFILES_ACTIVE=dev
ENV SERVER_PORT=8080

EXPOSE 8080

ENTRYPOINT ["java", "-Djava.security.egd=file:/dev/./urandom", "-jar", "app.jar"]
