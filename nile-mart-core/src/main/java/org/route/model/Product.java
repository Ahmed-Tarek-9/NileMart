package org.route.model;

import lombok.*;

import java.math.BigDecimal;

@Getter

@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Product {
    @EqualsAndHashCode.Include
    private final String sku;

    private final String name;
    private final BigDecimal price;
    private final Category category;

    @Setter
    private int stockQuantity;

    public Product(String sku, String name, BigDecimal price, Category category, int stockQuantity) {
        this.sku = sku;
        this.name = name;
        this.price = price;
        this.category = category;
        this.stockQuantity = stockQuantity;
    }
}
