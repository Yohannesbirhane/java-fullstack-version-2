# Job Portal Backend API

A comprehensive REST API backend for a modern job portal application built with Spring Boot, providing job posting, application management, user authentication, and payment processing capabilities.

## 🏗️ Architecture Overview

### Technology Stack
- **Framework**: Spring Boot 3.2.4
- **Language**: Java 17
- **Database**: PostgreSQL
- **Security**: JWT Authentication with Spring Security
- **Documentation**: OpenAPI/Swagger 3.0
- **Build Tool**: Maven
- **ORM**: JPA/Hibernate

### Core Components

#### 🔐 Authentication & Authorization
- JWT-based authentication system
- Role-based access control (ADMIN, EMPLOYER, JOB_SEEKER)
- Password reset with OTP verification
- Secure API endpoints with Bearer token validation

#### 👥 User Management
- Multi-role user system supporting job seekers, employers, and administrators
- User registration and profile management
- Company information management for employers
- User approval workflow for employers

#### 💼 Job Management
- CRUD operations for job postings
- Advanced job search and filtering
- Job application management
- Job alert system for job seekers

#### 📄 CV Management
- CV upload and storage (PDF format)
- CV template management
- File validation and size limits (10MB max)

#### 💳 Payment Integration
- Chapa payment gateway integration
- Subscription management
- Payment status tracking
- Webhook handling for payment confirmations

#### 📧 Communication
- Email notifications for various events
- Password reset emails
- Application status updates

## 📁 Project Structure

```
src/main/java/com/jobportal/backend/
├── config/                 # Configuration classes
│   ├── CorsConfig.java     # CORS configuration
│   ├── DataInitializer.java# Database initialization
│   ├── SecurityConfig.java # Spring Security setup
│   ├── WebClientConfig.java# HTTP client configuration
│   └── WebMvcConfig.java   # Web MVC configuration
├── controller/             # REST API controllers
│   ├── AuthController.java # Authentication endpoints
│   ├── JobController.java  # Job management
│   ├── UserController.java # User management
│   └── ...
├── dto/                    # Data Transfer Objects
│   ├── request/           # Request DTOs
│   └── response/          # Response DTOs
├── entity/                # JPA Entities
│   ├── User.java          # User entity
│   ├── Job.java           # Job posting entity
│   ├── JobApplication.java# Job application entity
│   └── ...
├── enums/                 # Enumeration classes
│   ├── UserRole.java      # User roles
│   ├── JobType.java       # Job types
│   └── ...
├── exception/             # Exception handling
│   └── GlobalExceptionHandler.java
├── repository/            # Data access layer
├── security/              # Security utilities
└── service/               # Business logic layer
```

## 🚀 Getting Started

### Prerequisites
- **Java**: JDK 17 or higher
- **Maven**: 3.6+ for dependency management
- **PostgreSQL**: 12+ database server
- **Git**: For version control

### Installation

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd job-portal-backend
   ```

2. **Database Setup**
   ```sql
   CREATE DATABASE job_portal_db;
   ```

3. **Configure Environment**
   Update `src/main/resources/application.yml`:
   ```yaml
   spring:
     datasource:
       url: jdbc:postgresql://localhost:5432/job_portal_db
       username: your_postgres_username
       password: your_postgres_password
   ```

4. **Install Dependencies**
   ```bash
   mvn clean install
   ```

5. **Run the Application**
   ```bash
   mvn spring-boot:run
   ```

The API will be available at `http://localhost:8000`

## 📚 API Documentation

### Authentication Endpoints

#### POST `/api/auth/register`
Register a new user account.
```json
{
  "firstName": "John",
  "lastName": "Doe",
  "email": "john.doe@example.com",
  "password": "password123",
  "role": "JOB_SEEKER"
}
```

#### POST `/api/auth/login`
Authenticate user and receive JWT token.
```json
{
  "email": "john.doe@example.com",
  "password": "password123"
}
```

#### POST `/api/auth/forgot-password`
Initiate password reset process.
```json
{
  "email": "john.doe@example.com"
}
```

### Job Management Endpoints

#### GET `/api/jobs`
Retrieve paginated list of jobs with optional filters.
- Query parameters: `page`, `size`, `location`, `jobType`, `experienceLevel`

#### POST `/api/jobs`
Create a new job posting (Employer/Admin only).
```json
{
  "title": "Senior Software Engineer",
  "description": "Join our team...",
  "location": "Addis Ababa",
  "jobType": "FULL_TIME",
  "salaryMin": 50000,
  "salaryMax": 80000,
  "experienceLevel": "Senior",
  "requiredSkills": "Java, Spring Boot, React"
}
```

#### GET `/api/jobs/{id}`
Get detailed job information.

#### PUT `/api/jobs/{id}`
Update job posting (Employer/Admin only).

#### DELETE `/api/jobs/{id}`
Delete job posting (Employer/Admin only).

### Application Management

#### POST `/api/applications`
Submit job application.
```json
{
  "jobId": 1,
  "coverLetter": "I am interested in this position...",
  "cvId": 1
}
```

#### GET `/api/applications/my-applications`
Get user's job applications (Job Seeker).

#### GET `/api/applications/job/{jobId}`
Get applications for a specific job (Employer).

### User Management

#### GET `/api/users/profile`
Get current user profile.

#### PUT `/api/users/profile`
Update user profile.

#### GET `/api/admin/users`
Get all users (Admin only).

#### PUT `/api/admin/users/{id}/approve`
Approve employer account (Admin only).

### CV Management

#### POST `/api/cvs/upload`
Upload CV file (PDF format, max 10MB).

#### GET `/api/cvs/my-cvs`
Get user's uploaded CVs.

#### GET `/api/cvs/{id}/download`
Download CV file.

