# MediSlot Backend

Spring Boot 3 / Java 21 REST API for the MediSlot Hospital Appointment Booking System.

## Overview

MediSlot's backend exposes a JWT-secured REST API used by the Angular frontend. It handles
authentication, doctor/specialization management, slot management, appointment booking
(with double-booking prevention), and admin reporting. All persistence is via MongoDB
through Spring Data MongoDB.

## Features

- JWT authentication (register/login/me) with BCrypt password hashing
- Role-based authorization: `PATIENT`, `DOCTOR`, `ADMIN`
- Doctor directory with search/filter (keyword, specialization, experience, fee range)
- Specialization CRUD (admin)
- Slot management (create/update/delete/block) scoped to the owning doctor
- Appointment booking with atomic slot locking to prevent double-booking
- Appointment lifecycle: `BOOKED → CONFIRMED → COMPLETED`, plus `CANCELLED` / `REJECTED`
- Admin dashboard statistics and full appointment/user visibility
- Centralized error handling via `@RestControllerAdvice`
- Bean Validation on all request DTOs
- Environment-based CORS and secrets (no hardcoded values)

## Technologies

- Java 21, Spring Boot 3.3
- Spring Web, Spring Security, Spring Data MongoDB, Spring Validation, Spring Actuator
- JJWT (`io.jsonwebtoken`) for JWT issuing/verification
- Maven
- Lombok
- JUnit 5 + Mockito + Spring Test (with `spring-boot-starter-test`)

## Project Structure

```text
src/main/java/com/medislot/
  config/          # CORS, Mongo auditing, sample data seeder
  controller/      # REST controllers
  dto/request/     # Inbound request DTOs
  dto/response/    # Outbound response DTOs
  entity/          # MongoDB documents + enums
  repository/      # Spring Data MongoDB repositories
  security/        # JWT service/filter, UserDetails, SecurityConfig
  service/         # Service interfaces
  service/impl/    # Service implementations
  exception/       # Custom exceptions + global handler
```

## Environment Variables

| Variable            | Description                                   | Example                                  |
|---------------------|------------------------------------------------|-------------------------------------------|
| `MONGODB_URI`        | MongoDB connection string                      | `mongodb+srv://user:pass@cluster/medislot` |
| `JWT_SECRET`         | Secret used to sign JWTs (32+ chars recommended)| a long random string                       |
| `JWT_EXPIRATION_MS`  | Token lifetime in milliseconds (optional)       | `86400000` (24h, default)                  |
| `FRONTEND_URL`       | Allowed CORS origin(s), comma-separated         | `https://medislot.netlify.app`             |
| `PORT`               | Port the server listens on (set by Render)      | `8080`                                     |
| `SEED_ENABLED`       | Seed sample data on empty DB (optional)         | `true` (default)                           |

Never commit real secrets. Locally, create a `.env`-style export or pass `-D` flags; in
production these are configured in the Render dashboard.

## Running Locally

Prerequisites: JDK 21, Maven (or use the bundled `./mvnw`), a local or Atlas MongoDB instance.

```bash
# from medislot-backend/
export MONGODB_URI="mongodb://localhost:27017/medislot"
export JWT_SECRET="a-long-local-development-secret-key-please-change"
export FRONTEND_URL="http://localhost:4200"

./mvnw spring-boot:run
```

The API will be available at `http://localhost:8080/api`.

On first run (empty database), sample data is seeded automatically:

| Role    | Email                   | Password      |
|---------|--------------------------|---------------|
| Admin   | admin@medislot.com       | Password123   |
| Doctor  | doctor@medislot.com      | Password123   |
| Patient | patient@medislot.com     | Password123   |

Additional seeded doctors: `dr.kim@medislot.com`, `dr.okafor@medislot.com`,
`dr.rossi@medislot.com`, `dr.lee@medislot.com` (same password).

## MongoDB Atlas Setup

