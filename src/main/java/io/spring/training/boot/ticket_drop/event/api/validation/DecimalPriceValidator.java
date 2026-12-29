package io.spring.training.boot.ticket_drop.event.api.validation;

import io.spring.training.boot.ticket_drop.event.api.dto.CreateTierRequest;
import io.spring.training.boot.ticket_drop.event.domain.DiscountType;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.math.BigDecimal;
import java.util.Currency;

public class DecimalPriceValidator
        implements ConstraintValidator<DecimalPrice, CreateTierRequest> {
    //                                 your annotation     type it checks

    @Override
    public boolean isValid(CreateTierRequest request, ConstraintValidatorContext context) {
        context.disableDefaultConstraintViolation();

        Currency currency = request.currency();
        BigDecimal price = request.price();
        var earlyBird = request.earlyBird();
        var promoCodes = request.promoCodes();

        boolean valid = true;

        if (currency == null)
            return true;
        int decimalDigits = currency.getDefaultFractionDigits();

        if (decimalDigits == -1)
            return true;

        if (price != null) {
            var priceDecimalDigits = Math.max(0, price.stripTrailingZeros().scale());
            if (priceDecimalDigits > decimalDigits) {
                context.buildConstraintViolationWithTemplate(currency.getCurrencyCode() + " allows " + decimalDigits + " decimals")
                        .addPropertyNode("price")
                        .addConstraintViolation();
                valid = false;
            }
        }

        if(earlyBird != null) {
            var earlyBirdPrice = earlyBird.price();
            if (earlyBirdPrice != null) {
                var earlyBirdPriceDecimalDigits = Math.max(0, earlyBirdPrice.stripTrailingZeros().scale());
                if (earlyBirdPriceDecimalDigits > decimalDigits) {
                    context.buildConstraintViolationWithTemplate(currency.getCurrencyCode() + " allows " + decimalDigits + " decimals")
                            .addPropertyNode("earlyBird").addPropertyNode("price")
                            .addConstraintViolation();
                    valid = false;
                }
            }
        }

        if (promoCodes == null)
            return valid;

        for (int i = 0; i < promoCodes.size(); i++) {
            var p = promoCodes.get(i);
            if(p != null) {
                if (p.type() != DiscountType.FIXED)
                    continue;
                if (p.value() != null) {
                    var promoCodePriceDecimalDigits = Math.max(0, p.value().stripTrailingZeros().scale());
                    if (promoCodePriceDecimalDigits > decimalDigits) {
                        context.buildConstraintViolationWithTemplate(currency.getCurrencyCode() + " allows " + decimalDigits + " decimals")
                                .addPropertyNode("promoCodes").addPropertyNode("value").inIterable().atIndex(i)
                                .addConstraintViolation();
                        valid = false;
                    }
                }
            }
        }
        return valid;
    }


}
