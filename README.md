# Онлайн-центр інформаційної безпеки (Online Information Security Center)

A Spring Boot 3 backend for a volunteer information security training platform.

## Overview

This platform provides an online learning environment for volunteers to access educational content on information security. The system includes user registration with admin approval workflow, role-based access control, learning modules, checklists, and quizzes.

## Technology Stack

- **Java**: 17
- **Framework**: Spring Boot 3.2.1
- **Database**: PostgreSQL
- **Security**: Spring Security + JWT
- **Migration**: Flyway
- **Build Tool**: Maven

## Business Rules

1. **User Registration**: New users register with `PENDING` status (limited access)
2. **Admin Review**: Admins can approve, reject, or block user accounts
3. **Access Levels**:
   - **PUBLIC**: Landing/info endpoints (no auth required)
   - **PENDING USER**: Can view introductory modules only + "awaiting approval" message
   - **APPROVED VOLUNTEER**: Can access all learning modules, checklists, quizzes
   - **ADMIN**: Can manage users and view audit logs
   - **BLOCKED**: Cannot access any protected resources

## Prerequisites

- Java 17 or higher
- Maven 3.6+
- PostgreSQL 12+

## Environment Variables

Create a `.env` file or set the following environment variables:

```bash
# Database Configuration
DATABASE_URL=jdbc:postgresql://localhost:5432/center_security
DATABASE_USERNAME=postgres
DATABASE_PASSWORD=postgres

# JWT Configuration
JWT_SECRET=CHANGE_THIS_IN_PRODUCTION_USE_STRONG_SECRET_AT_LEAST_256_BITS
JWT_EXPIRATION=86400000

# Server Configuration
SERVER_PORT=8080

# Logging
LOG_LEVEL=INFO
SECURITY_LOG_LEVEL=INFO
```

## Database Setup

1. Create a PostgreSQL database:

```bash
psql -U postgres
CREATE DATABASE center_security;
\q
```

2. The application will automatically run Flyway migrations on startup to create all necessary tables.

## Running the Application

### Using Maven

```bash
# Clean and build
mvn clean install

# Run the application
mvn spring-boot:run
```

### Using Java

```bash
# Build the JAR
mvn clean package

# Run the JAR
java -jar target/center-security-1.0.0.jar
```

The application will start on `http://localhost:8080` (or the port specified in `SERVER_PORT`).

## Default Admin Account

On first startup, a development admin account is automatically created:

- **Email**: `admin@local`
- **Password**: `Admin123!`

**⚠️ WARNING**: This is for development only. Change these credentials in production!

## API Endpoints

### Authentication Endpoints

#### Register a New User
```http
POST /api/auth/register
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "SecurePass123",
  "fullName": "John Doe"
}

Response: 201 Created
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "type": "Bearer",
  "user": {
    "id": "uuid",
    "email": "user@example.com",
    "fullName": "John Doe",
    "role": "USER",
    "volunteerStatus": "PENDING",
    "createdAt": "2024-01-01T10:00:00",
    "updatedAt": "2024-01-01T10:00:00"
  }
}
```

#### Login
```http
POST /api/auth/login
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "SecurePass123"
}

Response: 200 OK
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "type": "Bearer",
  "user": { ... }
}
```

#### Get Current User Profile
```http
GET /api/auth/me
Authorization: Bearer {token}

Response: 200 OK
{
  "id": "uuid",
  "email": "user@example.com",
  "fullName": "John Doe",
  "role": "USER",
  "volunteerStatus": "PENDING",
  "createdAt": "2024-01-01T10:00:00",
  "updatedAt": "2024-01-01T10:00:00"
}
```

### Admin Endpoints

#### Get Users (with optional status filter)
```http
GET /api/admin/users?status=PENDING
Authorization: Bearer {admin-token}

Response: 200 OK
[
  {
    "id": "uuid",
    "email": "user@example.com",
    "fullName": "John Doe",
    "role": "USER",
    "volunteerStatus": "PENDING",
    "createdAt": "2024-01-01T10:00:00",
    "updatedAt": "2024-01-01T10:00:00"
  }
]
```

#### Get User by ID
```http
GET /api/admin/users/{userId}
Authorization: Bearer {admin-token}

Response: 200 OK
{ ... user details ... }
```

#### Review User Account
```http
POST /api/admin/users/{userId}/review
Authorization: Bearer {admin-token}
Content-Type: application/json

{
  "action": "APPROVE",
  "note": "Verified credentials"
}

Response: 200 OK
{
  "id": "uuid",
  "email": "user@example.com",
  "fullName": "John Doe",
  "role": "USER",
  "volunteerStatus": "APPROVED",
  ...
}
```

**Valid actions**: `APPROVE`, `REJECT`, `BLOCK`, `UNBLOCK`

### Content Endpoints

