# Air Booking

Air Booking manages air-trip inventory and passenger seat reservations through
a Spring Boot REST API, an Angular client, and Liquibase-managed MongoDB seed
data.

## Documentation

- [Architecture and module boundaries](docs/architecture.md)
- [Local development and verification](docs/development.md)
- [Repository exploration notes](docs/agent/project-overview.md)

## Application scope

The backend supports:

- Registering traveler profiles and issuing JWT access tokens.
- Browsing a location catalog and plane inventory.
- Creating and updating trips, and searching for one-way or round-trip options.
- Generating a trip's seats from its assigned plane and booking an available
  seat for a profile.
- Paginated listings for locations, planes, and trips.

The implemented booking flow covers assigning a seat to a profile. Payments,
ticketing, check-in, and cancellations are outside the current backend
functionality.

## Architecture

The repository is a Gradle multi-project build. The relevant modules are:

| Module | Responsibility |
| --- | --- |
| `booking-backend` | Groovy / Spring Boot REST API, business logic, security, and MongoDB access. |
| `booking-db` | Liquibase changelog and MongoDB database updates. |
| `booking-frontend` | Angular UI, browser-side auth, forms, routing, and static-resource packaging. |
| `booking-atf` | Cucumber/Gherkin browser end-to-end flows using Playwright. |
| `booking-ptf` | Gatling Java DSL simulations for backend performance testing. |

Within `booking-backend`, HTTP controllers delegate to services; services
implement application rules and use Spring Data MongoDB repositories for
persistence. DTOs define API input/output, and mappers translate between DTOs
and MongoDB documents. Shared configuration provides JWT authentication,
MongoDB transactions, request rate limits, and centralized API error handling.

Typical request flow:

```text
HTTP client -> Controller -> Service -> MongoDB Repository -> MongoDB
                  |             |
                  +--- DTOs / mappers
```

### Persisted data

The backend maps these MongoDB collections:

| Collection | Stored data |
| --- | --- |
| `profiles` | Profile details, username, role, and BCrypt-encoded password. |
| `planes` | Plane name and seat-layout dimensions. |
| `trips` | Route, departure/arrival times, trip class, plane reference, and passenger seats. |
| `locations` | Country, city, and IANA timezone. |

Passenger seats are embedded in a trip document. They are initialized from the
assigned plane's row and column dimensions; booking updates the selected seat's
availability and records the profile username. The plane itself is stored as a
MongoDB document reference.

`booking-db` uses Liquibase changesets to seed the location catalog and create
the initial `admin` profile. The seeded profile contains a BCrypt password hash
and the `ROLE_ADMIN` role; replace it with credentials appropriate for your
environment if needed. Profile documents otherwise use Spring Data-managed
collections.

## API capabilities

All routes are rooted at `/`. Endpoints other than profile registration and
token generation require a valid bearer token.

| Method and path | Capability |
| --- | --- |
| `POST /profiles/registration` | Register a profile. |
| `GET /profiles/search?query=...` | Search profiles for admin booking and role management (admin only; at most 20 results). |
| `PUT /profiles/{username}/admin` | Promote another profile to admin (admin only). |
| `DELETE /profiles/{username}/admin` | Remove admin rights from another profile (admin only). |
| `POST /tokens/generate-token` | Authenticate a profile and return an access token. |
| `GET /locations` | List locations. |
| `GET /planes` | List planes. |
| `POST /planes` | Add a plane. |
| `GET /trips` | List trips. |
| `POST /trips/specified` | Search for one-way or round-trip options. |
| `POST /trips/overlap` | Check whether a trip overlaps an existing trip (admin only). |
| `POST /trips` | Create a trip and initialize its seats. |
| `PUT /trips/{id}` | Update the supplied trip fields. |
| `POST /trips/book-for-profile` | Assign an available seat on a trip to a profile. |

List endpoints accept `offset` and `size` query parameters (defaults: `0` and
`25`). `offset` is interpreted as the zero-based page number. The trip search
matches route, departure time, and trip class; round-trip search also looks for
the reverse route at the requested return time.

## Security and operational behavior

- Authentication is stateless. Include the issued JWT in the HTTP
  `Authorization` request header.
- Passwords are encoded with BCrypt. Access tokens are signed JWTs and are
  configured to expire after five hours.
- The default profile role is assigned at registration. The current HTTP
  security configuration requires authentication for protected routes.
- Only admins can create or update trips, add planes, search profiles, or
  promote another profile to admin. Users can book only their own seats; admins
  can book for another profile but not themselves.
- Rate limiting is enabled for general API routes, authentication, and profile
  registration. Limits and refresh periods can be configured through the
  `GLOBAL_RATELIMITER_*`, `AUTHENTICATION_RATELIMITER_*`, and
  `PROFILE_RATELIMITER_*` environment variables.
- Validation and application errors are returned as structured error responses;
  rate-limit rejections return HTTP `429`.
