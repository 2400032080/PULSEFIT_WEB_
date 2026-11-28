# PulseFit – Gym Management System

PulseFit is a microservices-based gym management system designed to manage gym members, subscriptions, attendance, and performance through a React frontend and Spring Boot backend.

## Technologies Used

- Java 21
- Spring Boot and Spring Cloud
- Spring Cloud Netflix Eureka
- Spring Cloud Gateway and LoadBalancer
- PostgreSQL
- Maven
- React, JavaScript, Vite

## Microservices Architecture

| Service | Port |
|---|---:|
| Eureka Server | 8761 |
| API Gateway | 8080 |
| Auth Service | 8084 |
| Member Service | 8081, 8086 |
| Subscription Service | 8082 |
| Attendance Service | 8083 |
| Performance Service | 8085 |

## Key Features

- JWT-based authentication
- Member management (CRUD)
- Subscription management (CRUD)
- Attendance tracking
- Performance management
- Service discovery using Eureka
- API routing through Spring Cloud Gateway
- Load balancing for Member Service
- Responsive React dashboard

## Project Structure

- `eureka-server/` – Service discovery
- `api-gateway/` – Central API gateway
- `auth-service/` – Authentication and authorization
- `member-service/` – Member management
- `subscription-service/` – Subscription management
- `attendance-service/` – Attendance management
- `performance-service/` – Performance management
- `frontend/` – React frontend application

## Frontend Features

- JWT login using `POST /auth/login`
- Live dashboard data from backend APIs
- Members: list, search, create, edit, delete
- Subscriptions: list, search, create, edit, delete
- Attendance: list, search, mark attendance, edit, delete
- Reports and membership-plan overview
- Responsive sidebar and mobile layout

## Database

PostgreSQL is used for data storage. Each service uses its configured database connection.

## Requirements

- Java 21
- Maven
- Node.js 20.19+ (Node.js 22 or 24 is also suitable)
- PostgreSQL

## Running the Backend

1. Configure PostgreSQL and the database connections.
2. Start the Eureka Server.
3. Start the microservices.
4. Start the API Gateway.
5. Access the APIs through `http://localhost:8080`.

## Running the Frontend

Open a terminal inside the `frontend` folder and run:

```bash
npm install
npm run dev
```

Open the local URL printed by Vite, normally `http://localhost:5173`.

To build the frontend:

```bash
npm run build
```

## API Endpoints

| Feature | Endpoint | Methods |
|---|---|---|
| Login | `/auth/login` | POST |
| Members | `/members` | GET, POST |
| Subscriptions | `/subscriptions` | GET, POST, PUT, DELETE |
| Attendance | `/attendance` | GET, POST, PUT, DELETE |

## Security Notes

- JWT authentication protects secured API requests.
- Do not commit `.env` files, database passwords, or JWT signing keys.
- Backend services and the API Gateway must enforce authorization.

## Author

Udaykumargoud
