package io.spring.training.boot.ticket_drop.shared.domain;

import java.util.UUID;

public class ReferencedEntityNotFoundException extends RuntimeException {
    public ReferencedEntityNotFoundException(String type, UUID id) {
        super(type + " " + id + " not found");
    }
}