### Payment Integration

#### POST `/api/payments/initialize`
Initialize payment for subscription.
```json
{
  "subscriptionType": "PREMIUM",
  "amount": 29.99
}
```

#### GET `/api/payments/verify/{tx_ref}`
Verify payment status.

## 🔧 Configuration

### Application Properties

Key configuration options in `application.yml`:

```yaml
server:
  port: 8000

spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/job_portal_db
    username: postgres
    password: your_password

  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true

  servlet:
    multipart:
      max-file-size: 10MB
      max-request-size: 10MB

jwt:
  secret: your-jwt-secret-key
  expiration: 86400000  # 24 hours in milliseconds
```

### Environment Variables

For production deployment, consider using environment variables:

```bash
export SPRING_DATASOURCE_URL=jdbc:postgresql://prod-host:5432/job_portal_db
export SPRING_DATASOURCE_USERNAME=prod_user
export SPRING_DATASOURCE_PASSWORD=prod_password
export JWT_SECRET=your-production-jwt-secret
export CHAPA_SECRET_KEY=your-chapa-secret-key
```

## 🛡️ Security Implementation

### JWT Token Flow
1. User authenticates via `/api/auth/login`
2. Server validates credentials and generates JWT token
3. Client includes token in Authorization header: `Bearer <token>`
4. Server validates token on each request
5. Token expires after 24 hours

### Role-Based Access Control
- **ADMIN**: Full system access, user management, payment oversight
- **EMPLOYER**: Job posting, application management, profile management
- **JOB_SEEKER**: Job search, application submission, profile management

### Security Features
- Password encryption using BCrypt
- CORS configuration for frontend integration
- Input validation using Bean Validation
- SQL injection prevention through JPA
- XSS protection through proper encoding

## 🗄️ Database Schema

### Core Tables

#### users
```sql
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    phone VARCHAR(20),
    address VARCHAR(500),
    city VARCHAR(100),
    country VARCHAR(100),
    bio VARCHAR(1000),
    profile_picture VARCHAR(255),
    company_name VARCHAR(100),
    company_description VARCHAR(1000),
    company_website VARCHAR(255),
    company_industry VARCHAR(100),
    is_approved BOOLEAN,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP
);
```

#### jobs
```sql
CREATE TABLE jobs (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    description VARCHAR(4000) NOT NULL,
    location VARCHAR(100) NOT NULL,
    job_type VARCHAR(20) NOT NULL,
    salary_min DECIMAL(10,2),
    salary_max DECIMAL(10,2),
    salary_currency VARCHAR(50),
    experience_level VARCHAR(100),
    required_skills VARCHAR(200),
    preferred_skills VARCHAR(200),
    benefits VARCHAR(1000),
    application_deadline DATE,
    is_active BOOLEAN DEFAULT TRUE,
    is_remote BOOLEAN,
    vacancies INTEGER,
    employer_id BIGINT NOT NULL REFERENCES users(id),
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP
);
```

#### job_applications
```sql
CREATE TABLE job_applications (
    id BIGSERIAL PRIMARY KEY,
    cover_letter TEXT,
    application_status VARCHAR(20) DEFAULT 'PENDING',
    applied_at TIMESTAMP NOT NULL,
    job_id BIGINT NOT NULL REFERENCES jobs(id),
    job_seeker_id BIGINT NOT NULL REFERENCES users(id),
    cv_id BIGINT REFERENCES cvs(id)
);
```

## 📊 API Response Format

### Success Response
```json
{
  "success": true,
  "message": "Operation completed successfully",
  "data": { ... },
  "timestamp": "2024-12-24T10:00:00Z"
}
```

### Error Response
```json
{
  "success": false,
  "message": "Validation failed",
  "errors": [
    {
      "field": "email",
      "message": "Email is required"
    }
  ],
  "timestamp": "2024-12-24T10:00:00Z"
}
```

## 🧪 Testing

### Unit Tests
```bash
mvn test
```

### Integration Tests
```bash
mvn verify
```

### Test Coverage
```bash
mvn jacoco:report
```

## 🚀 Deployment

### Docker Deployment
```dockerfile
FROM openjdk:17-jdk-slim
COPY target/job-portal-backend-1.0.0.jar app.jar
EXPOSE 8000
ENTRYPOINT ["java","-jar","/app.jar"]
```

### Production Checklist
- [ ] Update JWT secret key
- [ ] Configure production database
- [ ] Set up email service configuration
- [ ] Configure payment gateway credentials
- [ ] Enable HTTPS/SSL
- [ ] Set up monitoring and logging
- [ ] Configure CORS for production domain
- [ ] Set up database backups
- [ ] Configure rate limiting
- [ ] Set up health checks

## 🔍 Monitoring & Logging

### Health Check Endpoint
```
GET /actuator/health
```

### Application Metrics
```
GET /actuator/metrics
```

### Log Configuration
```yaml
logging:
  level:
    com.jobportal.backend: DEBUG
    org.springframework.security: DEBUG
  pattern:
    console: "%d{HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n"
```

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

### Code Standards
- Follow Java naming conventions
- Use Lombok for boilerplate code reduction
- Maintain test coverage above 80%
- Use meaningful commit messages
- Document public APIs with OpenAPI annotations

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 📞 Support

For support, email support@jobportal.com or join our Slack channel.

## 🗺️ Roadmap

- [ ] Mobile API optimization
- [ ] Advanced search with Elasticsearch
- [ ] Real-time notifications with WebSocket
- [ ] Multi-language support (i18n)
- [ ] Advanced analytics dashboard
- [ ] Integration with external job boards
- [ ] AI-powered job matching
- [ ] Video interview integration

---

**Built with ❤️ using Spring Boot**
