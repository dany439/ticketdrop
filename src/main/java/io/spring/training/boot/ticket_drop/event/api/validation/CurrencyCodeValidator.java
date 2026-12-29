package io.spring.training.boot.ticket_drop.event.api.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Currency;

public class CurrencyCodeValidator
        implements ConstraintValidator<CurrencyCode, Currency> {
    //                                 your annotation     type it checks

    @Override
    public boolean isValid(Currency value, ConstraintValidatorContext context) {
        if(value == null)
            return true;
        if (value.getDefaultFractionDigits() != -1)
            return true;
        return false;
    }
}
