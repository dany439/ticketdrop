package io.spring.training.boot.ticket_drop.organization.domain;

import java.util.UUID;

public class OrganizationNotFoundException extends RuntimeException {
    public OrganizationNotFoundException(UUID id) {
        super("Organization " + id + " not found");
    }
}