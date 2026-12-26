package io.spring.training.boot.ticket_drop.order.domain;

public interface OrderRepository {
    void save(Order order);
}
