# Development Guide

## Prerequisites

- Java 21
- Node.js/npm (the Gradle frontend build can download Node 22.22.3)
- MongoDB 7 running as a replica set
- A browser for frontend or end-to-end development

The repository includes Gradle Wrapper 8.14.8, so use `./gradlew` rather than a
system Gradle installation.

## Start MongoDB

```shell
docker run -d --name mongo-rs -p 27017:27017 mongo:7 --replSet rs0 --bind_ip_all
docker exec mongo-rs mongosh --eval "rs.initiate()"
```

Default application URI:

```text
mongodb://localhost:27017/bookingdb?replicaSet=rs0&directConnection=true
```

Set `SPRING_DATA_MONGODB_URI` to override it.

Before applying database changes, inspect `LIQUIBASE_URL` or the Gradle
`liquibaseUrl` property. Applying Liquibase updates is a database operation:
use an isolated database for local and test work.

```shell
./gradlew :booking-db:update
```

## Start the backend

The JWT signing secret is required:

```shell
export JWT_SECRET='<base64-encoded-secret>'
./gradlew :booking-backend:bootRun
```

`JWT_ISSUER` defaults to `http://localhost:8080`. MongoDB defaults to the replica
set URI above.

Relevant configuration files:

- `booking-backend/src/main/resources/application.yml`
- `booking-backend/src/main/resources/application-local.yml`

## Start the frontend

Direct Angular development:

```shell
cd booking-frontend/client
npm install
npm start
```

The development server uses port `8085` and calls `http://localhost:8080`.

To build and package Angular into the Spring static-resource module:

```shell
./gradlew :booking-frontend:buildAngular
./gradlew :booking-frontend:bootRun
```

`buildAngular` uses `booking-frontend/client/package-lock.json` and writes
`booking-frontend/client/dist/browser`, which Gradle copies into static resources.

## Environment variables

| Variable | Purpose | Default |
| --- | --- | --- |
| `SPRING_DATA_MONGODB_URI` | MongoDB connection URI | Local replica-set URI |
| `JWT_SECRET` | Base64-encoded JWT signing key | Required, no default |
| `JWT_ISSUER` | JWT issuer claim | `http://localhost:8080` |
| `GLOBAL_RATELIMITER_LIMIT_FOR_PERIOD` | General API limit | `250` |
| `GLOBAL_RATELIMITER_LIMIT_REFRESH_PERIOD` | General API refresh period | `1s` |
| `AUTHENTICATION_RATELIMITER_LIMIT_FOR_PERIOD` | Authentication limit | `1000` |
| `AUTHENTICATION_RATELIMITER_LIMIT_REFRESH_PERIOD` | Authentication refresh period | `1s` |
| `PROFILE_RATELIMITER_LIMIT_FOR_PERIOD` | Registration/profile limit | `250` |
| `PROFILE_RATELIMITER_LIMIT_REFRESH_PERIOD` | Registration/profile refresh period | `1m` |

## Verification

Run focused backend tests:

```shell
./gradlew :booking-backend:test
./gradlew :booking-backend:contractTest
```

Run frontend tests and the production build:

```shell
cd booking-frontend/client
npm test -- --watch=false
npm run build
```

Compile performance simulations without sending traffic:

```shell
./gradlew :booking-ptf:gatlingClasses
```

Install and run browser tests only after starting the frontend and backend:

```shell
./gradlew :booking-atf:installBrowsers
./gradlew :booking-atf:e2eTest
```

ATF overrides:

- `ATF_FRONTEND_URL` or `-PatfFrontendUrl`
- `ATF_BACKEND_URL` or `-PatfBackendUrl`
- `ATF_ADMIN_USERNAME` or `-Pbooking.atf.admin.username`
- `ATF_ADMIN_PASSWORD` or `-Pbooking.atf.admin.password`

## Source conventions

- Backend Groovy source: `booking-backend/src/main/groovy`
- Backend tests: `booking-backend/src/test/groovy`
- Backend contract fixtures: `booking-backend/src/contractTest/resources/contracts`
- Database changelogs: `booking-db/src/main/resources/db`
- Angular source: `booking-frontend/client/src/app`
- Angular API models: `booking-frontend/client/src/app/shared/models`
- Angular HTTP services: `booking-frontend/client/src/app/shared/services`
