package io.spring.training.boot.ticket_drop.order.application;

import io.spring.training.boot.ticket_drop.event.application.PricingStrategies;
import io.spring.training.boot.ticket_drop.event.domain.Event;
import io.spring.training.boot.ticket_drop.event.domain.EventRepository;
import io.spring.training.boot.ticket_drop.event.domain.TicketTier;
import io.spring.training.boot.ticket_drop.event.domain.pricing.PricingContext;
import io.spring.training.boot.ticket_drop.order.application.command.PlaceOrderCommand;
import io.spring.training.boot.ticket_drop.order.application.view.OrderView;
import io.spring.training.boot.ticket_drop.order.application.view.OrderViewMapper;
import io.spring.training.boot.ticket_drop.order.domain.HoldNotFoundException;
import io.spring.training.boot.ticket_drop.order.domain.HoldRepository;
import io.spring.training.boot.ticket_drop.order.domain.Order;
import io.spring.training.boot.ticket_drop.order.domain.OrderRepository;
import io.spring.training.boot.ticket_drop.shared.domain.ReferencedEntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.OffsetDateTime;

@Service
@Transactional
public class PlaceOrderUseCase {

    HoldRepository holdRepository;
    OrderRepository orderRepository;
    EventRepository eventRepository;
    Clock clock;
    PricingStrategies pricingStrategies;
    OrderViewMapper orderViewMapper;

    public PlaceOrderUseCase(HoldRepository holdRepository, OrderRepository orderRepository, EventRepository eventRepository, Clock clock, PricingStrategies pricingStrategies, OrderViewMapper orderViewMapper) {
        this.holdRepository = holdRepository;
        this.orderRepository = orderRepository;
        this.eventRepository = eventRepository;
        this.clock = clock;
        this.pricingStrategies = pricingStrategies;
        this.orderViewMapper = orderViewMapper;
    }

    public OrderView execute(PlaceOrderCommand command){
        var hold = holdRepository.findById(command.holdId()).orElseThrow(() -> new HoldNotFoundException("No hold with matching ID"));

        Event event = eventRepository.findById(hold.getEventId()).orElseThrow(
                () -> new ReferencedEntityNotFoundException(Event.class.getSimpleName(), hold.getEventId()));

        TicketTier tier = event.tier(hold.getTierId());

        var now = OffsetDateTime.now(clock);

        var pricingStrategy = pricingStrategies.forTier(tier);

        var price = pricingStrategy.pricePerSeat(tier, new PricingContext(hold.getQuantity(), now, command.promoCode()));

        hold.convert(now);

        Order order = Order.place(hold,price,now);

        orderRepository.save(order);

        return orderViewMapper.toView(order);
    }
}
