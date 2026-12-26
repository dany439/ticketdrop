package io.spring.training.boot.ticket_drop.order.infrastructure;

import io.spring.training.boot.ticket_drop.order.domain.Order;
import io.spring.training.boot.ticket_drop.order.domain.OrderRepository;
import org.springframework.stereotype.Repository;

@Repository
class JpaOrderRepositoryAdapter implements OrderRepository {

    private final SpringDataOrderRepository springData;

    JpaOrderRepositoryAdapter(SpringDataOrderRepository springData) {
        this.springData = springData;
    }

    @Override
    public void save(Order order) {
        springData.save(order);
    }
}
