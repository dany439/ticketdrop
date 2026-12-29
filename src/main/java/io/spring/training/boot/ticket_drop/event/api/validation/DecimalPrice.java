package io.spring.training.boot.ticket_drop.event.api.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = DecimalPriceValidator.class)
public @interface DecimalPrice {

    String message() default "Invalid price: No decimal value allowed for given currency";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
