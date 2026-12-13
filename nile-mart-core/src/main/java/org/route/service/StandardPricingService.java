package org.route.service;

import org.route.common.Money;
import org.route.model.Product;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

public class StandardPricingService implements PricingService{

    @Override
    public BigDecimal getPrice(Product product, int qty) {
        return Money.scale(product.getPrice().multiply(BigDecimal.valueOf(qty)));
    }
}
