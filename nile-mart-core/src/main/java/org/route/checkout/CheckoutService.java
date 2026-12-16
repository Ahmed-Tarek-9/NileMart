package org.route.checkout;

import lombok.RequiredArgsConstructor;
import org.route.cart.ShoppingCart;
import org.route.common.Money;
import org.route.common.exceptions.OutOfStockException;
import org.route.common.exceptions.StoreException;
import org.route.model.Governorate;
import org.route.model.Order;
import org.route.model.OrderLine;
import org.route.model.Product;
import org.route.notification.NotificationSender;
import org.route.service.ProductService;
import org.route.shipping.ShippingQuoteService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CheckoutService {

    private final ProductService productService;
    private final ShippingQuoteService shippingQuoteService;
    private final TaxCalculator taxCalculator;
    private final OrderRegistry orderRegistry;
    private final List<NotificationSender> notificationSenders;

    public Quote quote(ShoppingCart cart, Governorate governorate) {
        if (cart.isEmpty()) {
            throw new StoreException("Cannot check out an empty cart.");
        }

        BigDecimal subtotal = cart.subtotal();
        BigDecimal vat = taxCalculator.calculate(subtotal);
        BigDecimal shippingFee = shippingQuoteService.quote(governorate, subtotal);
        BigDecimal total = Money.scale(subtotal.add(vat).add(shippingFee));

        return new Quote(subtotal, vat, shippingFee, total);
    }

    public synchronized Order placeOrder(ShoppingCart cart, Governorate governorate) {
        if (cart.isEmpty()) {
            throw new StoreException("Cannot check out an empty cart.");
        }

        for (Map.Entry<String, Integer> entry : cart.lines().entrySet()) {
            Product product = productService.findBySku(entry.getKey());
            int qty = entry.getValue();
            if (product.getStockQuantity() == 0) {
                throw new OutOfStockException(product.getName() + " is out of stock.");
            }
            if (product.getStockQuantity() < qty) {
                throw new OutOfStockException("Only " + product.getStockQuantity() + " available for " + product.getName() +".");
            }
        }

        Quote quote = quote(cart, governorate);
        List<OrderLine> orderLines = cart.view().lines().stream()
                .map(line -> new OrderLine(line.sku(), line.name(), line.quantity(), line.linePrice()))
                .toList();

        cart.lines().forEach(productService::reduceStock);

        String orderNumber = orderRegistry.nextNumber();
        Order order = new Order (
                orderNumber,
                cart.getCustomer(),
                governorate,
                orderLines,
                quote.subtotal(),
                quote.vat(),
                quote.shippingFee(),
                quote.total()
        );
        orderRegistry.save(order);

        String message = "Order " + orderNumber + " confirmed. Total " + Money.format(order.total()) + " EGP";
        notificationSenders.forEach(sender -> sender.send(order.customer(), message));

        cart.clear();
        return order;
    }
}
