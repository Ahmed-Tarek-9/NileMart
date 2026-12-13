package org.route;

import org.route.config.AppConfig;
import org.route.model.Category;
import org.route.model.Product;
import org.route.service.ProductService;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.math.BigDecimal;

public class Main {
    public static void main(String[] args){

        //        var context = new ClassPathXmlApplicationContext("beans.xml");


//        StandardPricingService standard = context.getBean(StandardPricingService.class);
//        StandardPricingService standard2 = context.getBean(StandardPricingService.class);

//        ProductService p = context.getBean(ProductService.class);
//
//        System.out.println(p);

        var context = new AnnotationConfigApplicationContext(AppConfig.class);
//        var context2 = new AnnotationConfigApplicationContext(AppConfig.class);

//        StandardPricingService standard = context.getBean(StandardPricingService.class);
//        StandardPricingService standard2 = context2.getBean(StandardPricingService.class);

//        System.out.println(standard == standard2);
//        ProductService p = context.getBean(ProductService.class);
//        System.out.println(standard);

        ProductService productService = context.getBean(ProductService.class);

        System.out.println(productService);

        Product product = new Product(
                "ACC-CHG-20W",
                "Fast Charger 20W",
                BigDecimal.valueOf(650),
                Category.ELECTRONICS,
                40
        );

        System.out.println(productService.getPrice("PH-SAM-S25", 2));

    }
}
