package org.route.checkout;

import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import org.route.common.Money;
import org.route.model.Order;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

@Component
@RequiredArgsConstructor
public class OrderRegistry {
    private final Clock clock;
    private final AtomicInteger counter = new AtomicInteger(0);

    private final List<Order> orders = new CopyOnWriteArrayList<>();    // thread-safe, optimized for many reads and few writes

    public String nextNumber() {
        String date = LocalDate.now(clock).format(DateTimeFormatter.BASIC_ISO_DATE);
        return String.format(Locale.US, "NM-%s-%05d", date, counter.incrementAndGet());
    }

    public void save(Order order) {
        orders.add(order);
    }

    public Optional<Order> findByNumber(String orderNumber) {
        return orders.stream()
                .filter(o -> o.orderNumber().equals(orderNumber))
                .findFirst();
    }

    public List<Order> findAll() {
        return List.copyOf(orders).reversed();
    }

    public BigDecimal revenue() {
        return orders.stream()
                .map(Order::total)
                .reduce(Money.ZERO, BigDecimal::add);
    }

    @PreDestroy
    public void printSummary() {
        System.out.println("End of day: " + orders.size() + " orders, revenue " + Money.format(revenue()) + " EGP.");
    }
}
