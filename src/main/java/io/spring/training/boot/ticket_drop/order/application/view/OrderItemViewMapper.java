package io.spring.training.boot.ticket_drop.order.application.view;

import io.spring.training.boot.ticket_drop.order.domain.OrderItem;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface OrderItemViewMapper {

    OrderItemView toView(OrderItem orderItem);
}
