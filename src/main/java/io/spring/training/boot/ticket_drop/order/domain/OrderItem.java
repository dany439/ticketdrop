package io.spring.training.boot.ticket_drop.order.domain;

import io.spring.training.boot.ticket_drop.shared.domain.Money;
import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "order_items")
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "quantity")
    private int quantity;

    @Column(name = "ticket_tier_id")
    private UUID tierId;

    @Embedded
    @AttributeOverride(name = "amount", column = @Column(name = "price_per_seat"))
    @AttributeOverride(name = "currency", column = @Column(name = "currency"))
    private Money pricePerSeat;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id")
    private Order order;

    protected OrderItem() {
    }

    OrderItem(int quantity, UUID tierId, Money pricePerSeat, Order order) {
        this.quantity = quantity;
        this.tierId = tierId;
        this.pricePerSeat = pricePerSeat;
        this.order = order;
    }

    public UUID getId() {
        return id;
    }

    public int getQuantity() {
        return quantity;
    }

    public Money getPricePerSeat() {
        return pricePerSeat;
    }

    public Order getOrder() {
        return order;
    }

    public UUID getTierId() {
        return tierId;
    }
}
