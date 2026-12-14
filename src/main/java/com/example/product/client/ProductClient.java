package com.example.product.client;

import com.example.product.*;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;

import java.util.Iterator;
import java.util.List;
import java.util.concurrent.TimeUnit;
/**
 * TODO: Connect to localhost:9090 using a ManagedChannel and generated stub(s).
 * Implement the unary calls, NOT_FOUND handling, a two-second deadline,
 * server-streaming consumption and graceful channel shutdown.
 */
public class ProductClient {

    public static final String HOST = "localhost";
    public static final int PORT = 9090;

    public static void main(String[] args) throws Exception {
        // TODO: Create ManagedChannel.
        ManagedChannel channel = ManagedChannelBuilder
                .forAddress(HOST, PORT)
                .usePlaintext()
                .build();
        try {
            // TODO: Create generated blocking/asynchronous stub(s).
            ProductServiceGrpc.ProductServiceBlockingStub blockingStub =
                    ProductServiceGrpc.newBlockingStub(channel);

            // TODO: Test GetProduct and GetAvailableProducts.
            for (int id : List.of(101, 103, 105)) {
                Product product = blockingStub.getProduct(
                        ProductRequest.newBuilder().setProductId(id).build()
                );
                printProduct(product);
            }
            ProductListResponse availableResponse = blockingStub.getAvailableProducts(
                    ProductListRequest.newBuilder().build()
            );
            for (Product product : availableResponse.getProductsList()) {
                printProduct(product);
            }
            // TODO: Test NOT_FOUND and withDeadlineAfter(2, TimeUnit.SECONDS).
            try {
                blockingStub.getProduct(
                        ProductRequest.newBuilder().setProductId(999).build()
                );
            } catch (StatusRuntimeException e) {
                System.out.println("Olmayan ürün ID (999) için beklenen hata yakalandı:");
                System.out.println("  Durum Kodu : " + e.getStatus().getCode());
                System.out.println("  Açıklama   : " + e.getStatus().getDescription());
                if (e.getStatus().getCode() == Status.Code.NOT_FOUND) {
                    System.out.println("  Doğrulama  : Durum kodu NOT_FOUND");
                }
            }
            try {
                Product productWithDeadline = blockingStub
                        .withDeadlineAfter(2, TimeUnit.SECONDS)
                        .getProduct(ProductRequest.newBuilder().setProductId(101).build());
                System.out.println("İstek 2 saniyelik süre sınırı içinde tamamlandı:");
                printProduct(productWithDeadline);
            } catch (StatusRuntimeException e) {
                System.out.println("İstek şu durum kodu ile başarısız oldu: " + e.getStatus().getCode());
                if (e.getStatus().getCode() == Status.Code.DEADLINE_EXCEEDED) {
                    System.out.println("  Doğrulama  : DEADLINE_EXCEEDED durumu yakalandı");
                }
            }
            // TODO: Consume StreamProducts and display products as they arrive.
            Iterator<Product> streamIterator = blockingStub.streamProducts(
                    ProductListRequest.newBuilder().build()
            );
            while (streamIterator.hasNext()) {
                Product streamedProduct = streamIterator.next();
                System.out.print("[Akıştan Gelen] ");
                printProduct(streamedProduct);
            }
            System.out.println("Ürün akışı tamamlandı.");

            ProductRequest request = ProductRequest.newBuilder()
                    .setProductId(150)
                    .build();
            byte[] data = request.toByteArray();
            StringBuilder hexOutput = new StringBuilder();
            for (byte value : data) {
                hexOutput.append(String.format("%02X ", value & 0xFF));
            }
            System.out.println("Serileştirilmiş ProductRequest(150) hex çıktısı: " + hexOutput.toString().trim());

            ProductRequest decoded = ProductRequest.parseFrom(data);
            System.out.println("Geri çözülen (deserialized) productId: " + decoded.getProductId());

        } finally {
            // TODO: Shut down the channel in a finally block.
            channel.shutdown().awaitTermination(5, TimeUnit.SECONDS);
            System.out.println("Kanal düzgün bir şekilde kapatılmıştır");
        }
    }
        private static void printProduct(Product product) {
            System.out.printf(
                    "Ürün[id=%d, ad='%s', kategori='%s', fiyat=$%.2f, stokta=%b, puan=%.1f, açıklama='%s']%n",
                    product.getProductId(),
                    product.getName(),
                    product.getCategory(),
                    product.getPrice(),
                    product.getAvailable(),
                    product.getRating(),
                    product.getDescription()
            );
    }
}

