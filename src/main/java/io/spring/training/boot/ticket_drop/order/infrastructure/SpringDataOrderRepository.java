package io.spring.training.boot.ticket_drop.order.infrastructure;

import io.spring.training.boot.ticket_drop.order.domain.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

interface SpringDataOrderRepository extends JpaRepository<Order, UUID> {
}
