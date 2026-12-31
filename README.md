# Payment Orchestration API

REST backend for the admin console of a payment orchestration platform: merchants, payment providers (PSPs), shops, routing connectors, checkout configuration, API keys and audit logs.

> **Status:** personal project, phase 1. It covers platform configuration and access control. It does **not** process real payments or card data, and has no live PSP integration.

The admin UI lives in [payment-orchestration-dashboard](https://github.com/Murad13Dev/payment-orchestration-dashboard).

## Features

- **Login with TOTP 2FA** - JWT access tokens valid for 1 hour
- **Six admin roles** with permission checks on the endpoints (super admin, operations, finance, support, risk, read-only)
- **Merchants and providers**, each with its own shops or PSP terminals
- **Connectors** that link a shop to a PSP terminal, with priority, weight, commissions and filters (currency, country, amount, payment method and more)
- **Checkout options and settings** per shop
- **API keys and signing keys** - the full secret is returned once at creation, stored encrypted with AES-256-GCM, and masked afterwards
- **Audit log** of admin actions, filterable by entity and action
- **Dashboard summary** that flags setup problems, such as shops with no active connector

## Domain model

```
Merchant -> Shop -> Connector -> PSP Terminal -> Provider
```

## Tech stack

Java 17, Spring Boot 3.3, Spring Security, Spring Data JPA, PostgreSQL 16, Flyway, springdoc OpenAPI, Docker Compose. Redis is part of the stack and its connection is configured, but no feature uses it yet.

## Run locally

Requires Docker.

```bash
cp .env.example .env    # then change the secrets and the admin password
docker compose up --build
```

- API: http://localhost:8080/api
- Swagger UI: http://localhost:8080/api/swagger-ui.html

The first start creates a super admin from `ADMIN_EMAIL` and `ADMIN_PASSWORD`. The dashboard asks for 2FA setup on first login.

## Tests

73 integration tests run against real PostgreSQL and Redis containers (Testcontainers). Docker must be running.

```bash
mvn test
```

## Roadmap

- Encrypt PSP terminal credentials at rest
- Enforce 2FA enrolment in the API as well as in the dashboard
- Encrypt TOTP secrets at rest
- Redis-backed rate limiting
