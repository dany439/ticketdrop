package io.spring.training.boot.ticket_drop.order.infrastructure;

import io.spring.training.boot.ticket_drop.order.domain.Hold;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

interface SpringDataHoldRepository extends JpaRepository<Hold, UUID> {
}
