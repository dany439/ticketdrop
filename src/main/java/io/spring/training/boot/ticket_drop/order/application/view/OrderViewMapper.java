package io.spring.training.boot.ticket_drop.order.application.view;

import io.spring.training.boot.ticket_drop.order.domain.Order;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface OrderViewMapper {

    @Mapping(source = "orderItems", target = "items")
    @Mapping(source = "orderStatus", target = "status")
    OrderView toView(Order order);
}
