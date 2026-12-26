package io.spring.training.boot.ticket_drop.event.infrastructure;

import io.spring.training.boot.ticket_drop.event.domain.pricing.EarlyBirdPricing;
import io.spring.training.boot.ticket_drop.event.domain.pricing.PricingStrategy;
import io.spring.training.boot.ticket_drop.event.domain.pricing.PromoCodePricing;
import io.spring.training.boot.ticket_drop.event.domain.pricing.RegularPricing;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Registers the pricing strategies as beans, so the domain classes stay free of Spring.
 * Each bean name must match a PricingType value: PricingStrategies looks them up by that name.
 */
@Configuration
public class PricingConfig {

    @Bean("REGULAR")
    public PricingStrategy regularPricing() {
        return new RegularPricing();
    }

    @Bean("EARLY_BIRD")
    public PricingStrategy earlyBirdPricing() {
        return new EarlyBirdPricing();
    }

    @Bean("PROMO_CODE")
    public PricingStrategy promoCodePricing() {
        return new PromoCodePricing();
    }
}
