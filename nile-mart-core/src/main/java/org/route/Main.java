package org.route;

import org.route.common.Money;
import org.route.config.AppConfig;
import org.route.model.*;
import org.route.notification.NotificationSender;
import org.route.service.ProductService;
import org.route.shipping.ShippingQuoteService;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

public class Main {
    public static void main(String[] args){
        try (var context = new AnnotationConfigApplicationContext(AppConfig.class)) {
            ProductService productService = context.getBean(ProductService.class);

            System.out.println("2 x Fast Charger 20W: " + productService.getPrice("ACC-CHG-20W", 2));
            System.out.println("Categories (EnumMap order): " + productService.groupByCategory().keySet());
            System.out.println("Out of stock: " + productService.search(p -> p.getStockQuantity() == 0));

            System.out.println("\n--- Bean Definition Names ---");
            Arrays.stream(context.getBeanDefinitionNames())
                    .forEach(System.out::println);

            ShippingQuoteService shippingQuoteService = context.getBean(ShippingQuoteService.class);

            System.out.println("\n--- Shipping ---");
            System.out.println("Cairo @ 5000.00   : " + shippingQuoteService.quote(Governorate.CAIRO, Money.of("5000.00")) + " (Expected: 0.00)");
            System.out.println("Cairo @ 4999.99   : " + shippingQuoteService.quote(Governorate.CAIRO, Money.of("4999.99")) + " (Expected: 50.00)");
            System.out.println("Matrouh @ 999999  : " + shippingQuoteService.quote(Governorate.MATROUH, Money.of("999999.00")) + " (Expected: 120.00)");
            System.out.println("Canal governorates: " + Zone.CANAL.governorates());

            System.out.println("\n--- Notifications ---");
            List<NotificationSender> senders = context.getBeanProvider(NotificationSender.class).orderedStream().toList();

            Customer ahmed = new Customer("Ahmed Tarek", "01001234567", "ahmed@example.com");
            Customer noEmail = new Customer("Tarek Ahmed", "01123456789", " ");

            System.out.println("With email (SMS then EMAIL): ");
            senders.forEach(s -> s.send(ahmed, "Order NM-20261213-00001 confirmed. Total 2,500.00 EGP"));

            System.out.println("Without email (SMS only)");
            senders.forEach(s -> s.send(noEmail, "Order NM-20261213-00002 confirmed. Total 1,000.00 EGP"));
        }
    }
}
