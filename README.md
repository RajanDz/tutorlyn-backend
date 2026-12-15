# Tutorlyn

Backend for Tutorlyn, a platform that connects private tutors with students.
Tutors create a profile with the subjects they teach, and students find them,
book lessons and leave reviews.

> Status: early development. Authentication is complete; tutor and student
> profiles are next.

## Tech stack

- Java 17, Spring Boot 4
- Spring Security with JWT in HttpOnly cookies
- Spring Data JPA (Hibernate), MySQL 8
- Flyway for database migrations
- JUnit 5, Mockito

## Getting started

### Prerequisites

- Java 17
- MySQL 8 with an empty database named `tutorlyn`

### Environment variables

| Variable                      | Description                                                    |
|-------------------------------|----------------------------------------------------------------|
| `DB_USERNAME`                 | MySQL user                                                     |
| `DB_PASSWORD`                 | MySQL password                                                 |
| `JWT_SECRET`                  | Base64-encoded HMAC key for signing access tokens (min 256 bit)|
| `ACCESS_TOKEN_COOKIE`         | Name of the access token cookie                                |
| `JWT_EXPIRATION_MS`           | Access token lifetime in milliseconds                          |
| `REFRESH_TOKEN_COOKIE`        | Name of the refresh token cookie                               |
| `REFRESH_TOKEN_EXPIRATION_MS` | Refresh token lifetime in milliseconds                         |

A key for `JWT_SECRET` can be generated with:

```bash
openssl rand -base64 32
```

### Run

```bash
./mvnw spring-boot:run
```

Flyway creates the schema and seeds the roles on first start. The API runs on
`http://localhost:8080`.

### Tests

```bash
./mvnw test
```

## Authentication

- **Access token**: a short-lived JWT, sent in an HttpOnly cookie on every request.
- **Refresh token**: a random opaque token in an HttpOnly cookie scoped to
  `/api/v1/auth`. Only its SHA-256 hash is stored in the database.
- **Rotation**: every refresh revokes the old refresh token and issues a new one.
- **Reuse detection**: if a revoked refresh token is used again, all of the
  user's active refresh tokens are revoked.
- **Logout**: revokes the refresh token and clears both cookies.

Clients must send requests with credentials (for example
`fetch(url, { credentials: 'include' })`) so the browser includes the cookies.

## API

| Method | Endpoint               | Description                                  |
|--------|------------------------|----------------------------------------------|
| POST   | `/api/v1/auth/signup`  | Register a new user as `STUDENT` or `PROFESSOR` |
| POST   | `/api/v1/auth/signin`  | Sign in; sets access and refresh cookies     |
| POST   | `/api/v1/auth/refresh` | Rotate the refresh token; sets new cookies   |
| POST   | `/api/v1/auth/logout`  | Revoke the refresh token and clear cookies   |

### Errors

Errors follow [RFC 9457 Problem Details](https://www.rfc-editor.org/rfc/rfc9457)
with an additional `errorCode` field that clients can rely on:

```json
{
  "type": "urn:tutorlyn:error:User.UsernameAlreadyExists",
  "title": "Conflict",
  "status": 409,
  "detail": "Username 'john' is taken",
  "errorCode": "User.UsernameAlreadyExists"
}
```

## Project structure

```
src/main/java/com/tutorlyn/tutorlyn
├── auth/           # sign-in, sign-up, refresh and logout endpoints
├── user/           # user entity, registration
├── role/           # roles
├── refreshtoken/   # refresh token storage, rotation and revocation
├── security/       # security config, JWT filter and utilities
├── exception/      # global exception handler
└── shared/errors/  # error codes and BusinessException
```
