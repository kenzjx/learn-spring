package com.example.monolith.grpc;

import com.example.monolith.domain.Product;
import com.example.monolith.repository.ProductRepository;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;
import org.springframework.data.domain.PageRequest;

import java.util.stream.Collectors;

@GrpcService
public class ProductGrpcService extends ProductServiceGrpc.ProductServiceImplBase {

    private final ProductRepository productRepository;

    public ProductGrpcService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public void getProduct(GetProductRequest request, StreamObserver<ProductResponse> responseObserver) {
        productRepository.findById(request.getId())
                .map(p -> ProductResponse.newBuilder()
                        .setId(p.getId())
                        .setName(p.getName() != null ? p.getName() : "")
                        .setPrice(p.getPrice() != null ? p.getPrice() : "")
                        .build())
                .ifPresentOrElse(
                        response -> {
                            responseObserver.onNext(response);
                            responseObserver.onCompleted();
                        },
                        () -> {
                            responseObserver.onNext(ProductResponse.getDefaultInstance());
                            responseObserver.onCompleted();
                        }
                );
    }

    @Override
    public void listProducts(ListProductsRequest request, StreamObserver<ListProductsResponse> responseObserver) {
        int page = request.getPage() >= 0 ? request.getPage() : 0;
        int size = request.getSize() > 0 ? request.getSize() : 20;
        var list = productRepository.findAll(PageRequest.of(page, size));
        var products = list.getContent().stream()
                .map(p -> ProductResponse.newBuilder()
                        .setId(p.getId())
                        .setName(p.getName() != null ? p.getName() : "")
                        .setPrice(p.getPrice() != null ? p.getPrice() : "")
                        .build())
                .collect(Collectors.toList());
        responseObserver.onNext(ListProductsResponse.newBuilder()
                .addAllProducts(products)
                .setTotal((int) list.getTotalElements())
                .build());
        responseObserver.onCompleted();
    }

    @Override
    public void createProduct(CreateProductRequest request, StreamObserver<ProductResponse> responseObserver) {
        Product p = new Product(null, request.getName(), request.getPrice());
        p = productRepository.save(p);
        responseObserver.onNext(ProductResponse.newBuilder()
                .setId(p.getId())
                .setName(p.getName() != null ? p.getName() : "")
                .setPrice(p.getPrice() != null ? p.getPrice() : "")
                .build());
        responseObserver.onCompleted();
    }
}
