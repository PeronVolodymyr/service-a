# ADR 0001: Service A caller and resilience

## Status

Accepted

## Context

Service A is the HTTP caller in a two-Quarkus-service reference. This iteration ships application code only (no Kubernetes/ArgoCD). We need a stable aggregate API, an externalized client to Service B, defined behavior when B is slow or down, health endpoints for future probes, and correlation across both services. Tests must cover the client failure path without a running Service B.

## Decisions

### API: `GET /api/v1/aggregate`

Returns `{ service, message, serviceB }` on success. The `service` field comes from `quarkus.application.name`. The nested `serviceB` object mirrors Service B’s `GET /api/v1/info` payload.

### REST client: MicroProfile Rest Client + config URL

`ServiceBClient` is registered with `configKey = service-b`. The base URL is `quarkus.rest-client.service-b.url` (default `http://localhost:8080`). Java code never hardcodes the host. Kubernetes Service DNS (e.g. `http://service-b:8080`) will be supplied via config/overlays later.

### Client package layout (one remote service per subpackage)

Outbound integrations live under `com.example.servicea.client.<remote>` (e.g. `client.serviceb` for the Rest Client interface, DTO, and CDI service with fault tolerance). Shared cross-cutting pieces such as `CorrelationClientHeadersFactory` stay in `client`. A second callee would add `client.servicec` without mixing types in one flat package.

### Resilience: timeout, retry, then 503

`ServiceBService#fetchInfo()` uses:

- `@Timeout(1000ms)`
- `@Retry(maxRetries = 2, delay = 200ms)` plus SmallRye `@ExponentialBackoff(factor = 2, maxDelay = 2000ms)` — **3 attempts total**, delays 200ms then 400ms
- `@Fallback` → throws `ServiceAException(SERVICE_B_UNAVAILABLE)` → mapper returns HTTP **503**

`@ExponentialBackoff` is a SmallRye extension (standard `@Retry` alone is fixed delay).

### Errors: enum catalog + exception + mapper

Same idea as a Spring `UserServiceError` / `UserServiceException` pair, adjusted for Quarkus:

- `ServiceAError` **enum** (message format, `Response.Status`) — enum name is the client-facing error id (no separate opaque codes)
- `ServiceAException` carries the catalog entry (optional format args + cause)
- `ServiceAExceptionMapper` (`@Provider`) builds the JSON body — resources return the success type and do not assemble error `Response`s

Wire body: `ErrorResponse(error, message)`.

No soft 200 with a null `serviceB`. No circuit breaker in this iteration. Scaling Service B to 0 in-cluster later exercises the same path WireMock already covers in tests.

### Health: `quarkus-smallrye-health` only; readiness not gated on B

Default liveness/readiness are enough for Service A to accept traffic. Gating readiness on Service B would hide the documented 503 behavior and fight the “scale B to 0” demo. Hand-written `/health` resources are avoided so future Kubernetes probes stay on MicroProfile Health paths.

### Correlation: `X-Correlation-Id` + MDC + outbound headers

Same inbound filter rules as Service B (`CorrelationIdFilter`). `CorrelationClientHeadersFactory` copies the MDC value onto outbound Rest Client calls so Service B logs the same id. OpenTelemetry remains deferred.

### Tests: WireMock

`WireMockTestResource` starts a dynamic-port WireMock and sets `quarkus.rest-client.service-b.url`. Tests cover success, HTTP 500, and response delay exceeding the timeout — without requiring Service B.

### Dev ports

`%dev.quarkus.http.port=8081` so Service A and Service B can run together locally.

### Infra deferred

Cluster, registry, ArgoCD Applications, overlays, and image tag promotion stay out of this repository until a later iteration.

## Consequences

- Operators override `quarkus.rest-client.service-b.url` per environment.
- Deployments should probe `/q/health/live` and `/q/health/ready` on Service A without depending on B.
- Engineers can verify the failure path with `./mvnw test` or by stopping Service B while calling `/api/v1/aggregate`.
