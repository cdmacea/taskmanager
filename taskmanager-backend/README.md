# Task Manager

Sistema de gestion de tareas tipo Trello simplificado. Proyecto full-stack: backend Java/Spring Boot, frontend Angular, PostgreSQL.

## Stack

- **Backend**: Spring Boot 4 (Java 21), Spring Security con JWT, Spring Data JPA, PostgreSQL
- **Frontend**: Angular 21, Angular Material, standalone components + signals
- **Infraestructura**: Docker Compose (postgres + backend + frontend con nginx)

## Modelo de dominio

`User` — `Project` (con `ProjectMember` para roles OWNER/MEMBER) — `Task` (status TODO/IN_PROGRESS/DONE, priority) — `Comment`.

## Como correrlo

### Opcion A: Docker Compose (recomendado)

Desde la carpeta raiz (donde esta `docker-compose.yml`, un nivel arriba de `taskmanager-backend`):

```
docker compose up -d
```

Levanta todo con Postgres propio (sin depender de una instalacion local):

- Frontend: http://localhost:8082
- Backend: http://localhost:8081
- Postgres: localhost:5433 (usuario/clave: `taskmanager_app` / `taskmanager_dev_pw`)

### Opcion B: Desarrollo local

Requiere PostgreSQL 18 corriendo en `localhost:5432` con la base `taskmanager` y el usuario `taskmanager_app` (ver `db-setup.sql` y `db-setup-schema.sql` en esta carpeta).

Backend:
```
./mvnw spring-boot:run
```
Corre en `http://localhost:8081`.

Frontend (en `taskmanager-frontend/`):
```
npm start
```
Corre en `http://localhost:4200` y apunta al backend en `localhost:8081` (ver `src/environments/environment.ts`).

## Notas tecnicas

- El conector HTTP de Tomcat esta forzado a NIO2 (`TomcatConfig.java`) porque el NIO por defecto fallaba en Windows por un problema del mecanismo interno de wakeup del selector (posiblemente firewall/antivirus bloqueando sockets Unix locales). Bajo Docker (Linux) esto no es necesario pero es inofensivo.
- Las credenciales de base de datos estan en texto plano en `application.properties` — valido para desarrollo local/demo, no para produccion.

## Endpoints principales

```
POST   /api/auth/register
POST   /api/auth/login

GET    /api/projects
POST   /api/projects
GET    /api/projects/{id}
PUT    /api/projects/{id}
DELETE /api/projects/{id}
POST   /api/projects/{id}/members

GET    /api/projects/{id}/tasks
POST   /api/projects/{id}/tasks
GET    /api/tasks/{id}
PUT    /api/tasks/{id}
PATCH  /api/tasks/{id}/status
DELETE /api/tasks/{id}

GET    /api/tasks/{id}/comments
POST   /api/tasks/{id}/comments
```

## Tests

```
./mvnw test
```

Cubre `AuthService` (registro, login, credenciales invalidas, email duplicado) y `ProjectService` (autorizacion por rol: solo el OWNER puede editar/eliminar/invitar).
