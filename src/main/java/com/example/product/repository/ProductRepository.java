package com.example.product.repository;

import com.example.product.Product;

import java.util.*;

/**
 * TODO: Implement an in-memory repository containing at least seven products.
 * Include several categories and both available and unavailable products.
 *
 * After completing product.proto, import the generated Product message and
 * implement the methods below.
 */
public class ProductRepository {

    // TODO: Store products in an appropriate collection.
    private final Map<Integer, Product> products = new LinkedHashMap<>();

    public ProductRepository() {
        addProduct(Product.newBuilder()
                .setProductId(101)
                .setName("Wireless Noise-Canceling Kulaklık")
                .setDescription("Aktif gürültü engelleme özellikli kulak üstü Bluetooth kulaklık")
                .setPrice(129.99)
                .setAvailable(true)
                .setCategory("Electronics")
                .setRating(4.7f)
                .build());

        addProduct(Product.newBuilder()
                .setProductId(102)
                .setName("USB-C")
                .setDescription("Çoklu bağlantısı olan bir USB-C")
                .setPrice(56.50)
                .setAvailable(false)
                .setCategory("Electronics")
                .setRating(4.4f)
                .build());

        addProduct(Product.newBuilder()
                .setProductId(103)
                .setName("Yazılım Mimarisi")
                .setDescription("Yazılım yapısı ve tasarımı için uygulamalı mimari kılavuzu")
                .setPrice(45.00)
                .setAvailable(true)
                .setCategory("Books")
                .setRating(4.6f)
                .build());

        addProduct(Product.newBuilder()
                .setProductId(104)
                .setName("Proje Yönetimi")
                .setDescription("Proje Yönetimi hakkında bilgilendirici içerikler içeren kullanma kılavuzu")
                .setPrice(25.00)
                .setAvailable(true)
                .setCategory("Books")
                .setRating(4.9f)
                .build());
        addProduct(Product.newBuilder()
                .setProductId(105)
                .setName("Akıllı LED Masa Lambası")
                .setDescription("Şarj tabanlı, renk değişimi ayarlanabilen bir masa lambası")
                .setPrice(30.99)
                .setAvailable(true)
                .setCategory("Home")
                .setRating(4.5f)
                .build());

        addProduct(Product.newBuilder()
                .setProductId(106)
                .setName("Çay Demleme Seti")
                .setDescription("Cam sürahi ve 6 adet cam fincan takımı")
                .setPrice(109.99)
                .setAvailable(false)
                .setCategory("Home")
                .setRating(4.3f)
                .build());

        addProduct(Product.newBuilder()
                .setProductId(107)
                .setName("Tablet Masa Standı")
                .setDescription("Katlanabilir, tablet yükseltici masa standı")
                .setPrice(30.00)
                .setAvailable(true)
                .setCategory("Accessories")
                .setRating(4.8f)
                .build());
    }
    private void addProduct(Product product) {
        products.put(product.getProductId(), product);
    }

    public Optional<com.example.product.Product> findById(int productId) {
        // TODO: Find and return a product by its ID.
        return Optional.ofNullable(products.get(productId));

    }

    public List<com.example.product.Product> findAll() {
        // TODO: Return all products.
        return List.copyOf(products.values());
    }

    public List<com.example.product.Product> findAvailable() {
        // TODO: Return only products whose available field is true.
        return products.values().stream()
                .filter(Product::getAvailable)
                .toList();
    }
}