1. Create a free account at https://www.mongodb.com/cloud/atlas.
2. Create a new cluster (the free M0 tier is sufficient for development).
3. Under **Database Access**, create a database user with a strong password.
4. Under **Network Access**, add an IP allow-list entry — for Render deployments, allow
   `0.0.0.0/0` (all IPs) since Render's egress IPs are not static, or use Atlas's
   Render-specific peering if your plan supports it.
5. Click **Connect → Drivers**, copy the connection string, and replace `<password>` and
   the database name (use `medislot`).
6. Set that string as `MONGODB_URI` in Render's environment variables.
7. Redeploy/restart the service and check `/actuator/health` to verify connectivity.

## API Endpoints

### Auth
```
POST   /api/auth/register
POST   /api/auth/login
GET    /api/auth/me
```

### Users
```
GET    /api/users/me
PUT    /api/users/me
```

### Doctors
```
GET    /api/doctors
GET    /api/doctors/search?keyword=&specializationId=&minExperience=&minFee=&maxFee=
GET    /api/doctors/me                (doctor-only)
GET    /api/doctors/specialization/{specializationId}
GET    /api/doctors/{id}
POST   /api/doctors                   (admin)
PUT    /api/doctors/{id}              (admin)
DELETE /api/doctors/{id}              (admin)
```

### Specializations
```
GET    /api/specializations
GET    /api/specializations/{id}
POST   /api/specializations           (admin)
PUT    /api/specializations/{id}      (admin)
DELETE /api/specializations/{id}      (admin)
```

### Slots
```
GET    /api/doctors/{doctorId}/slots            (doctor/admin)
GET    /api/doctors/{doctorId}/available-slots  (public)
POST   /api/doctors/{doctorId}/slots            (doctor/admin)
PUT    /api/slots/{slotId}                      (doctor/admin)
DELETE /api/slots/{slotId}                      (doctor/admin)
```

### Appointments
```
POST   /api/appointments                (patient)
GET    /api/appointments/my             (patient)
GET    /api/appointments/{id}
GET    /api/doctors/{doctorId}/appointments   (doctor/admin)
PUT    /api/appointments/{id}/status    (doctor/admin)
PUT    /api/appointments/{id}/cancel
GET    /api/patients/me/stats           (patient)
GET    /api/doctors/me/stats            (doctor)
```

### Admin
```
GET    /api/admin/dashboard
GET    /api/admin/users
GET    /api/admin/doctors
GET    /api/admin/patients
GET    /api/admin/appointments?status=&doctorId=&patientId=
```

## Authentication

All protected endpoints require:

```
Authorization: Bearer <jwt>
```

Tokens are issued by `/api/auth/login` and `/api/auth/register` and expire after
`JWT_EXPIRATION_MS` (default 24h). Passwords are hashed with BCrypt and are never
returned in any API response.

## Deployment (Render)

1. Push `medislot-backend/` to a Git repository.
2. In Render, create a **New Web Service**, connect the repo, and set the root directory
   to `medislot-backend` (or use the included `render.yaml` via Render's Blueprint feature).
3. Build command: `./mvnw clean package -DskipTests`
4. Start command: `java -jar target/medislot-backend.jar`
5. Set environment variables: `MONGODB_URI`, `JWT_SECRET`, `FRONTEND_URL`, `SPRING_PROFILES_ACTIVE=prod`.
6. Deploy. Render automatically provides `PORT`, which `application.properties` reads.

## Testing

```bash
./mvnw test
```

Includes:
- Context load test
- Registration/login integration tests (`AuthControllerTest`, using an embedded Mongo instance)
- Appointment booking unit tests covering the atomic double-booking-prevention path

## Troubleshooting

- **401 on every request**: confirm the `Authorization: Bearer <token>` header is present
  and the token hasn't expired.
- **CORS errors in the browser**: verify `FRONTEND_URL` exactly matches your deployed
  frontend origin (no trailing slash).
- **Mongo connection failures on Render**: confirm the Atlas Network Access list includes
  `0.0.0.0/0` or Render's IPs, and that `MONGODB_URI` includes the correct username/password.
- **`SlotAlreadyBookedException` (409)**: expected behavior — another patient booked the
  slot first; refresh available slots and try again.
