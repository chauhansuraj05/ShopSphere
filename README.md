# ShopSphere – Authentication Microservice

A Spring Boot-based authentication microservice for the ShopSphere e-commerce application. It provides user registration, login, JWT-based authentication, refresh-token rotation, token reuse detection, logout, and password management.

## Features

- User registration and login
- Secure password hashing using BCrypt
- JWT-based authentication
- Stateless Spring Security configuration
- Access-token generation and validation
- Refresh-token generation and rotation
- SHA-256 hashing of stored refresh tokens
- Refresh-token reuse detection
- Token-family revocation
- User logout
- Password change
- Current-user profile endpoint
- PostgreSQL database integration
- Integration testing

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Backend programming language |
| Spring Boot 4.1.1 | Application framework |
| Spring Security | Authentication and authorization |
| Spring Data JPA | Database operations |
| Hibernate | ORM |
| PostgreSQL | Relational database |
| JWT | Access-token authentication |
| BCrypt | Password hashing |
| SHA-256 | Refresh-token hashing |
| Maven | Dependency and build management |
| Lombok | Reduces boilerplate code |
| Postman | API testing |
| Git and GitHub | Version control |

## Architecture

The application follows a layered architecture.

```text
Client / Postman
       |
       v
AuthController
       |
       v
Service Layer
       |
       +----------------------+
       |                      |
       v                      v
AuthServiceImpl          UserServiceImpl
       |                      |
       v                      v
JwtService             UserRepository
RefreshTokenService          |
       |                      |
       v                      v
RefreshTokenRepository   PostgreSQL
       |
       v
PostgreSQL
```

### Package Structure

```text
com.shopsphere.auth
|
+-- config
|   +-- SecurityConfig.java
|
+-- controller
|   +-- AuthController.java
|
+-- dto
|   +-- ChangePasswordRequest.java
|   +-- LoginRequest.java
|   +-- LoginResponse.java
|   +-- RefreshTokenRequest.java
|   +-- RefreshTokenResponse.java
|   +-- RegisterRequest.java
|   +-- UserResponse.java
|
+-- entity
|   +-- User.java
|   +-- RefreshToken.java
|
+-- exception
|   +-- DuplicateEmailException.java
|   +-- GlobalExceptionHandler.java
|   +-- RefreshTokenException.java
|
+-- repository
|   +-- UserRepository.java
|   +-- RefreshTokenRepository.java
|
+-- service
|   +-- AuthService.java
|   +-- AuthServiceImpl.java
|   +-- CustomUserDetailsService.java
|   +-- JwtAuthenticationFilter.java
|   +-- JwtService.java
|   +-- RefreshTokenFamilyService.java
|   +-- RefreshTokenService.java
|   +-- UserService.java
|   +-- UserServiceImpl.java
|
+-- ShopsphereAuthServiceApplication.java
```

## Authentication Flow

### 1. User Registration

The user submits their name, email, and password.

The application validates the request, encodes the password using BCrypt, and stores the user in PostgreSQL.

### 2. User Login

The user submits their email and password.

Spring Security authenticates the credentials. If authentication succeeds, the application generates:

- Access token (JWT)
- Refresh token

The response contains both tokens and the token type.

### 3. Access Token Validation

The client sends the access token in the Authorization header:

```http
Authorization: Bearer <access-token>
```

The custom JWT authentication filter validates the token and establishes the authenticated security context.

### 4. Refresh Token Rotation

When the access token needs refreshing, the client submits its refresh token.

The application:

1. Hashes the submitted token using SHA-256.
2. Finds and validates the stored token.
3. Revokes the old refresh token.
4. Generates a new access token.
5. Generates a new refresh token using the same token-family ID.

### 5. Refresh Token Reuse Detection

If an already-revoked refresh token is submitted again, the application detects the reuse attempt and revokes all tokens belonging to that token family.

This helps protect against refresh-token replay and theft.

### 6. Logout

The logout endpoint revokes the submitted refresh token.

## JWT and Token Configuration

| Token | Configured lifetime |
|---|---|
| Access token | 24 hours |
| Refresh token | 7 days |

The access token is signed using an HMAC key.

Refresh tokens are generated using `SecureRandom`. Only their SHA-256 hashes are stored in PostgreSQL.

## Database Design

The application uses two main entities.

### Users

| Column | Description |
|---|---|
| id | Primary key |
| name | User name |
| email | Unique email address |
| password | BCrypt-encoded password |
| role | User role |

### Refresh Tokens

| Column | Description |
|---|---|
| id | Primary key |
| tokenHash | SHA-256 hash of the refresh token |
| familyId | UUID identifying the token family |
| user_id | Foreign key referencing users |
| expiryDate | Token expiration timestamp |
| revoked | Token revocation status |
| createdAt | Token creation timestamp |

Relationship: One user can have multiple refresh-token records.

## API Documentation

Base URL:

```text
http://localhost:8081
```

### 1. Register User

**POST** `/auth/register`

Request:

```json
{
  "name": "Test User",
  "email": "test@example.com",
  "password": "Test123"
}
```

