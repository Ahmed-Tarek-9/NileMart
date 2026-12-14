package org.route.repository;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.route.common.Money;
import org.route.common.exceptions.StoreException;
import org.route.model.Category;
import org.route.model.Product;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Repository;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryProductRepository implements ProductRepository{

    private final Map<String, Product> storage = new ConcurrentHashMap<>(); // for thread-safe collection access

    @PostConstruct
    public void loadCatalog() {
        InputStream in = getClass().getResourceAsStream("/products.csv");
        if (in == null) {
            throw new StoreException("The catalog could not be loaded.");
        }

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            reader.readLine();
            String line;

            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                String[] parts = line.split(",");
                String sku = parts[0].trim();
                String name = parts[1].trim();
                Category category = Category.valueOf(parts[2].trim());
                BigDecimal price = Money.scale(new BigDecimal(parts[3].trim()));
                int stock = Integer.parseInt(parts[4].trim());
                save(new Product(sku, name, price, category, stock));
            }

            System.out.println("Catalog loaded: " + storage.size() + " products.");
        } catch (IOException e) {
            throw new StoreException("The catalog could not be loaded.", e);
        }
    }

    @PreDestroy
    public void closeCatalog() {
        System.out.println("Catalog closed.");
    }

    @Override
    public List<Product> findAll() {
        return List.copyOf(storage.values());
    }

    @Override
    public Optional<Product> findById(String sku) {
        return Optional.ofNullable(storage.get(sku));
    }

    @Override
    public Product save(Product product) {
        storage.put(product.getSku(), product);
        return product;
    }
}
