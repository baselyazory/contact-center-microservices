# Contact Center Microservices

## 1. Project Overview

This project implements a cloud-based Contact Center system using a microservices architecture.

The system is divided into independent services responsible for customer management, agent management, and call management. It also includes an API Gateway, service discovery, and centralized configuration.

The project is developed using Java 21, Spring Boot 3.4.3, Spring Cloud, MySQL 8.4, and Docker Compose.

## 2. System Architecture

The system consists of the following components:

| Component | Port | Responsibility |
|---|---:|---|
| API Gateway | 8080 | Provides a single entry point and routes client requests. |
| Customer Service | 8081 | Manages customer information. |
| Agent Service | 8082 | Manages contact center agents and their statuses. |
| Call Management Service | 8083 | Manages calls and their lifecycle. |
| Eureka Discovery Server | 8761 | Provides service registration and discovery. |
| Config Server | 8888 | Provides centralized application configuration. |
| MySQL | 3306 | Stores application data. |

### Architecture Workflow

1. Client applications send requests through the API Gateway.
2. The API Gateway routes requests to the appropriate microservice.
3. Eureka provides service registration and discovery.
4. The Config Server provides centralized configuration.
5. The microservices communicate with their required dependencies and persist application data in MySQL.

## 3. Technologies Used

- Java 21
- Spring Boot 3.4.3
- Spring Cloud
- Spring Cloud Gateway
- Spring Cloud Netflix Eureka
- Spring Cloud Config
- Spring Data JPA
- MySQL 8.4
- JUnit 5
- Mockito
- Maven
- Docker
- Docker Compose

## 4. Microservices

### 4.1 Customer Service

Responsible for managing customer records.

Main operations:

- Create a customer.
- Retrieve a customer by ID.
- Retrieve all customers.

Base API path:

`/api/v1/customers`

### 4.2 Agent Service

Responsible for managing contact center agents.

Main operations:

- Create an agent.
- Retrieve an agent by ID.
- Retrieve all agents.
- Update an agent's status.

Base API path:

`/api/v1/agents`

Supported agent statuses:

- `AVAILABLE`
- `BUSY`
- `OFFLINE`

### 4.3 Call Management Service

Responsible for managing calls and their lifecycle.

Main operations:

- Create a call.
- Retrieve a call by ID.
- Retrieve all calls.
- Retrieve calls by customer ID.
- Retrieve calls by agent ID.
- Update call status.
- Complete a call and calculate its duration.

Base API path:

`/api/v1/calls`

Supported call statuses:

- `INITIATED`
- `RINGING`
- `ANSWERED`
- `COMPLETED`
- `FAILED`
- `CANCELLED`

The service validates customer and agent references before creating a call. It also enforces valid call status transitions and calculates the call duration when a call is completed.

## 5. API Gateway

The API Gateway provides a unified entry point for accessing the microservices.

The configured routes are:

| Request Path | Destination |
|---|---|
| `/api/v1/customers/**` | `lb://CUSTOMER-SERVICE` |
| `/api/v1/agents/**` | `lb://AGENT-SERVICE` |
| `/api/v1/calls/**` | `lb://CALL-MANAGEMENT-SERVICE` |

The Gateway listens on port `8080` and uses service discovery to route requests.

Clients can access the application APIs through the Gateway instead of addressing each microservice directly.

## 6. Service Discovery

The project uses Netflix Eureka for service registration and discovery.

The microservices register themselves with the Eureka Discovery Server. The Gateway uses the registered service names to route requests.

Eureka Dashboard:

`http://localhost:8761`

## 7. Centralized Configuration

The project uses Spring Cloud Config Server to centralize application configuration.

The configuration files are maintained in the `config-repo` directory:

- `customer-service.yml`
- `agent-service.yml`
- `call-management-service.yml`
- `api-gateway.yml`

The Config Server listens on port `8888`.

Config Server health endpoint:

`http://localhost:8888/actuator/health`

## 8. Database

The project uses MySQL 8.4 for persistent data storage.

The application uses separate logical databases:

- `customer_db`
- `agent_db`
- `call_management_db`

Docker Compose uses a named volume to persist MySQL data across container restarts and ordinary container recreation.

## 9. Running the Project

### Prerequisites

- Docker Desktop
- Docker Compose

