# Demo – Clean Architecture (Multi-module)

Cấu trúc multi-module theo Clean Architecture.

## Modules

| Module | Mô tả |
|--------|--------|
| **demo-domain** | Domain entities (POJO), repository ports – không phụ thuộc framework |
| **demo-application** | Use cases (interfaces), DTOs – phụ thuộc domain |
| **demo-infrastructure** | JPA, Security, OAuth2, WebSocket, Batch, Quartz, adapters – triển khai ports |
| **demo-api** | Spring Boot main, REST controllers, OpenAPI, tài nguyên – entry point |

## Chạy ứng dụng

```bash
cd demo-api
mvn spring-boot:run
```

Hoặc từ root:

```bash
mvn -pl demo-api spring-boot:run
```

## Build toàn bộ

```bash
mvn clean install
```

## Luồng phụ thuộc

```
demo-api → demo-infrastructure → demo-application → demo-domain
```

- **API** gọi use case (interfaces) và config web.
- **Infrastructure** triển khai repository ports, use cases, Security, JPA, OAuth2, v.v.
- **Application** định nghĩa DTOs và use case interfaces.
- **Domain** chỉ chứa model và port (interface), không phụ thuộc Spring/JPA.

## API versioning & resilience

- **Versioning:** REST API dùng prefix `/api/v1/` (ví dụ `/api/v1/employees`, `/api/v1/auth/login`).
- **Validation:** Bean Validation trên DTO (EmployeeCreateRequest, EmployeeUpdateRequest, LoginRequest) với message tiếng Việt; lỗi trả về qua `RestExceptionHandler`.
- **Gọi monolith:** Khi gọi mongo-monolith (REST/gRPC) có **Resilience4j**: retry (3 lần), circuit breaker, rate limit (20/giây), timeout (connect 3s, read 5s cho REST). Cấu hình trong `application.yml` (resilience4j.*, app.monolith.*).

## Metrics (Prometheus + Grafana)

- **docker-compose:** Chạy `docker compose up -d` sẽ có **Prometheus** (port 9090) và **Grafana** (port 3000, login `admin`/`admin`). Prometheus scrape demo app tại `host.docker.internal:8080/actuator/prometheus`.
- **Demo app:** Actuator + Micrometer Prometheus: `/actuator/health`, `/actuator/prometheus`, `/actuator/metrics`. Custom metrics: `monolith.calls.total` (counter), `monolith.calls` (timer) khi gọi monolith REST/gRPC.
- **Grafana:** Datasource Prometheus đã provision sẵn; có thể tạo dashboard với metric `monolith_calls_total`, `http_server_requests_seconds_count`, v.v.
