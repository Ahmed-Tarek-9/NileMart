package org.route.shipping;

import org.route.model.Governorate;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class ShippingQuoteService {
    private final ShippingCalculator standardCalculator;
    private final ShippingCalculator freeShippingCalculator;
    private final BigDecimal freeShippingThreshold;

    public ShippingQuoteService(
            ShippingCalculator standardCalculator,
            @Qualifier("freeShipping") ShippingCalculator freeShippingCalculator,
            @Value("${store.free-shipping-threshold}") BigDecimal freeShippingThreshold
    ) {
        this.standardCalculator = standardCalculator;
        this.freeShippingCalculator = freeShippingCalculator;
        this.freeShippingThreshold = freeShippingThreshold;
    }

    public BigDecimal quote(Governorate governorate, BigDecimal subtotal) {
        if (governorate.getZone().isFreeShippingEligible() && subtotal.compareTo(freeShippingThreshold) >= 0) {
            return freeShippingCalculator.calculate(governorate);
        }
        return standardCalculator.calculate(governorate);
    }
}