Response structure:

```json
{
  "id": 1,
  "name": "Test User",
  "email": "test@example.com",
  "role": "USER"
}
```

Registration validation requires a name, a valid email, and a password of at least 6 characters.

### 2. Login

**POST** `/auth/login`

Request:

```json
{
  "email": "test@example.com",
  "password": "Test123"
}
```

Response structure:

```json
{
  "accessToken": "<access-token>",
  "refreshToken": "<refresh-token>",
  "tokenType": "Bearer"
}
```

### 3. Refresh Access Token

**POST** `/auth/refresh`

Request:

```json
{
  "refreshToken": "<refresh-token>"
}
```

Response structure:

```json
{
  "accessToken": "<new-access-token>",
  "refreshToken": "<new-refresh-token>",
  "tokenType": "Bearer"
}
```

The old refresh token is revoked after successful rotation.

### 4. Logout

**POST** `/auth/logout`

Request:

```json
{
  "refreshToken": "<refresh-token>"
}
```

Successful response:

```text
Logged out successfully
```

### 5. Get Profile

**GET** `/auth/profile`

Authorization:

```http
Authorization: Bearer <access-token>
```

Successful response:

```text
Welcome to ShopSphere, test@example.com
```

### 6. Get Current User

**GET** `/auth/me`

Authorization:

```http
Authorization: Bearer <access-token>
```

Response structure:

```json
{
  "id": 1,
  "name": "Test User",
  "email": "test@example.com",
  "role": "USER"
}
```

### 7. Change Password

**PUT** `/auth/change-password`

Authorization:

```http
Authorization: Bearer <access-token>
```

Request:

```json
{
  "currentPassword": "Test123",
  "newPassword": "NewTest123"
}
```

Successful response:

```text
Password changed successfully
```

The new password must contain at least 8 characters.

## Security Configuration

The application uses Spring Security with stateless session management.

- BCrypt password encoding.
- JWT authentication filter.
- Stateless authentication.
- Public registration, login, refresh, and logout endpoints.
- Authentication required for profile and password-change endpoints.
- Environment variables for database credentials and JWT secret.

## Getting Started

### Prerequisites

- Java 21
- PostgreSQL
- Git
- IntelliJ IDEA or another Java IDE
- Postman (optional, for API testing)

### 1. Clone the Repository

```bash
git clone https://github.com/chauhansuraj05/ShopSphere.git
```

Open the Auth Service project directory in your IDE.

### 2. Create PostgreSQL Database

Create a database named:

```sql
CREATE DATABASE shopsphere_auth_db;
```

The PostgreSQL user must have permission to access this database.

### 3. Configure Environment Variables

The application requires these environment variables:

| Variable | Description |
|---|---|
| DB_USERNAME | PostgreSQL username |
| DB_PASSWORD | PostgreSQL password |
| JWT_SECRET | Base64-encoded JWT signing key |

Example PowerShell configuration:

```powershell
$env:DB_USERNAME = "your_database_username"
$env:DB_PASSWORD = "your_database_password"
$env:JWT_SECRET = "your_base64_encoded_secret"
```

Generate a random 256-bit Base64 secret in PowerShell:

```powershell
$env:JWT_SECRET = [Convert]::ToBase64String(
    [System.Security.Cryptography.RandomNumberGenerator]::GetBytes(32)
)
```

Use your own secure credentials. Never commit real passwords, JWT secrets, or access and refresh tokens to GitHub.

### 4. Run the Application

On Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Alternatively, if Maven is installed:

```bash
mvn spring-boot:run
```

The application runs on:

```text
http://localhost:8081
```

### 5. Build the Application

```powershell
.\mvnw.cmd clean package
```

## Testing

The project includes integration tests covering authentication and database-related functionality.

Run the test suite using:

```powershell
mvn "-Duser.timezone=Asia/Kolkata" test
```

The test profile uses a separate PostgreSQL test database and the `SHOPSPHERE_TEST_DB_PASSWORD` environment variable.

Do not point the test profile at a database containing important or production data because its Hibernate configuration uses `create-drop`.

The latest verified regression run completed with:

- 115 tests
- 0 failures
- 0 errors

## Postman Collection

A Postman collection is included in the project:

```text
ShopSphere-Auth-Service.postman_collection.json
```

Import this file into Postman.

Configure the collection variables for your local environment, including the base URL and test credentials. Keep real credentials and tokens in your local Postman environment rather than committing them to the repository.

## Future Improvements

- API documentation using OpenAPI/Swagger
- Email verification
- Forgot-password and password-reset functionality
- Role-based authorization
- Rate limiting for authentication endpoints
- Docker-based Auth Service deployment
- Centralized logging and monitoring

## Author

**Suraj Chauhan**

GitHub: https://github.com/chauhansuraj05

Project: ShopSphere – E-commerce Microservices

---

This project is developed as a practical backend engineering project to demonstrate Java, Spring Boot, Spring Security, JWT, PostgreSQL, and microservice authentication concepts.