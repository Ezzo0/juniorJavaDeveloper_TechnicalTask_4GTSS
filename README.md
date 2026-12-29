# MNP Porting Service

Mobile Number Portability (MNP) is a full-stack application for requesting, reviewing, and tracking the transfer of a phone number between mobile operators.

## Application overview

The application has a Spring Boot REST API, a MySQL database, and an Angular single-page UI. It supports Vodafone, Orange, and Etisalat:

- Vodafone: `010` range
- Etisalat: `011` range
- Orange: `012` range

### Features

- Submit a number-porting request for a supported 11-digit phone number.
- Prevent duplicate pending requests and requests for numbers already held by the selected recipient.
- Review requests as the donor or recipient, including accept and reject actions.
- Filter requests by `PENDING`, `ACCEPTED`, `REJECTED`, or `CANCELED`.
- Browse paginated requests and inspect individual request details.
- Look up the original and current operator of a number.
- Automatically cancel pending requests after the configured timeout.
- Act as Vodafone, Orange, or Etisalat from the UI; the selected operator is sent with every API request.

### UI

The Angular UI is available at `http://localhost:4200` and provides:

- **Requests**: a paginated request table with status filters, response countdowns, and accept/reject actions for the acting operator.
- **New request**: a form for submitting a number-porting request.
- **Number lookup**: a form showing the number's original operator, current operator, and whether it has been ported.
- **Acting as**: an operator selector used to switch the organization header used by API requests.

The UI persists the selected operator in browser storage and forwards API calls through Nginx to the backend.

## API

All application endpoints are under `/api/v1`, except the Spring Boot Actuator health endpoint.

Every application request (except health) requires an `organization` header containing a valid operator code:

```http
organization: vodafone
```

Supported organization values are `vodafone`, `orange`, and `etisalat`.

### Endpoints

| Method | Endpoint | Description |
| --- | --- | --- |
| `GET` | `/actuator/health` | Returns backend health. Does not require `organization`. |
| `POST` | `/api/v1/porting-requests` | Creates a request. Body: `{ "phoneNumber": "01000000001" }`. |
| `GET` | `/api/v1/porting-requests` | Lists visible requests for the acting organization. Supports `status`, `page`, `size`, and `sort`. |
| `GET` | `/api/v1/porting-requests/{id}` | Returns one visible request. |
| `POST` | `/api/v1/porting-requests/{id}/accept` | Accepts a pending request as the donor. |
| `POST` | `/api/v1/porting-requests/{id}/reject` | Rejects a pending request as the donor. |
| `GET` | `/api/v1/numbers/{phoneNumber}` | Looks up the original/current operator and porting status of a number. |

Example list request:

```http
GET /api/v1/porting-requests?status=PENDING&page=0&size=20&sort=createdAt,desc
organization: vodafone
```

The create, accept, reject, and lookup endpoints validate organization access and the supplied number/request state. The API returns appropriate `4xx` responses for missing or unknown organizations, invalid numbers, hidden or unknown requests, and invalid request transitions.

### Test with the Postman collection

The repository includes [backend_postman_collection.json](backend_postman_collection.json), a Postman Collection v2.1 file containing health, create, accept/reject, list/view, and number lookup scenarios, including expected validation and authorization failures.

1. Start the application using the Docker instructions below.
2. In Postman, select **Import** and choose `backend_postman_collection.json`.
3. Open the collection variables and confirm:
   - `baseUrl` is `http://localhost:8080`.
   - `vodafone`, `orange`, and `etisalat` contain the organization header values.
   - `phoneNumber` contains a valid test number.
4. Run the collection, or run individual requests in the **Health**, **Create Porting Request**, **Accept and Reject**, **List and View Requests**, and **Number Lookup** folders.
5. For requests that act on a specific porting request, set the collection `requestId` variable to an ID returned by the create or list request.

The collection uses the `organization` header for operator-specific requests. Switch the header value or use the Vodafone, Orange, and Etisalat collection variables to test behavior from different organizations.

## Dockerized build and run

### Prerequisites

- Docker Desktop or Docker Engine with Docker Compose
- A free host port for the frontend, backend, and MySQL (defaults: `4200`, `8080`, and `3306`)

### Configure environment variables

From the repository root, create the Docker environment file:

```bash
cp .env.example .env
```

The defaults in `.env.example` are suitable for local development:

```dotenv
MYSQL_ROOT_PASSWORD=root
MYSQL_DATABASE=backend_db
MYSQL_HOST_PORT=3306
BACKEND_HOST_PORT=8080
FRONTEND_HOST_PORT=4200
MYSQL_IMAGE=mysql:8.0
PORTING_TIMEOUT=2m
PORTING_CANCEL_INTERVAL=10s
```

Change `MYSQL_ROOT_PASSWORD` before using the stack outside a trusted local environment. Keep `BACKEND_HOST_PORT=8080` unless you also update the application's compose port mapping.

### Build and start

From the repository root:

```bash
docker compose up --build
```

To start in detached mode:

```bash
docker compose up --build -d
```

Compose builds the Spring Boot backend and Angular frontend images, starts MySQL, waits for the database health check, runs Flyway migrations, and starts the Nginx frontend.

### Access the application

- UI: `http://localhost:4200`
- Backend: `http://localhost:8080`
- Backend health: `http://localhost:8080/actuator/health`
- MySQL: `localhost:3306`
