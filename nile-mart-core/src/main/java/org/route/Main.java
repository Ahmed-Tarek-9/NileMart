package org.route;

import org.route.config.AppConfig;
import org.route.model.Category;
import org.route.model.Product;
import org.route.service.ProductService;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.math.BigDecimal;
import java.util.Arrays;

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
        }
    }
}
