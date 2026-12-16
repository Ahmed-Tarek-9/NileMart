package org.route;

import org.route.cart.CartRegistry;
import org.route.cart.ShoppingCart;
import org.route.checkout.CheckoutService;
import org.route.common.Money;
import org.route.common.exceptions.OutOfStockException;
import org.route.config.AppConfig;
import org.route.console.StoreConsole;
import org.route.model.*;
import org.route.notification.NotificationSender;
import org.route.service.ProductService;
import org.route.shipping.ShippingQuoteService;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

public class Main {
    public static void main(String[] args){
        var context = new AnnotationConfigWebApplicationContext();
        context.register(AppConfig.class);
        try (context; WebServer server = new WebServer(context, 8080)) {
            server.start();
            new StoreConsole(
                    context.getBean(CartRegistry.class),
                    context.getBean(ProductService.class),
                    context.getBean(CheckoutService.class)
            ).run();
        }
    }
}
