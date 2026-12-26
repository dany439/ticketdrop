package io.spring.training.boot.ticket_drop.order.domain;

import java.util.Optional;
import java.util.UUID;

public interface HoldRepository {
    Optional<Hold> findById(UUID id);
}
