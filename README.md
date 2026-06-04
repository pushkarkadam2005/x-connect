# X-Connect: Event-Driven Social Networking Platform

X-Connect is a production-grade, distributed social networking platform built using **Spring Boot** and **Spring Cloud Microservices Architecture**. The system replicates core features of a social network, such as User Authentication, Graph-based Connections, Post Creation, Redis Caching, Cloud Image Hosting, and Event-Driven Notifications.

The primary objective of this project is to demonstrate **scalability, fault isolation, loose coupling,** and **asynchronous processing** in a distributed microservices environment.

---

## 🏗️ Architecture Overview

```mermaid
flowchart TD
    Client[Postman / Client] -->|HTTP Requests| Gateway[API Gateway - Port 8080]
    
    subgraph Registry & Tracking
        Eureka[Eureka Discovery Server - Port 8761]
        Zipkin[Zipkin Distributed Tracing - Port 9411]
    end

    Gateway -->|Routes & Auth| UserSvc[User Service - Port 8081]
    Gateway -->|Routes & Auth| PostSvc[Posts Service - Port 8082]
    Gateway -->|Routes & Auth| ConnectionSvc[Connections Service - Port 9030]

    %% Databases
    UserSvc -->|Read/Write| UserDB[(User SQL DB)]
    ConnectionSvc -->|Graph Query| Neo4j[(Neo4j DB - Port 7687)]
    PostSvc -->|Cache| Redis[(Redis Cache)]
    
    %% Feign Client (Synchronous)
    PostSvc -->|Feign Client| ConnectionSvc
    PostSvc -->|Feign Client| UploadSvc[Uploader Service - Port 9050]
    UploadSvc -->|Uploads| Cloudinary[Cloudinary Cloud Storage]

    %% Event-Driven (Asynchronous)
    UserSvc -->|Publish: user_created| Kafka[[Kafka Message Broker]]
    PostSvc -->|Publish: post_created / post_liked| Kafka
    
    Kafka -->|Consume: user_created| ConnectionSvc
    Kafka -->|Consume: post_created / post_liked| NotificationSvc[Notification Service - Port 9040]
    
    NotificationSvc -->|Save| NotifDB[(Notification Postgres DB)]

    %% Connections to Eureka/Zipkin
    UserSvc -.-> Eureka
    PostSvc -.-> Eureka
    ConnectionSvc -.-> Eureka
    NotificationSvc -.-> Eureka
    UploadSvc -.-> Eureka
```

---

## 🛠️ Technology Stack

* **Core Framework**: Java 21, Spring Boot 3.x, Spring Cloud
* **Service Discovery**: Netflix Eureka
* **API Gateway**: Spring Cloud Gateway (JWT-based Stateless Authorization)
* **Databases**:
  * **Neo4j** (Graph Database for social connections)
  * **PostgreSQL / MySQL** (Relational storage for users/notifications)
  * **Redis** (In-memory caching for post feeds)
* **Message Broker**: Apache Kafka (Event-Driven Notifications & user provisioning)
* **Cloud Storage**: Cloudinary (Image & File Hosting)
* **Distributed Tracing**: Micrometer Tracing & Zipkin (End-to-End Tracing)
* **DevOps**: Docker (Jib Containerization), Kubernetes (Orchestration & Routing)

---

## 📦 Microservices Breakdown

1. **DiscoverServer (Port 8761)**: Eureka Registry for service registration and routing lookup.
2. **APIGateway (Port 8080)**: Central entry point, performs JWT token validation and forwards request headers (`X-User-Id`).
3. **userService (Port 8081)**: Manages sign-up, login, password encryption (BCrypt), and publishes registration events.
4. **ConnectionsService (Port 9030)**: Manages connection workflows (sending, accepting, rejecting requests) in Neo4j.
5. **postsService (Port 8082)**: Manages post creation/feed retrievals and post liking. Powered by Redis Caching.
6. **uploader-service (Port 9050)**: Integrates with Cloudinary for handling media attachment uploads.
7. **notification-service (Port 9040)**: Consumes Kafka events in the background and logs/saves user notifications.

---

## 🚀 Getting Started

### Prerequisites
* Java 21 JDK
* Maven 3.x
* Docker & Docker Desktop

### 1. Spin up Backing Services
Ensure your databases, brokers, and tracking servers are running:
* **Kafka** (Port `9092`)
* **Neo4j** (Port `7687` Bolt / `7474` HTTP, Credentials: `neo4j/password`)
* **PostgreSQL** (Port `5433`, Credentials: `postgres/123456789`)
* **Redis** (Port `6379`)
* **Zipkin** (Port `9411`)

### 2. Start the Microservices
Navigate into each microservice directory and run:
```bash
.\mvnw.cmd spring-boot:run
```
Start them in the following order:
1. `DiscoverServer` (Eureka)
2. `APIGateway`
3. `userService`
4. `ConnectionsService`
5. `postsService`
6. `uploader-service`
7. `notification-service`

---

## 🧪 Testing with Postman

1. Import the Postman Collection file located in the root directory: [X-Connect_API.postman_collection.json](./X-Connect_API.postman_collection.json).
2. Configure your environment variables in Postman (default `baseUrl` is `http://localhost:8080/api/v1`).
3. Run the sign-up, login, connections, and posts flows!
