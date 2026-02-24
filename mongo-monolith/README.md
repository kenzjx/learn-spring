# mongo-monolith

Monolith đơn giản dùng MongoDB, expose REST + gRPC.

- **REST**: port 8082, ví dụ `GET/POST http://localhost:8082/api/products`
- **gRPC**: port 9081 (ProductService: GetProduct, ListProducts, CreateProduct)
- **MongoDB**: database `monolith`, collection `products`

## Chạy

1. MongoDB: `docker compose up -d` (từ thư mục gốc) hoặc MongoDB local trên `localhost:27017`.
2. Build: từ thư mục gốc `mvn install -pl mongo-monolith-api,mongo-monolith -am`.
3. Chạy: `mvn -pl mongo-monolith spring-boot:run`.

Từ dự án **demo** (port 8080) có thể gọi sang monolith:
- REST: `GET http://localhost:8080/api/demo/call-mongo-rest` → gọi `GET http://localhost:8082/api/products`.
- gRPC: `GET http://localhost:8080/api/demo/call-mongo-grpc` → gọi gRPC ListProducts tại `localhost:9081`.
