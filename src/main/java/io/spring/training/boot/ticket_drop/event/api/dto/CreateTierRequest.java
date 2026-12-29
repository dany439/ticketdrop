package io.spring.training.boot.ticket_drop.event.api.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.spring.training.boot.ticket_drop.event.api.validation.CurrencyCode;
import io.spring.training.boot.ticket_drop.event.api.validation.DecimalPrice;
import io.spring.training.boot.ticket_drop.event.application.command.AddTierCommand;
import io.spring.training.boot.ticket_drop.event.domain.DiscountType;
import io.spring.training.boot.ticket_drop.event.domain.PromoCode;
import io.spring.training.boot.ticket_drop.shared.domain.Money;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Currency;
import java.util.List;

/** earlyBird and promoCodes are optional, and a tier can have only one of them. */
@DecimalPrice
public record CreateTierRequest(
        @NotBlank @Size(max=100) String name,
        @NotNull @DecimalMin("0.01") @Digits(integer=6, fraction=2) BigDecimal price,
        @NotNull @CurrencyCode Currency currency,
        @Positive int capacity,
        @Valid EarlyBirdRequest earlyBird,
        List<@NotNull @Valid PromoCodeRequest> promoCodes) {

    public CreateTierRequest {
        promoCodes = promoCodes == null ? List.of() : promoCodes;
    }

    /** The early bird price is in the currency of the tier. */
    public record EarlyBirdRequest(
            @NotNull @DecimalMin("0.01") @Digits(integer=6, fraction=2) BigDecimal price,
            @NotNull @Future OffsetDateTime until) {
    }

    public record PromoCodeRequest(
            @NotBlank @Size(max=50) String code,
            @NotNull DiscountType type,
            @NotNull @DecimalMin("0.01") @Digits(integer=6, fraction=2) BigDecimal value) {
    }

    @JsonIgnore
    @AssertTrue(message = "a tier can have an early bird price or promo codes, not both")
    public boolean isSinglePricingType() {
        return earlyBird == null || promoCodes.isEmpty();
    }

    public AddTierCommand toCommand() {
        return new AddTierCommand(name, new Money(price, currency), capacity,
                earlyBird == null ? null : new AddTierCommand.EarlyBird(new Money(earlyBird.price(), currency), earlyBird.until()),
                promoCodes.stream().map(p -> new PromoCode(p.code(), p.type(), p.value())).toList());
    }
}
