# Campus Operations SaaS Development Roadmap

This roadmap is the working memory for the project. We will build one phase at a time and only move forward after the current phase runs cleanly.

## Phase 1: Project Setup

Goal: create the technical foundation.

- Spring Boot backend skeleton
- React + Vite frontend skeleton
- Docker Compose setup
- PostgreSQL service
- basic environment config
- health-check API
- frontend health/status screen

Exit criteria:

- backend can start
- frontend can start
- database service is defined
- `/api/v1/health` exists
- project structure is ready for Phase 2

## Phase 2: Core Backend Foundation

Goal: create reusable backend standards.

- standard API response format
- global error handling
- base entity classes
- UUID IDs
- audit fields
- tenant-aware base entity
- Flyway migration setup
- request trace ID

## Phase 3: Auth + Roles

Goal: users can log in securely.

- initialize Git repository before feature work
- create first project baseline commit
- users
- roles
- permissions
- user-role assignments
- login
- refresh token
- logout
- JWT authentication
- active role switching

## Phase 4: Tenant / College Onboarding

Goal: support multiple colleges safely.

- college creation
- onboarding requests
- dean/admin invitation
- tenant activation
- tenant isolation checks

## Phase 5: Academic Setup

Goal: create the college structure needed by attendance and placement.

- departments
- sections
- students
- teachers
- subjects
- subject offerings
- basic schedules

## Phase 6: Attendance MVP

Goal: build the first major operational workflow.

- attendance sessions
- QR attendance requests
- teacher approval/rejection
- manual override
- correction window
- session locking
- attendance aggregate

## Phase 7: Placement MVP

Goal: build placement intelligence as a first-class product pillar.

- placement drives
- eligibility rules
- eligible student calculation
- student applications
- application workflow
- shortlist/selected/rejected states
- placement readiness aggregate

## Phase 8: Audit + Events

Goal: make the platform traceable and professional.

- domain events
- audit logs
- field-level change tracking
- workflow transition audit
- trace ID linking

## Phase 9: Notifications

Goal: users receive important workflow updates.

- notifications
- read/unread status
- templates
- event-based notification creation
- attendance notifications
- placement notifications

## Phase 10: Dashboard

Goal: make the product feel like an operational command center.

- dean dashboard
- teacher dashboard
- student dashboard
- placement head dashboard
- HOD dashboard
- pending actions
- workflow alerts

## Phase 11: CBT MVP

Goal: build the exam system after the main workflow platform is stable.

- question bank
- question approval
- exam creation
- question mapping
- exam attempt
- server timer
- autosave answers
- exam submission
- suspicious event logging

## Phase 12: File Management

Goal: support uploads and documents.

- MinIO integration
- file metadata
- upload API
- signed URL/download API
- tenant validation for files

## Phase 13: Analytics

Goal: make dashboards smarter.

- attendance analytics
- placement analytics
- CBT analytics
- aggregate tables
- event-driven recalculation

## Phase 14: Testing + Hardening

Goal: make the system reliable.

- backend unit tests
- workflow tests
- API tests
- frontend tests
- Playwright tests
- security checks
- Docker build checks

## Phase 15: Deployment

Goal: prepare real hosting.

- production Docker setup
- Nginx config
- environment files
- GitHub Actions CI
- staging deployment plan
- production deployment plan
