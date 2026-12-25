package io.spring.training.boot.ticket_drop.shared.domain;

import jakarta.persistence.Embeddable;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;
import java.util.Objects;

@Embeddable
public record Money(
        BigDecimal amount,
        Currency currency
        ) {

    public Money(BigDecimal amount, Currency currency) {
        Objects.requireNonNull(amount, "Amount must not be null");
        if (amount.signum() < 0) throw new IllegalArgumentException("Amount must not be negative");

        Objects.requireNonNull(currency, "Currency should not be null");

        this.currency = currency;
        this.amount = amount.setScale(currency.getDefaultFractionDigits(), RoundingMode.UNNECESSARY);
    }

    public static Money of(String amount, String currency){
        return new Money(new BigDecimal(amount), Currency.getInstance(currency));
    }

    public static Money zero(Currency currency){
        return new Money(new BigDecimal(0), currency);
    }

    public Money plus(Money money){
        if (!this.currency.equals(money.currency))
            throw new IllegalArgumentException("Mismatch in currencies when adding not allowed");

        return new Money(this.amount.add(money.amount), this.currency);
    }

    public Money minus(Money money){
        if (!this.currency.equals(money.currency))
            throw new IllegalArgumentException("Mismatch in currencies when subtracting not allowed");

        return new Money(this.amount.subtract(money.amount), this.currency);
    }

    public Money times(int quantity) {
        return new Money(amount.multiply(new BigDecimal(quantity)), this.currency);
    }

    public Money percentOff(BigDecimal percent) {
        BigDecimal result = amount.multiply(BigDecimal.ONE.subtract(percent.divide(new BigDecimal(100))));
        result = result.setScale(currency.getDefaultFractionDigits(), RoundingMode.HALF_UP);

        return new Money(result, this.currency);
    }
}

