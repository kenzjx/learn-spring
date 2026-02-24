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
