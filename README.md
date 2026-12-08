# Academic ERP: Course Creation (Use Case 2.2)

CSE513B Enterprise Software Development, individual mini project. Roll number **MT2026006**.

An employee of the Admin department signs in with Google and creates a course. A course has credits, capacity, a
weekly schedule, a specialisation (drop-down) and prerequisites (chosen from existing courses). Any other Google
account can sign in and browse the course catalogue, read-only.

| Layer | Technology |
|---|---|
| Frontend | React 18, Vite 6, React Router 6, Axios |
| Backend | Spring Boot 3.5.7, Java 17, Spring Data JPA (Hibernate 6), Bean Validation |
| Security | Spring Security OAuth2 Client (Google), JWT (JJWT 0.12.6, HS256), role-based access |
| Database | MySQL 8+ (developed on 9.1) |

## Repository layout

```
db/                     SQL scripts: create_tables.sql, alter_tables.sql, insert_data.sql
backend/                Spring Boot API (package com.academicerp)
  src/main/java/...     config, security, controller, service, repository, entity, dto, mapper, exception
  src/test/java/...     48 integration and unit tests
frontend/               React single-page app
  src/api/client.js     the only place that talks to the API
  src/pages/            Login, OAuth callback, Course list, Create course, 403, 404
docs/db-design/         Database design PDF (class diagram, OR mapping, scripts) and its source
docs/report/            Final project report PDF and its source (node docs/report/build-report.mjs)
```

## Running locally

### Prerequisites

- Java 17 and Maven
- Node.js 18 or later
- MySQL 8 or later
- A Google OAuth 2.0 client (type "Web application") with:
  - authorised redirect URI `http://localhost:8081/login/oauth2/code/google`
  - your test Gmail accounts added as test users on the consent screen

### 1. Database

Run the scripts in this order:

```bash
mysql -u root -p < db/create_tables.sql
mysql -u root -p < db/alter_tables.sql
mysql -u root -p < db/insert_data.sql
```

Before running `insert_data.sql`, put the Gmail address of the **Admin** demo account in the row of employee 1
(department 1, Admin). Any Google account that is not an Admin-department employee signs in as a normal user.

The first script drops and recreates the `academic_erp` database, so re-running all three gives a clean demo state.

### 2. Backend secrets

```bash
cp backend/secrets.properties.example backend/secrets.properties
```

Fill in `DB_PASSWORD`, `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET` and `JWT_SECRET` (any random string of at least
32 characters). This file is git-ignored. Environment variables with the same names override it. The database user
defaults to `root`; set `DB_USERNAME` to change it.

### 3. Backend (port 8081)

```bash
cd backend
mvn spring-boot:run
```

Run the tests with `mvn test`. They need the MySQL database from step 1.

### 4. Frontend (port 5173)

```bash
cd frontend
npm install
npm run dev
```

Open http://localhost:5173 and choose **Sign in with Google**. If the backend is not on `http://localhost:8081`, copy
`frontend/.env.example` to `frontend/.env` and set `VITE_API_BASE_URL`.

## API

All endpoints except the Google sign-in need `Authorization: Bearer <jwt>`. The JWT is issued after Google sign-in.

| Method | Path | Role | Success |
|---|---|---|---|
| GET | `/oauth2/authorization/google` | anyone | 302 to Google |
| GET | `/api/auth/me` | ADMIN, USER | 200 |
| GET | `/api/courses` | ADMIN, USER | 200 |
| GET | `/api/courses/{id}` | ADMIN, USER | 200 |
| POST | `/api/courses` | ADMIN | 201 + `Location` |
| GET | `/api/specialisations` | ADMIN, USER | 200 |
| GET | `/api/employees/faculty` | ADMIN | 200 |

Every error has the same JSON shape: `timestamp`, `status`, `error`, `message`, `path` and, for field problems,
`fieldErrors`. Expected errors return 400, 401, 403, 404, 409 or 503. Only a genuine bug can produce a 500.

## How the roles work

1. Google confirms the user's email address.
2. The backend looks the email up in `employees`.
3. If the employee's department is **Admin**, the role is ADMIN. Any other account is USER.
4. The backend issues its own JWT, valid for 120 minutes, and redirects to the React app with the token in the URL
   fragment.
5. Every API request is checked by the JWT filter, by URL rules and by `@PreAuthorize`.
