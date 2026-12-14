package com.example.product.server;

import com.example.product.Product;
import com.example.product.ProductListRequest;
import com.example.product.ProductListResponse;
import com.example.product.ProductRequest;
import com.example.product.ProductServiceGrpc;
import com.example.product.repository.ProductRepository;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;

import java.util.List;
import java.util.Optional;

/**
 * TODO: After defining product.proto and generating sources, extend the
 * generated ProductServiceGrpc.ProductServiceImplBase class.
 *
 * Implement the three RPC methods required by the lab handout:
 * - GetProduct: unary response; use NOT_FOUND for an unknown ID.
 * - GetAvailableProducts: return one response containing available products.
 * - StreamProducts: send available products individually to the observer.
 */
public class ProductServiceImpl extends ProductServiceGrpc.ProductServiceImplBase {

    private static final long SIMULATED_DELAY_MS = Long.getLong("simulate.delay.ms", 0L);

    private final ProductRepository repository;

    public ProductServiceImpl(ProductRepository repository) {
        this.repository = repository;
    }

    // TODO: Extend the generated service base class and override RPC methods.
    @Override
    public void getProduct(ProductRequest request, StreamObserver<Product> responseObserver) {
        try {
            if (SIMULATED_DELAY_MS > 0) {
                Thread.sleep(SIMULATED_DELAY_MS);
            }
            int productId = request.getProductId();
            Optional<Product> productOpt = repository.findById(productId);

            if (productOpt.isPresent()) {
                responseObserver.onNext(productOpt.get());
                responseObserver.onCompleted();
            } else {
                responseObserver.onError(
                        Status.NOT_FOUND
                                .withDescription("Bu ID ile ürün bulunamadı:" + productId)
                                .asRuntimeException()
                );
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            responseObserver.onError(
                    Status.CANCELLED
                            .withDescription("GetProduct işlemi sırasında istek kesildi")
                            .withCause(e)
                            .asRuntimeException()
            );
        } catch (Exception e) {
            responseObserver.onError(
                    Status.INTERNAL
                            .withDescription("Ürün getirilirken beklenmeyen bir hata oluştu: " + e.getMessage())
                            .withCause(e)
                            .asRuntimeException()
            );
        }
    }
    @Override
    public void getAvailableProducts(ProductListRequest request,
                                     StreamObserver<ProductListResponse> responseObserver) {
        try{
            List<Product> availableProducts = repository.findAvailable();
            ProductListResponse response = ProductListResponse.newBuilder()
                    .addAllProducts(availableProducts)
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (Exception e){
            responseObserver.onError(
                    Status.INTERNAL
                            .withDescription("Stoktaki ürünler alınırken hata oluşmuştur: " + e.getMessage())
                            .withCause(e)
                            .asRuntimeException()
            );
        }
    }
    @Override
    public void streamProducts (ProductListRequest request, StreamObserver<Product> responseObserver) {
        try{
            List<Product> availableProducts = repository.findAvailable();
            for(Product product : availableProducts){
                responseObserver.onNext(product);
                Thread.sleep(100);
            } responseObserver.onCompleted();
        } catch (InterruptedException e){
            Thread.currentThread().interrupt();
            responseObserver.onError(
                    Status.CANCELLED
                            .withDescription("Ürün akışı kesildi!")
                            .withCause(e)
                            .asRuntimeException()
            );
        } catch (Exception e) {
            responseObserver.onError(
                    Status.INTERNAL
                            .withDescription("Ürünler akış halinde gönderilirken bir hata oluşmuştur: " + e.getMessage())
                            .withCause(e)
                            .asRuntimeException()

            );
        }
    }

}
