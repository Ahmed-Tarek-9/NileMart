package org.route.service;

import org.route.common.Check;
import org.route.common.exceptions.NotFoundException;
import org.route.common.exceptions.OutOfStockException;
import org.route.model.Category;
import org.route.model.Product;
import org.route.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;


public class ProductService {

    private final ProductRepository productRepository;
    private final PricingService pricingService;

    public ProductService (ProductRepository productRepository,
                          PricingService pricingService) {
        this.productRepository = productRepository;
        this.pricingService = pricingService;
    }

    public List<Product> findAll() {
        return productRepository.findAll()
                .stream()
                .sorted(
                        Comparator.comparing(Product::getCategory)
                                .thenComparing(Product::getName)
                ).toList();
    }

    public Product findBySku(String sku) {
        return Check.found(
                productRepository.findBySku(sku),
                () -> new NotFoundException("Product " + sku + " was not found.")
        );
    }

    public List<Product> search(Predicate<Product> filter) {
        Objects.requireNonNull(filter, "Filter predicate cannot be null");
        return findAll()
                .stream()
                .filter(filter)
                .toList();
    }

    public Map<Category, List<Product>> groupByCategory() {
        return findAll()
                .stream()
                .collect(
                        Collectors.groupingBy(
                                Product::getCategory,
                                () -> new EnumMap<>(Category.class),    // EnumMap is optimized for Enums and preserves the declaration order for Category enums
                                Collectors.toList()
                        )
                );
    }

    public void reduceStock(String sku, int qty) {
        Product product = findBySku(sku);
        if (product.getStockQuantity() == 0) {
            throw new OutOfStockException(product.getName() + " is out of stock.");
        }
        else if (product.getStockQuantity() < qty) {
            throw new OutOfStockException("Only " + product.getStockQuantity() + " available for " + product.getName() + ".");
        }
        product.setStockQuantity(product.getStockQuantity() - qty);
        productRepository.save(product);
    }

    public BigDecimal getPrice(String sku, int qty) {
        Product product = findBySku(sku);
        return pricingService.getPrice(product, qty);
    }
}
