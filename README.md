# Temporal + Spring Boot learning demo

This repository runs a small **order fulfillment** workflow on a local Temporal cluster and exposes **REST endpoints** to start workflows, **query** status, and send a **cancel** signal. Conceptual documentation lives in **Javadoc** and `package-info.java` files in the source tree.

## Prerequisites

- **Java 17+** and **Maven**
- **Podman** (or Docker) with Compose support: `podman compose version`

## 1. Start Temporal (PostgreSQL + Elasticsearch + Server + UI)

From the repo root:

```bash
podman compose up -d
```

| Service      | Host port | Purpose                                      |
|-------------|-----------|----------------------------------------------|
| Temporal    | **7233**  | gRPC Frontend — Spring Boot connects here   |
| Temporal UI | **8080**  | Web UI for workflows and histories          |

Default namespace: **`default`** (matches `spring.temporal.namespace`).

Stop the stack:

```bash
podman compose down
```

## 2. Run the Spring Boot app

The application listens on **8081** by default (`server.port` in `application.yml`) so it does not collide with Temporal UI on 8080.

```bash
export TEMPORAL_ADDRESS=127.0.0.1:7233   # optional; this is already the default
mvn spring-boot:run
```

## 3. Try the REST API

**Start a workflow** (Temporal Workflow Id auto-generated):

```bash
curl -sS -X POST http://localhost:8081/api/demo-orders \
  -H 'Content-Type: application/json' \
  -d '{
    "order": {
      "orderId": "business-order-123",
      "itemId": "SKU-001",
      "quantity": 2,
      "amountCents": 999
    }
  }'
```

**Start with a fixed Workflow Id** (second call returns HTTP 409 — idempotent “already started” semantics):

```bash
curl -sS -X POST http://localhost:8081/api/demo-orders \
  -H 'Content-Type: application/json' \
  -d '{
    "temporalWorkflowId": "my-fixed-workflow-id",
    "order": {
      "orderId": "business-order-456",
      "itemId": "SKU-002",
      "quantity": 1,
      "amountCents": 500
    }
  }'
```

**Query status** (replace `{workflowId}` with the value from the start response):

```bash
curl -sS http://localhost:8081/api/demo-orders/{workflowId}/status
```

**Request cancellation** (cooperative: workflow stops scheduling new activities after it observes the signal):

```bash
curl -sS -X POST http://localhost:8081/api/demo-orders/{workflowId}/cancel
```

## 4. Smoke verification

1. After `POST /api/demo-orders`, open **http://localhost:8080**, find the Workflow Id, and confirm the history shows **activity retries** on `processPayment` (first attempt fails by design).
2. Call `GET .../status` repeatedly while the run progresses; `stepsCompleted` should grow until `phase` is `COMPLETED`.
3. Optional: start a workflow, send **cancel** quickly, and confirm status shows cancellation before `COMPLETED`.

## Version alignment

- **Server image:** `temporalio/auto-setup:1.29.5` (see `compose.yaml`)
- **Java SDK:** `io.temporal` **1.29.0** via `temporal-bom` in `pom.xml`
