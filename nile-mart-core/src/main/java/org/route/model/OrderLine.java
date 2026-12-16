package org.route.model;

import org.route.common.Money;

import java.math.BigDecimal;

public record OrderLine(
        String sku,
        String name,
        int quantity,
        BigDecimal linePrice
) {
    public OrderLine {
        linePrice = Money.scale(linePrice);
    }
}
