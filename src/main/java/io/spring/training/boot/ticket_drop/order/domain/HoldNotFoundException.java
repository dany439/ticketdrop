package io.spring.training.boot.ticket_drop.order.domain;

import io.spring.training.boot.ticket_drop.shared.domain.NotFoundException;

public class HoldNotFoundException extends NotFoundException {
    public HoldNotFoundException(String message) {
        super(message);
    }
}
