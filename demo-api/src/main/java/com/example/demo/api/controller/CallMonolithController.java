package com.example.demo.api.controller;

import com.example.demo.infrastructure.monolith.MonolithCallerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Demo: từ dự án demo gọi sang mongo-monolith – 1 API qua REST, 1 API qua gRPC.
 * Cần chạy mongo-monolith (port 8082, gRPC 9081) và MongoDB.
 */
@RestController
@RequestMapping("/api/v1/demo")
@Tag(name = "Call Monolith", description = "Gọi sang mongo-monolith qua REST và gRPC")
public class CallMonolithController {

    private final MonolithCallerService monolithCaller;

    public CallMonolithController(MonolithCallerService monolithCaller) {
        this.monolithCaller = monolithCaller;
    }

    @GetMapping("/call-mongo-rest")
    @Operation(summary = "Gọi monolith qua REST", description = "GET http://localhost:8082/api/products")
    public ResponseEntity<Map<String, Object>> callMongoRest() {
        MonolithCallerService.RestResult r = monolithCaller.callRest();
        return ResponseEntity.status(r.getStatusCode())
                .body(Map.of(
                        "source", "REST",
                        "success", r.isSuccess(),
                        "data", r.getData() != null ? r.getData() : "",
                        "error", r.getError() != null ? r.getError() : ""));
    }

    @GetMapping("/call-mongo-grpc")
    @Operation(summary = "Gọi monolith qua gRPC", description = "gRPC ListProducts tại localhost:9081")
    public ResponseEntity<Map<String, Object>> callMongoGrpc() {
        MonolithCallerService.GrpcResult r = monolithCaller.callGrpc();
        return ResponseEntity.ok(Map.of(
                "source", "gRPC",
                "success", r.isSuccess(),
                "data", r.getData() != null ? r.getData() : "",
                "total", r.getTotal(),
                "error", r.getError() != null ? r.getError() : "",
                "code", r.getCode() != null ? r.getCode() : ""));
    }
}
