package io.spring.training.boot.ticket_drop.organization.domain;

import java.util.Optional;
import java.util.UUID;

public interface OrganizationRepository {
    Optional<Organization> findById(UUID id);

    boolean existsById(UUID id);
}