#### Get Learning Modules
```http
GET /api/modules
Authorization: Bearer {token}

Response: 200 OK
[
  {
    "id": "uuid",
    "title": "Вступ до інформаційної безпеки",
    "shortDescription": "Основні поняття...",
    "content": "# Markdown content...",
    "accessLevel": "INTRO_ONLY",
    "createdAt": "2024-01-01T10:00:00"
  }
]
```

**Access**: PENDING users see only `INTRO_ONLY` modules, APPROVED users see all.

#### Get Module by ID
```http
GET /api/modules/{moduleId}
Authorization: Bearer {token}

Response: 200 OK
{ ... module details ... }
```

#### Get Checklists
```http
GET /api/checklists
Authorization: Bearer {token}

Response: 200 OK
[
  {
    "id": "uuid",
    "title": "Чек-лист базової безпеки",
    "items": [
      "Використовуйте складні паролі",
      "Увімкніть двофакторну автентифікацію",
      ...
    ],
    "createdAt": "2024-01-01T10:00:00"
  }
]
```

**Access**: APPROVED volunteers only.

#### Get Quizzes
```http
GET /api/quizzes
Authorization: Bearer {token}

Response: 200 OK
[
  {
    "id": "uuid",
    "title": "Базові знання з інформаційної безпеки",
    "questionCount": 3,
    "createdAt": "2024-01-01T10:00:00"
  }
]
```

**Access**: APPROVED volunteers only.

#### Get Quiz Details
```http
GET /api/quizzes/{quizId}
Authorization: Bearer {token}

Response: 200 OK
{
  "id": "uuid",
  "title": "Базові знання...",
  "questions": [
    {
      "question": "Що таке фішинг?",
      "options": [
        "Спосіб ловлі риби",
        "Метод шахрайства...",
        ...
      ]
    }
  ],
  "createdAt": "2024-01-01T10:00:00"
}
```

**Note**: Correct answers are not included in the response.

**Access**: APPROVED volunteers only.

#### Submit Quiz
```http
POST /api/quizzes/{quizId}/submit
Authorization: Bearer {token}
Content-Type: application/json

{
  "answers": [1, 1, 2]
}

Response: 200 OK
{
  "id": "uuid",
  "quizId": "uuid",
  "quizTitle": "Базові знання...",
  "answers": [1, 1, 2],
  "score": 100.0,
  "submittedAt": "2024-01-01T10:30:00"
}
```

**Access**: APPROVED volunteers only.

## Error Responses

The API returns consistent error responses:

```json
{
  "timestamp": "2024-01-01T10:00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Email already exists",
  "path": "/api/auth/register"
}
```

For validation errors:

```json
{
  "timestamp": "2024-01-01T10:00:00",
  "status": 400,
  "error": "Validation Failed",
  "message": "Invalid input data",
  "path": "/api/auth/register",
  "validationErrors": {
    "email": "Email must be valid",
    "password": "Password must be at least 6 characters"
  }
}
```

## Security

- All passwords are hashed using BCrypt
- JWT tokens are used for authentication
- Access control is enforced at the endpoint level
- BLOCKED users are rejected at the JWT filter level
- CORS is disabled by default (configure as needed for production)

## Database Schema

The application uses PostgreSQL with the following main tables:

- `app_users` - User accounts
- `learning_modules` - Educational content
- `checklists` - Security checklists
- `quizzes` - Quiz questions and answers
- `quiz_submissions` - User quiz attempts
- `admin_review_logs` - Audit log of admin actions

All tables use UUID primary keys and include timestamps.

## Development

### Project Structure

```
src/main/java/ua/security/center/
├── config/              # Configuration and data seeding
├── controller/          # REST controllers
├── domain/
│   ├── entity/         # JPA entities
│   └── enums/          # Enum types
├── dto/
│   ├── request/        # Request DTOs
│   └── response/       # Response DTOs
├── error/              # Global exception handler
├── repository/         # Spring Data JPA repositories
├── security/           # Security configuration and JWT
└── service/            # Business logic layer
```

### Adding New Endpoints

1. Create request/response DTOs in `dto/` package
2. Add business logic in `service/` package
3. Create REST controller in `controller/` package
4. Add appropriate security rules in `SecurityConfig.java`

## Production Considerations

1. **Change Default Admin Password**: Update or delete the default admin account
2. **Use Strong JWT Secret**: Generate a secure random secret (at least 256 bits)
3. **Configure CORS**: Set appropriate CORS policies for your frontend
4. **HTTPS**: Always use HTTPS in production
5. **Database**: Use connection pooling and secure credentials
6. **Logging**: Configure appropriate log levels and monitoring
7. **Rate Limiting**: Consider adding rate limiting for API endpoints

## License

This project is developed for volunteer use in information security training.

## Support

For issues or questions, please contact the development team.
#   d i p l o m  
 