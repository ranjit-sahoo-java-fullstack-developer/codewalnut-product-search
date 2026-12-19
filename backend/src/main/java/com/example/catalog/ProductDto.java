package com.example.catalog;

public record ProductDto(String id, String name, Category category, int priceCents) {
    static ProductDto from(Product p) {
        return new ProductDto(p.id(), p.name(), p.category(), p.priceCents());
    }
}
