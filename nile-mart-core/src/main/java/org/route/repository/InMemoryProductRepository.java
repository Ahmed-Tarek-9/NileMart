package org.route.repository;

import jakarta.annotation.PostConstruct;
import org.route.common.Money;
import org.route.model.Category;
import org.route.model.Product;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryProductRepository implements ProductRepository{

    private final Map<String, Product> storage = new ConcurrentHashMap<>(); // for thread-safe collection access

    public InMemoryProductRepository() {
        initSeedData();
    }

    public void initSeedData() {
        save(new Product("PH-X5-128", "Smartphone X5 128GB", Money.of("16000.00"), Category.ELECTRONICS, 12));
        save(new Product("ACC-CHG-20W", "Fast Charger 20W", Money.of("650.00"), Category.ELECTRONICS, 40));
        save(new Product("ACC-BUDS-6", "Wireless Earbuds", Money.of("1100.00"), Category.ELECTRONICS, 8));
        save(new Product("FSH-GAL-001", "Cotton Galabeya", Money.of("900.00"), Category.FASHION, 25));
        save(new Product("HOM-PAN-28", "Non-stick Frying Pan 28cm", Money.of("1200.00"), Category.HOME_KITCHEN, 3));
        save(new Product("HOM-SPC-RCK", "Wooden Spice Rack", Money.of("750.00"), Category.HOME_KITCHEN, 10));
        save(new Product("BTY-SUN-50", "Sun Cream SPF50", Money.of("350.00"), Category.BEAUTY, 0));
        save(new Product("BK-CAI-TRI", "The Cairo Trilogy", Money.of("450.00"), Category.BOOKS, 15));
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
