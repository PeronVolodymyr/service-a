# service-a

Quarkus caller service for the two-service HTTP reference implementation. Service A calls Service B over HTTP and returns a combined result. This repository owns **application code, tests, and image build**. Kubernetes manifests, ArgoCD, and tag promotion live in the sibling [gitops](../gitops) repo.

## Prerequisites

- JDK 21
- Maven Wrapper is included (`./mvnw`) — no system Maven required
- For local end-to-end calls: a running [service-b](../service-b) on port 8080

## Run locally

Service A listens on **8081** in dev mode so it can run next to Service B on 8080.

```bash
# terminal 1 — service-b
cd ../service-b && ./mvnw quarkus:dev

# terminal 2 — service-a
./mvnw quarkus:dev
```

Dev UI: http://localhost:8081/q/dev/

## API contract

### `GET /api/v1/aggregate`

Calls Service B `GET /api/v1/info` and returns a combined JSON payload.

```bash
curl http://localhost:8081/api/v1/aggregate
```

Success example:

```json
{
  "service": "service-a",
  "message": "Hello from Service A",
  "serviceB": {
    "service": "service-b",
    "message": "Hello from Service B",
    "timestamp": "2026-11-24T21:00:00Z"
  }
}
```

If Service B is slow or unavailable (after timeout and retries), the response is **503**:

```json
{
  "error": "SERVICE_B_UNAVAILABLE",
  "message": "Service B did not respond successfully"
}
```



### Correlation ID

Send `X-Correlation-Id` to correlate logs across services. Service A echoes it on the response and forwards it to Service B. If omitted or invalid, Service A generates a UUID.

```bash
curl -i -H 'X-Correlation-Id: demo-1' http://localhost:8081/api/v1/aggregate
```

Logs include `correlationId=...` via MDC.

### Service B URL

Configured (not hardcoded) as:

```properties
quarkus.rest-client.service-b.url=http://localhost:8080
```

Override for other environments (later: Kubernetes DNS such as `http://service-b:8080`).

## Health (SmallRye Health)

| Endpoint | Role |
|----------|------|
| `/q/health/live` | Liveness |
| `/q/health/ready` | Readiness |
| `/q/health` | Aggregated |

Readiness does **not** depend on Service B. Service A stays ready so it can return the documented 503 when B is down.

```bash
curl http://localhost:8081/q/health/ready
```

## Tests

Unit/integration-style tests stub Service B with WireMock (no running Service B required):

```bash
./mvnw test
```

## Package

```bash
./mvnw package
```

JVM runner: `java -jar target/quarkus-app/quarkus-run.jar`

## Container image

Build and push an **immutable** tag to the local k3d registry (cluster must already be up via `gitops` `./scripts/cluster-up.sh`):

```bash
./scripts/build-and-push.sh 0.1.0
```

Override registry if needed: `REGISTRY=k3d-quarkus-registry.localhost:5001 ./scripts/build-and-push.sh 0.1.0`

Promotion (Kustomize `newTag` bump + ArgoCD sync) is done from [gitops](../gitops), not here.

## Design notes

See [docs/adr/0001-service-a-caller-and-resilience.md](docs/adr/0001-service-a-caller-and-resilience.md).
