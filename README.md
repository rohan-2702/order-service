<div align="center">

# 🛒 order-service

**A Spring Boot microservice that accepts orders after checking stock with [inventory-service](https://github.com/rohan-2702/inventory-service).**

![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2.0-6DB33F?logo=springboot&logoColor=white)
![Maven](https://img.shields.io/badge/build-Maven-C71A36?logo=apachemaven)
![Port](https://img.shields.io/badge/port-8081-blue)
![Architecture](https://img.shields.io/badge/architecture-microservices-purple)

[Architecture](#-architecture) •
[Quick start](#-quick-start) •
[API](#-api) •
[Try it](#-try-it-yourself) •
[Configuration](#-configuration) •
[Project layout](#-project-layout) •
[Contributing](#-contributing)

</div>

---

## 📖 What is this?

`order-service` is one of the services in a small **distributed backend system** built as microservices. Each service:

- is its own Spring Boot app with its **own repository, build and port**
- owns **one business capability**
- talks to the other services over **HTTP/REST**, never through a shared database or shared code

| Service | Responsibility | Port | Repo |
|---|---|---|---|
| 🛒 **order-service** *(this repo)* | Takes order requests and decides `ACCEPTED` / `REJECTED` | `8081` | [order-service](https://github.com/rohan-2702/order-service) |
| 📦 **inventory-service** | Knows how much stock each product has | `8082` | [inventory-service](https://github.com/rohan-2702/inventory-service) |

---

## 🏗 Architecture

```mermaid
flowchart LR
    C([👤 Client<br/>curl / Postman / UI])

    subgraph OS["🛒 order-service :8081"]
        direction TB
        OC[OrderController<br/><code>POST /api/orders</code>]
        SV[OrderService<br/><i>business rules</i>]
        IC[InventoryClient<br/><i>RestClient</i>]
        OC --> SV --> IC
    end

    subgraph IS["📦 inventory-service :8082"]
        direction TB
        IVC[InventoryController<br/><code>GET /api/inventory/check</code>]
        IVS[InventoryService<br/><i>stock map</i>]
        IVC --> IVS
    end

    C -- "JSON order" --> OC
    IC -- "HTTP GET<br/>connect 2s / read 3s timeout" --> IVC
```

### 🔄 What happens when you place an order

```mermaid
sequenceDiagram
    autonumber
    actor Client
    participant Order as 🛒 order-service
    participant Inv as 📦 inventory-service

    Client->>Order: POST /api/orders {productId, quantity}
    Order->>Inv: GET /api/inventory/check?productId=…&quantity=…
    Inv-->>Order: true / false

    alt in stock (true)
        Order-->>Client: 200 { status: "ACCEPTED" }
    else out of stock (false)
        Order-->>Client: 200 { status: "REJECTED" }
    end
```

### 🧠 Decision logic

```mermaid
flowchart TD
    A[Order received] --> B{inventory-service<br/>reachable?}
    B -- No / timeout --> E[💥 500 error]
    B -- Yes --> C{quantity > 0<br/>AND stock ≥ quantity?}
    C -- Yes --> D[✅ ACCEPTED]
    C -- No --> R[❌ REJECTED]
```

---

## 🚀 Quick start

### Prerequisites

- **Java 21**
- Nothing else: the Maven wrapper (`./mvnw`) downloads Maven for you

### 1. Start inventory-service first (port 8082)

```bash
git clone https://github.com/rohan-2702/inventory-service.git
cd inventory-service
./mvnw spring-boot:run
```

### 2. Start order-service (port 8081)

```bash
git clone https://github.com/rohan-2702/order-service.git
cd order-service
./mvnw spring-boot:run
```

> [!IMPORTANT]
> order-service calls inventory-service on **every** order. If inventory-service isn't running, every order fails with a `500`.

<details>
<summary><b>🪟 On Windows?</b></summary>

Use `mvnw.cmd` instead of `./mvnw`:

```bat
mvnw.cmd spring-boot:run
```
</details>

<details>
<summary><b>📦 Build a runnable JAR instead</b></summary>

```bash
./mvnw clean package
java -jar target/order-service-0.0.1-SNAPSHOT.jar
```
</details>

---

## 📡 API

### `POST /api/orders`

Places an order for one product.

**Request body**

| Field | Type | Description |
|---|---|---|
| `productId` | `number` | ID of the product to order |
| `quantity` | `number` | How many units you want |

```json
{ "productId": 101, "quantity": 2 }
```

**Response body**

| Field | Type | Description |
|---|---|---|
| `productId` | `number` | Same as in the request |
| `quantity` | `number` | Same as in the request |
| `status` | `string` | `ACCEPTED` or `REJECTED` |
| `message` | `string` | Explanation for people to read |

<details>
<summary><b>✅ Example: accepted</b></summary>

```json
{
  "productId": 101,
  "quantity": 2,
  "status": "ACCEPTED",
  "message": "Order accepted successfully"
}
```
</details>

<details>
<summary><b>❌ Example: rejected</b></summary>

```json
{
  "productId": 104,
  "quantity": 1,
  "status": "REJECTED",
  "message": "Order rejected"
}
```
</details>

---

## 🧪 Try it yourself

inventory-service starts with this demo stock (held in memory, reset on every restart):

| Product ID | Stock | Try ordering… | Result |
|:---:|:---:|---|:---:|
| `101` | 10 | 2 | ✅ ACCEPTED |
| `102` | 20 | 25 | ❌ REJECTED (not enough) |
| `103` | 50 | 50 | ✅ ACCEPTED (exactly all of it) |
| `104` | 0 | 1 | ❌ REJECTED (out of stock) |
| `105` | 100 | 0 | ❌ REJECTED (quantity must be > 0) |
| `999` | — | 1 | ❌ REJECTED (unknown product) |

Copy and paste these with both services running:

```bash
# ✅ Accepted
curl -s -X POST http://localhost:8081/api/orders \
  -H "Content-Type: application/json" \
  -d '{"productId": 101, "quantity": 2}'

# ❌ Rejected: out of stock
curl -s -X POST http://localhost:8081/api/orders \
  -H "Content-Type: application/json" \
  -d '{"productId": 104, "quantity": 1}'

# 🔍 Ask inventory-service directly
curl -s "http://localhost:8082/api/inventory/check?productId=101&quantity=2"
```

<details>
<summary><b>🧯 Troubleshooting</b></summary>

| Symptom | Likely cause | Fix |
|---|---|---|
| `500` on every order | inventory-service is down or unreachable | Start it on port `8082`, or check `inventory.service.base-url` |
| `500` after about 3 seconds | inventory-service is too slow (read timeout) | Check inventory-service logs |
| `500` when `productId` is missing | inventory-service needs `productId` and returns `400`, which order-service passes on as an error | Always send `productId` |
| `Port 8081 already in use` | Another app is using the port | Stop it, or set `server.port` |
</details>

---

## 🔧 Configuration

Set in [`src/main/resources/application.properties`](src/main/resources/application.properties):

| Property | Default | What it does |
|---|---|---|
| `server.port` | `8081` | Port order-service listens on |
| `inventory.service.base-url` | `http://localhost:8082` | Where to find inventory-service |

The HTTP client to inventory-service uses a **2 s connect timeout** and a **3 s read timeout** (see [`RestClientConfig`](src/main/java/com/example/order_service/config/RestClientConfig.java)).

<details>
<summary><b>Override without editing files</b></summary>

Spring Boot reads environment variables and command-line arguments:

```bash
# environment variable
INVENTORY_SERVICE_BASEURL=http://inventory:8082 ./mvnw spring-boot:run

# command-line argument
./mvnw spring-boot:run -Dspring-boot.run.arguments="--server.port=9091"
```
</details>

---

## 🗂 Project layout

```text
src/main/java/com/example/order_service/
├── OrderServiceApplication.java   # Spring Boot entry point
├── controller/
│   └── OrderController.java       # REST endpoint: POST /api/orders
├── service/
│   └── OrderService.java          # Business rule: accept or reject
├── client/
│   └── InventoryClient.java       # HTTP calls to inventory-service
├── config/
│   └── RestClientConfig.java      # RestClient bean + timeouts
└── dto/
    ├── OrderRequest.java          # Incoming JSON (record)
    └── OrderResponse.java         # Outgoing JSON (record)
```

Layers depend in one direction only: **controller → service → client**.

---

## 🛠 Tech stack

| | |
|---|---|
| **Language** | Java 21 (records) |
| **Framework** | Spring Boot 4.2 (Spring MVC) |
| **Service-to-service calls** | Spring `RestClient` (synchronous HTTP) |
| **Build** | Maven, through the wrapper |
| **CI** | GitHub Actions: [PR source check](.github/workflows/pr-source-check.yml) |
| **Code quality** | [Qodana](qodana.yaml) |

---

## 🤝 Contributing

1. Create a branch from `main` (for example `dev` or a ticket name). **Don't open a PR from `main` itself.**
2. Push the branch to this repo. PRs from forks are rejected.
3. Open a pull request into `main`.
4. The **PR source check** workflow validates where the PR comes from, and [CODEOWNERS](.github/CODEOWNERS) requests the review.

```mermaid
gitGraph
    commit id: "main"
    branch dev
    checkout dev
    commit id: "your change"
    commit id: "more work"
    checkout main
    merge dev id: "PR merged ✅"
```

---

## 🗺 Roadmap ideas

- [ ] Persist orders in a database (each service gets its own)
- [ ] Return proper HTTP errors (e.g. `503`) when inventory-service is down
- [ ] Validate input (`productId` required, `quantity > 0`) with Bean Validation
- [ ] Resilience: retries / circuit breaker (Resilience4j)
- [ ] Service discovery + API gateway
- [ ] Docker Compose to start all services with one command
- [ ] OpenAPI / Swagger UI for the API