Java 21 and Maven 3.9+ are optional for local development outside Docker.

### Start the Application

Open PowerShell in the project root directory and run:

```powershell
docker compose up --build -d
```

This builds the application images and starts the services in the background.

### Check Container Status

```powershell
docker compose ps
```

The application containers should be running, and the MySQL container should become healthy.

### Check Service Health

| Service | Health Endpoint |
|---|---|
| Customer Service | `http://localhost:8081/actuator/health` |
| Agent Service | `http://localhost:8082/actuator/health` |
| Call Management Service | `http://localhost:8083/actuator/health` |
| Config Server | `http://localhost:8888/actuator/health` |

Other application interfaces:

- API Gateway: `http://localhost:8080`
- Eureka Dashboard: `http://localhost:8761`

## 10. API Endpoints

The following endpoints summarize the main application operations.

### Customer Service

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/v1/customers` | Create a customer |
| GET | `/api/v1/customers` | Retrieve all customers |
| GET | `/api/v1/customers/{id}` | Retrieve a customer by ID |

### Agent Service

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/v1/agents` | Create an agent |
| GET | `/api/v1/agents` | Retrieve all agents |
| GET | `/api/v1/agents/{id}` | Retrieve an agent by ID |
| PATCH | `/api/v1/agents/{id}/status` | Update agent status |

### Call Management Service

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/v1/calls` | Create a call |
| GET | `/api/v1/calls` | Retrieve all calls |
| GET | `/api/v1/calls/{id}` | Retrieve a call by ID |
| GET | `/api/v1/calls/customer/{customerId}` | Retrieve calls by customer |
| GET | `/api/v1/calls/agent/{agentId}` | Retrieve calls by agent |
| PATCH | `/api/v1/calls/{id}/status` | Update call status |
| POST | `/api/v1/calls/{id}/complete` | Complete a call |

All application API endpoints can be accessed through the API Gateway using port `8080`.

## 11. Testing

The project includes unit tests implemented using JUnit 5 and Mockito.

The latest saved Maven Surefire test reports show the following results:

| Test Class | Tests |
|---|---:|
| CustomerServiceTest | 4 |
| AgentServiceTest | 6 |
| CallServiceTest | 17 |
| **Total** | **27** |

Test execution summary:

- Total tests: 27
- Passed: 27
- Failures: 0
- Errors: 0
- Skipped: 0

The test reports are available in each service's `target/surefire-reports` directory.

## 12. Project Structure

```text
contact-center-microservices/
│
├── api-gateway/
├── customer-service/
│   └── src/
│       ├── main/
│       └── test/
├── agent-service/
│   └── src/
│       ├── main/
│       └── test/
├── call-management-service/
│   └── src/
│       ├── main/
│       └── test/
│
├── discovery-server/
├── config-server/
├── config-repo/
│   ├── customer-service.yml
│   ├── agent-service.yml
│   ├── call-management-service.yml
│   └── api-gateway.yml
│
├── mysql/
│   └── init/
├── postman/
├── backups/
├── .gitignore
├── docker-compose.yml
└── README.md## 13. Security and Configuration Notes

- The current Docker Compose configuration is intended for local development.
- Default database credentials must be changed before using the system in a shared or production environment.
- Do not commit passwords or private credentials to public source control.
- Use environment variables or a protected environment file for deployment-specific secrets.
- Ensure that files containing credentials are excluded from Git using `.gitignore`.

## 14. Data Persistence and Safe Shutdown

MySQL data is stored in a Docker named volume.

To stop the application while preserving the containers and database data:

```powershell
docker compose stop
```

To start the existing containers again:

```powershell
docker compose start
```

**Important:** Avoid using `docker compose down -v` if you need to preserve the existing MySQL data. The `-v` option removes named volumes.

## 15. Project Objectives

This project demonstrates the implementation of a cloud-based contact center using microservices architecture principles, including:

- Separation of business responsibilities into independent services.
- Centralized configuration management.
- Service registration and discovery.
- API Gateway routing.
- Persistent data storage using MySQL.
- Containerization and service orchestration using Docker Compose.
- Unit testing with JUnit 5 and Mockito.

---

**Project:** Contact Center Microservices  
**Programming Language:** Java 21  
**Framework:** Spring Boot 3.4.3  
**Database:** MySQL 8.4  
**Containerization:** Docker Compose