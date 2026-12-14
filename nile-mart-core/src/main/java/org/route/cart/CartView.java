package org.route.cart;

import org.route.common.Money;
import org.route.model.Customer;

import java.math.BigDecimal;
import java.util.List;

public record CartView(
        int number,
        Customer customer,
        List<LineView> lines,
        int itemCount,
        BigDecimal subtotal,
        boolean empty
) {
    public CartView {
        lines = List.copyOf(lines);
        subtotal = Money.scale(subtotal);
    }
}
