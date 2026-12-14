package org.route.cart;

import org.route.common.Money;

import java.math.BigDecimal;

public record LineView(String sku, String name, int quantity, BigDecimal linePrice) {

    public LineView {
        linePrice = Money.scale(linePrice);
    }
}