- MongoDB transaction support is configured. Use a replica set for local or
  deployed MongoDB instances where transactional operations are used.
- CORS currently allows `http://localhost:8085`.

## Local development

Requirements: Java 21, the Gradle wrapper, and MongoDB 7 configured as a replica
set.

Start a local MongoDB replica-set instance:

```shell
docker run -d --name mongo-rs -p 27017:27017 mongo:7 --replSet rs0 --bind_ip_all
docker exec mongo-rs mongosh --eval "rs.initiate()"
```

The default MongoDB URI is
`mongodb://localhost:27017/bookingdb?replicaSet=rs0&directConnection=true`.
Set `SPRING_DATA_MONGODB_URI` to use another URI. Apply the database changelog
with:

```shell
./gradlew :booking-db:update
```

Run the backend with:

```shell
./gradlew :booking-backend:bootRun
```

Configure `JWT_SECRET` with a suitable Base64-encoded signing key before
starting the backend; the application fails to start if the JWT secret is
missing or invalid. `JWT_ISSUER` can override the default issuer
(`http://localhost:8080`).

Run backend unit and contract tests with:

```shell
./gradlew :booking-backend:test :booking-backend:contractTest
```

## Frontend development

The Angular client is located in `booking-frontend/client`. For direct frontend
development:

```shell
cd booking-frontend/client
npm install
npm start
```

The development server listens on `http://localhost:8085` and uses
`http://localhost:8080` as the API base URL. Run frontend tests and a production
build with:

```shell
cd booking-frontend/client
npm test -- --watch=false
npm run build
```

The Gradle module builds and packages the Angular application into static
Spring Boot resources:

```shell
./gradlew :booking-frontend:buildAngular
./gradlew :booking-frontend:bootRun
```

## Backend performance testing

`booking-ptf` uses Gatling's Java DSL and runs independently from the backend.
Only run simulations against a backend you are authorized to test, preferably
an isolated performance environment. Every simulation requires an explicit
`PTF_BASE_URL`; no target is assumed. The scenarios also require a pre-issued
bearer token in `PTF_AUTH_TOKEN`. Keep tokens out of source control and shell
history.

Run the read-only trips/locations scenario with a low default load (one user,
ramped over one second):

```shell
PTF_BASE_URL=http://localhost:8080 \
./gradlew :booking-ptf:gatlingRun \
  --simulation=com.thekuzea.booking.ptf.ReadOnlyApiSimulation
```

Provide `PTF_AUTH_TOKEN` through the process environment or a local secret
manager; do not put its value in the command line.

Set `PTF_USERS` and `PTF_RAMP_SECONDS` to adjust the injected user count and
ramp-up duration. Choose values appropriate for the isolated target; runs do
not start automatically as part of the regular build.

The booking write scenario consumes each fixture row once and requires an
admin token plus an external CSV file with available seats and distinct
profiles. Booking mutations persist; prepare an isolated database and unique
fixtures before running, and do not reuse already-consumed seats:

```csv
tripId,profileId,column,row
<existing-trip-id>,<non-admin-profile-username>,A,1
```

```shell
PTF_BASE_URL=http://localhost:8080 \
PTF_BOOKING_FIXTURES=/path/to/booking-fixtures.csv \
PTF_USERS=1 \
./gradlew :booking-ptf:gatlingRun \
  --simulation=com.thekuzea.booking.ptf.BookingWriteSimulation
```

Provide the administrator token through the process environment or a local
secret manager; do not put its value in the command line.

`PTF_USERS` must not exceed the number of fixture rows. Each row must use a
different seat and profile for its trip. The `gatlingClasses` task compiles the
simulations without making requests to a backend:

```shell
./gradlew :booking-ptf:gatlingClasses
```

## End-to-end tests

`booking-atf` runs Groovy step definitions for Cucumber/Gherkin browser flows
through the Angular UI and backend using Playwright. Start the frontend,
backend, and a test MongoDB replica set separately; the module does not start
services or apply database migrations. The frontend must be configured to call
the same backend selected for the tests.

Install the Playwright Chromium browser once:

```shell
./gradlew :booking-atf:installBrowsers
```

Run the end-to-end scenarios:

```shell
./gradlew :booking-atf:e2eTest
```

The default frontend and backend URLs are `http://localhost:8085` and
`http://localhost:8080`. Override them with Gradle properties
(`-PatfFrontendUrl=... -PatfBackendUrl=...`) or the `ATF_FRONTEND_URL` and
`ATF_BACKEND_URL` environment variables. When using non-default URLs, configure
the frontend's API URL and the backend's allowed CORS origin to match. The
initial scenario creates a uniquely named traveler account in the configured
test database.

Admin scenarios require a usable seeded administrator account. Configure it
with `ATF_ADMIN_USERNAME` and `ATF_ADMIN_PASSWORD` (or the corresponding
`booking.atf.admin.username` and `booking.atf.admin.password` Gradle
properties). When credentials are unavailable, the admin scenario is skipped;
traveler scenarios still run.
