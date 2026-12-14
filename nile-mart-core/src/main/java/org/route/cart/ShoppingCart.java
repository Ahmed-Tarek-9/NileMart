package org.route.cart;

import lombok.Getter;
import org.route.common.Money;
import org.route.common.exceptions.OutOfStockException;
import org.route.common.exceptions.StoreException;
import org.route.model.Customer;
import org.route.model.Product;
import org.route.service.ProductService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.*;

@Component
@Scope("prototype")
public class ShoppingCart {
    private final ProductService productService;
    private final int maxQuantity;

    @Getter
    private int number;

    @Getter
    private Customer customer;

    private boolean opened;

    private final Map<String, Integer> lines = new LinkedHashMap<>();   // preserves the order of insertion for the products to the cart

    public ShoppingCart(ProductService productService, @Value("${store.max-quantity-per-product}") int maxQuantity) {
        this.productService = productService;
        this.maxQuantity = maxQuantity;
    }

    public void open(int number, Customer customer) {
        if (opened) {
            throw new IllegalStateException("Cart is already open.");
        }
        this.number = number;
        this.customer = Objects.requireNonNull(customer, "Customer cannot be null.");
        this.opened = true;
    }

    public synchronized void addItem(String sku, int qty) {
        if (qty < 1) {
            throw new StoreException("Quantity must be at least 1.");
        }

        Product product = productService.findBySku(sku);
        if (product.getStockQuantity() == 0) {
            throw new OutOfStockException(product.getName() + " is out of stock.");
        }

        int newQty = lines.getOrDefault(sku, 0) + qty;
        if (newQty > maxQuantity) {
            throw new StoreException("You can add at most " + maxQuantity + " of " + product.getName() + ".");
        }
        if (newQty > product.getStockQuantity()) {
            throw new OutOfStockException("Only " + product.getStockQuantity() + " available for " + product.getName() + ".");
        }
        lines.put(sku, newQty);
    }

    public synchronized BigDecimal subtotal() {
        return lines.entrySet().stream()
                .map(entry -> productService.getPrice(entry.getKey(), entry.getValue()))
                .reduce(Money.ZERO, BigDecimal::add);
    }

    public synchronized boolean isEmpty() {
        return lines.isEmpty();
    }

    public synchronized void clear() {
        lines.clear();
    }

    public Map<String, Integer> lines() {
        return Collections.unmodifiableMap(lines);
    }

    public synchronized CartView view() {
        List<LineView> lineViews = lines.entrySet().stream()
                .map(entry -> {
                    String sku = entry.getKey();
                    int qty = entry.getValue();
                    Product product = productService.findBySku(sku);
                    BigDecimal linePrice = productService.getPrice(sku, qty);
                    return new LineView(sku, product.getName(), qty, linePrice);
                })
                .toList();

        int itemCount = lineViews.stream()
                .mapToInt(LineView::quantity)
                .sum();

        BigDecimal total = lineViews.stream()
                .map(LineView::linePrice)
                .reduce(Money.ZERO, BigDecimal::add);

        return new CartView(number, customer, lineViews, itemCount, total, lineViews.isEmpty());
    }
}
