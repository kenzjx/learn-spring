package com.example.demo.infrastructure.monolith;

import com.example.monolith.grpc.*;
import io.grpc.StatusRuntimeException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimit.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

/**
 * Gọi sang mongo-monolith: REST + gRPC với Resilience4j (retry, circuit breaker, rate limit).
 * RestTemplate dùng timeout (connect/read) từ MonolithClientConfig.
 * Metrics: counter + timer cho Prometheus/Grafana.
 */
@Service
public class MonolithCallerService {

    private final RestTemplate restTemplate;
    private final String restBaseUrl;
    private final ProductServiceGrpc.ProductServiceBlockingStub grpcStub;
    private final MeterRegistry meterRegistry;

    public MonolithCallerService(
            @Qualifier("monolithRestTemplate") RestTemplate monolithRestTemplate,
            @Value("${app.monolith.rest.base-url:http://localhost:8082}") String restBaseUrl,
            @GrpcClient("monolith") ProductServiceGrpc.ProductServiceBlockingStub monolithGrpcStub,
            MeterRegistry meterRegistry) {
        this.restTemplate = monolithRestTemplate;
        this.restBaseUrl = restBaseUrl.endsWith("/") ? restBaseUrl : restBaseUrl + "/";
        this.grpcStub = monolithGrpcStub;
        this.meterRegistry = meterRegistry;
    }

    /**
     * Gọi monolith qua REST. Có retry (3 lần), circuit breaker, rate limit (20/giây).
     */
    @CircuitBreaker(name = "monolith", fallbackMethod = "callRestFallback")
    @Retry(name = "monolith")
    @RateLimiter(name = "monolith")
    public RestResult callRest() {
        Timer.Sample sample = Timer.start(meterRegistry);
        try {
            ResponseEntity<List<Map<String, Object>>> resp = restTemplate.exchange(
                restBaseUrl + "api/products",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<Map<String, Object>>>() {});
            List<Map<String, Object>> body = resp.getBody();
            RestResult result = RestResult.ok(body != null ? body : List.of());
            sample.stop(meterRegistry.timer("monolith.calls", "type", "rest", "outcome", "success"));
            meterRegistry.counter("monolith.calls.total", "type", "rest", "outcome", "success").increment();
            return result;
        } catch (Exception e) {
            sample.stop(meterRegistry.timer("monolith.calls", "type", "rest", "outcome", "failure"));
            throw e;
        }
    }

    @SuppressWarnings("unused")
    public RestResult callRestFallback(Throwable t) {
        meterRegistry.counter("monolith.calls.total", "type", "rest", "outcome", "fallback").increment();
        return RestResult.fail(-1, "Fallback: " + (t != null ? t.getMessage() : "circuit open or rate limited"));
    }

    /**
     * Gọi monolith qua gRPC. Có retry, circuit breaker, rate limit.
     */
    @CircuitBreaker(name = "monolith", fallbackMethod = "callGrpcFallback")
    @Retry(name = "monolith")
    @RateLimiter(name = "monolith")
    public GrpcResult callGrpc() {
        Timer.Sample sample = Timer.start(meterRegistry);
        try {
            ListProductsResponse resp = grpcStub.listProducts(
                    ListProductsRequest.newBuilder().setPage(0).setSize(10).build());
            List<ProductResponse> list = resp.getProductsList();
            GrpcResult result = GrpcResult.ok(list.stream()
                    .map(p -> Map.<String, Object>of(
                            "id", p.getId(),
                            "name", p.getName(),
                            "price", p.getPrice()))
                    .toList(), resp.getTotal());
            sample.stop(meterRegistry.timer("monolith.calls", "type", "grpc", "outcome", "success"));
            meterRegistry.counter("monolith.calls.total", "type", "grpc", "outcome", "success").increment();
            return result;
        } catch (Exception e) {
            sample.stop(meterRegistry.timer("monolith.calls", "type", "grpc", "outcome", "failure"));
            throw e;
        }
    }

    @SuppressWarnings("unused")
    public GrpcResult callGrpcFallback(Throwable t) {
        meterRegistry.counter("monolith.calls.total", "type", "grpc", "outcome", "fallback").increment();
        return GrpcResult.fail("FALLBACK", t != null ? t.getMessage() : "circuit open or rate limited");
    }

    public static class RestResult {
        private final boolean success;
        private final int statusCode;
        private final Object data;
        private final String error;

        public static RestResult ok(Object data) {
            return new RestResult(true, 200, data, null);
        }

        public static RestResult fail(int statusCode, String error) {
            return new RestResult(false, statusCode, null, error);
        }

        private RestResult(boolean success, int statusCode, Object data, String error) {
            this.success = success;
            this.statusCode = statusCode;
            this.data = data;
            this.error = error;
        }

        public boolean isSuccess() { return success; }
        public int getStatusCode() { return statusCode; }
        public Object getData() { return data; }
        public String getError() { return error; }
    }

    public static class GrpcResult {
        private final boolean success;
        private final Object data;
        private final int total;
        private final String code;
        private final String error;

        public static GrpcResult ok(Object data, int total) {
            return new GrpcResult(true, data, total, null, null);
        }

        public static GrpcResult fail(String code, String error) {
            return new GrpcResult(false, null, 0, code, error);
        }

        private GrpcResult(boolean success, Object data, int total, String code, String error) {
            this.success = success;
            this.data = data;
            this.total = total;
            this.code = code;
            this.error = error;
        }

        public boolean isSuccess() { return success; }
        public Object getData() { return data; }
        public int getTotal() { return total; }
        public String getCode() { return code; }
        public String getError() { return error; }
    }
}
