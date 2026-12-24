# Hospital Management System

Spring Boot microservices with a React frontend, Eureka service discovery, Spring Cloud Gateway, OpenFeign, JWT authentication, role-based authorization, and PostgreSQL.

## Backend modules

- `discovery-server` — Eureka registry on port 8761.
- `api-gateway` — public API on port 8080; validates JWTs and routes to registered services.
- `auth-service` — patient registration, login, and admin-provisioned staff accounts.
- `patient-service` — patients, emergency contacts, and insurance.
- `doctor-service` — departments, doctors, and reservable availability.
- `appointment-service` — appointment booking, status changes, and history.
- `medical-record-service` — records, prescriptions, and prescription medicines.

All domain services connect to the existing PostgreSQL database named `Hospital`. Each service manages its own distinct tables in that database; table names do not overlap. Services exchange IDs and API DTOs and do not share JPA entities.

## Start the backend

Prerequisites: JDK 17 or newer, Maven 3.9+, and access to a PostgreSQL 16 server. No Docker is required.

The default connection targets `localhost:5432/Hospital` with the PostgreSQL user `postgres`. The service starts Hibernate schema updates for its tables; the PostgreSQL user must have permission to create and update tables in `Hospital`. `database/create-databases.sql` is only for creating this database if it does not exist. Set `POSTGRES_PASSWORD` in the environment of every service to the password for the PostgreSQL user. If the database is hosted elsewhere or has a differently cased name, set `POSTGRES_HOST` or `POSTGRES_DATABASE` accordingly. For a remote server requiring SSL or other JDBC options, set each service's database URL (`AUTH_DATABASE_URL`, `PATIENT_DATABASE_URL`, `DOCTOR_DATABASE_URL`, `APPOINTMENT_DATABASE_URL`, or `MEDICAL_RECORD_DATABASE_URL`).

Before starting services, set the same `JWT_SECRET` and `INTERNAL_SERVICE_KEY` in each service process. Set `BOOTSTRAP_ADMIN_EMAIL` and a `BOOTSTRAP_ADMIN_PASSWORD` of at least 12 characters for the first auth-service startup. Change the development defaults before any shared or production deployment.
Spring Boot does not automatically load `.env.example`; export the values in each terminal or configure them in your IDE run configurations.

For example, in **each service terminal** in PowerShell, set the database and shared security settings before running Maven:

```powershell
$env:POSTGRES_HOST = "localhost"
$env:POSTGRES_PORT = "5432"
$env:POSTGRES_DATABASE = "Hospital"
$env:POSTGRES_USER = "postgres"
$env:POSTGRES_PASSWORD = "YOUR_POSTGRES_PASSWORD"
$env:JWT_SECRET = "YOUR_RANDOM_SECRET_AT_LEAST_32_CHARACTERS"
$env:INTERNAL_SERVICE_KEY = "YOUR_SEPARATE_INTERNAL_SERVICE_KEY"
```

In the auth-service terminal, also set `BOOTSTRAP_ADMIN_EMAIL` and `BOOTSTRAP_ADMIN_PASSWORD`.

Start these in separate terminals, in order:

```powershell
mvn -pl discovery-server spring-boot:run
mvn -pl auth-service spring-boot:run
mvn -pl patient-service spring-boot:run
mvn -pl doctor-service spring-boot:run
mvn -pl appointment-service spring-boot:run
mvn -pl medical-record-service spring-boot:run
mvn -pl api-gateway spring-boot:run
```

The gateway is at `http://localhost:8080`; Eureka is at `http://localhost:8761`.

## Start the frontend

In another terminal:

```powershell
Set-Location frontend
Copy-Item .env.example .env
npm install
npm run dev
```

Open the Vite URL shown in the terminal (normally `http://localhost:5173`). The frontend sends requests only to the Gateway. Set `VITE_API_BASE_URL` in `frontend/.env` if the Gateway is hosted elsewhere; set `FRONTEND_ORIGIN` on the Gateway to the frontend's origin.

## Main request flow

1. Register a patient at `POST /api/auth/register`, then create the patient's profile at `POST /api/patients` using the returned bearer token and the same email.
2. Sign in as the bootstrap admin at `POST /api/auth/login`. Use the admin token to provision doctor/receptionist accounts at `POST /api/auth/users`, then create departments and doctor profiles.
3. Create doctor availability at `POST /api/availability`.
4. Book with `POST /api/appointments`. Appointment Service validates the patient with Patient Service and reserves the slot with Doctor Service over Eureka/Feign before saving the appointment and its history.
5. Mark the appointment `COMPLETED` using `PATCH /api/appointments/{id}/status`; a doctor can then create the medical record and prescription.

Protected endpoints require `Authorization: Bearer <accessToken>`. The availability reservation endpoints also require an internal service key; the React app must never send that key.

## Build checks

```powershell
mvn -B test
```

Run the frontend checks from `frontend/` after the frontend has been scaffolded.
