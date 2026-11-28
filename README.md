# PulseFit – Gym Management System

PulseFit is a microservices-based gym management system designed to manage gym members, subscriptions, attendance, and performance.

## Technologies Used

- Java 21
- Spring Boot
- Spring Cloud
- Spring Cloud Netflix Eureka
- Spring Cloud Gateway
- Spring Cloud LoadBalancer
- PostgreSQL
- Maven
- React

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

- User authentication with JWT
- Member management
- Subscription management
- Attendance tracking
- Performance management
- Service discovery using Eureka
- API routing through Spring Cloud Gateway
- Load balancing for Member Service

## Project Structure

- `eureka-server/` – Service discovery
- `api-gateway/` – Central API gateway
- `auth-service/` – Authentication and authorization
- `member-service/` – Member management
- `subscription-service/` – Subscription management
- `attendance-service/` – Attendance management
- `performance-service/` – Performance management

## Database

PostgreSQL is used for data storage. Each service uses its configured database connection.

## Running the Project

1. Configure PostgreSQL and the required environment variables.
2. Start the Eureka Server.
3. Start the microservices.
4. Start the API Gateway.
5. Access the APIs through `http://localhost:8080`.

## Author

Udaykumargoud