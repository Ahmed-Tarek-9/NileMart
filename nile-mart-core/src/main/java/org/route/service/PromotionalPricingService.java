package org.route.service;

import org.route.common.Money;
import org.route.model.Product;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

public class PromotionalPricingService implements PricingService{

    private final BigDecimal discountAmount;

    public PromotionalPricingService() {
        this(new BigDecimal("0.20"));
    }

    public PromotionalPricingService( BigDecimal discountAmount) {
        this.discountAmount = discountAmount;
    }

    @Override
    public BigDecimal getPrice(Product product, int qty) {
        BigDecimal gross = product.getPrice().multiply(BigDecimal.valueOf(qty));
        BigDecimal off = gross.multiply(discountAmount);
        return Money.scale(gross.subtract(off));
    }
}
