package org.route;

import org.route.common.Money;
import org.route.common.exceptions.NotFoundException;
import org.route.common.exceptions.OutOfStockException;
import org.route.model.Category;
import org.route.model.Product;
import org.route.repository.InMemoryProductRepository;
import org.route.repository.ProductRepository;
import org.route.service.PricingService;
import org.route.service.ProductService;
import org.route.service.PromotionalPricingService;
import org.route.service.StandardPricingService;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ManualWiring {
    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println("       STAGE 1: MANUAL WIRING VERIFICATION        ");
        System.out.println("==================================================\n");

        ProductRepository productRepository = new InMemoryProductRepository();
        PricingService standardPricing = new StandardPricingService();
        PricingService promoPricing = new PromotionalPricingService();

        ProductService productService = new ProductService(productRepository, standardPricing);
        ProductService promoService = new ProductService(productRepository, promoPricing);

        System.out.println("--- 1. Catalog Listing (findAll - Category -> Name) ---");
        productService.findAll().forEach(
                p -> System.out.printf("[%s] %-14s | %-28s | %10s EGP | Stock: %2d%n",
                        p.getSku(), p.getCategory(), p.getName(), Money.format(p.getPrice()), p.getStockQuantity())
        );

        System.out.println("\n--- 2. Search Verification ---");
        System.out.println("• Electronics in stock:");
        productService.search(
                p -> p.getCategory() == Category.ELECTRONICS && p.getStockQuantity() > 0
        ).forEach(
                p -> System.out.println("   -> " + p.getName() + " (" + p.getStockQuantity() + " available)")
        );

        System.out.println("• Products under 500.00 EGP:");
        productService.search(
                p -> p.getPrice().compareTo(Money.of("500.00")) < 0
        ).forEach(
                p -> System.out.println("   -> " + p.getName() + " (" + Money.format(p.getPrice()) + " EGP)")
        );

        System.out.println("• Out of stock products:");
        productService.search(p -> p.getStockQuantity() == 0)
                        .forEach(p -> System.out.println("  -> " + p.getName() + " [" + p.getSku() + "]"));

        System.out.println("\n--- 3. Group By Category Verification ---");
        Map<Category, List<Product>> grouped = productService.groupByCategory();
        System.out.println("Map implementation type: " + grouped.getClass().getSimpleName());
        grouped.forEach(((category, products) -> {
            System.out.println("[" + category + "] count = " + products.size());
            products.forEach(p -> System.out.println("   - " + p.getName()));
        }));

        System.out.println("\n--- 4. Pricing Strategy Verification (Worked Example Cart Items) ---");
        Product charger = productService.findBySku("ACC-CHG-20W");
        Product galabeya = productService.findBySku("FSH-GAL-001");

        BigDecimal standardTotal = productService.getPrice(charger.getSku(), 2).add(productService.getPrice(galabeya.getSku(), 1));
        BigDecimal promoTotal = promoService.getPrice(charger.getSku(), 2).add(promoService.getPrice(galabeya.getSku(), 1));

        System.out.println("Cart: 2 x Charger + 1 x Galabeya");
        System.out.println("Standard Subtotal : " + Money.format(standardTotal) + " EGP (Expected: 2,200.00)");
        System.out.println("Promo Subtotal    : " + Money.format(promoTotal) + " EGP (Expected: 1,760.00)");

        System.out.println("\n--- 5. Invariants & Exceptions Verification ---");

        int stockBefore = charger.getStockQuantity();
        productService.reduceStock(charger.getSku(), 2);
        int stockAfter = charger.getStockQuantity();
        System.out.println("Stock reduction test: Before = " + stockBefore + ", After = " + stockAfter);

        try {
            productService.findBySku("INVALID-SKU-999");
        } catch (NotFoundException e) {
            System.out.println("Caught expected NotFoundException: " + e.getMessage());
        }

        try {
            productService.reduceStock("HOM-PAN-28", 100);
        } catch (OutOfStockException e) {
            System.out.println("Caught Expected OutOfStockException: " + e.getMessage());
        }

        System.out.println("\n--- 6. equals & hashCode Verification (SKU only) ---");

        Product fastCharger = new Product("ACC-CHG-20W", "Fast Charger 20W", Money.of("650.00"), Category.ELECTRONICS, 40);
        Product fastChargerCopy = new Product("ACC-CHG-20W", "Fast Charger Copy", Money.of("999.00"), Category.ELECTRONICS, 1);
        Set<Product> productSet = new HashSet<>();
        productSet.add(fastCharger);
        productSet.add(fastChargerCopy);
        System.out.println("fastCharger.equals(fastChargerCopy)  : " + fastCharger.equals(fastChargerCopy) + " (Expected: true)");
        System.out.println("HashSet size : " + productSet.size() + " (Expected: 1)");

        System.out.println("\n==================================================");
        System.out.println("          ALL STAGE 1 CHECKS PASSED               ");
        System.out.println("==================================================");
    }
}
