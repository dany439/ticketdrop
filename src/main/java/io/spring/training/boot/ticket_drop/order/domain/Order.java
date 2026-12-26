package io.spring.training.boot.ticket_drop.order.domain;

import io.spring.training.boot.ticket_drop.shared.domain.Money;
import jakarta.persistence.*;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static jakarta.persistence.CascadeType.ALL;

@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "order_date")
    private OffsetDateTime orderDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private OrderStatus orderStatus;

    @Column(name = "event_id")
    private UUID eventId;

    @Column(name = "hold_id")
    private UUID holdId;

    @Column(name = "user_id")
    private UUID userId;

    @Embedded
    @AttributeOverride(name = "amount", column = @Column(name = "total_amount"))
    @AttributeOverride(name = "currency", column = @Column(name = "currency"))
    private Money total;

    @OneToMany(mappedBy = "order", cascade = ALL, orphanRemoval = true)
    private List<OrderItem> orderItems = new ArrayList<>();

    protected Order() {
    }

    public UUID getId() {
        return id;
    }

    public OffsetDateTime getOrderDate() {
        return orderDate;
    }

    public OrderStatus getOrderStatus() {
        return orderStatus;
    }

    public UUID getEventId() {
        return eventId;
    }

    public UUID getHoldId() {
        return holdId;
    }

    public UUID getUserId() {
        return userId;
    }

    public Money getTotal() {
        return total;
    }

    public List<OrderItem> getOrderItems() {
        return List.copyOf(orderItems);
    }

    public static Order place(Hold hold, Money pricePerSeat, OffsetDateTime now){
        Order order = new Order();
        order.eventId = hold.getEventId();
        order.holdId = hold.getId();
        order.userId = hold.getUserId();
        order.orderDate = now;
        order.orderStatus = OrderStatus.CONFIRMED;
        order.total = pricePerSeat.times(hold.getQuantity());

        OrderItem orderItem = new OrderItem(hold.getQuantity(), hold.getTierId(), pricePerSeat, order);
        order.orderItems.add(orderItem);
        return order;
    }
}
