package io.spring.training.boot.ticket_drop.event.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

import java.math.BigDecimal;

@Embeddable
public record PromoCode(
        String code,
        @Column(name = "discount_type") @Enumerated(EnumType.STRING) DiscountType type,
        @Column(name = "discount_value") BigDecimal value) {
    public PromoCode {
        if (value.signum() <= 0)
            throw new EventRuleViolationException("Cannot have a negative value in a promo code");

        if(type.equals(DiscountType.PERCENT))
            if (value.subtract(new BigDecimal(100)).signum() >= 0)
                throw new EventRuleViolationException("Percent value should be below 100");

        if (code == null || code.isBlank())
            throw new IllegalArgumentException("Code should be defined");
        code = code.toUpperCase();
    }
}
