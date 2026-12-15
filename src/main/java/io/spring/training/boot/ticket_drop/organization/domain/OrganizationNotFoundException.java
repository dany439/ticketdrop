package io.spring.training.boot.ticket_drop.organization.domain;

import io.spring.training.boot.ticket_drop.shared.domain.NotFoundException;

import java.util.UUID;

public class OrganizationNotFoundException extends NotFoundException {
    public OrganizationNotFoundException(UUID id) {
        super("Organization " + id + " not found");
    }
}