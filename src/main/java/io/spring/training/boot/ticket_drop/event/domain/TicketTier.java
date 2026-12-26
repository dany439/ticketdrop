package io.spring.training.boot.ticket_drop.event.domain;

import io.spring.training.boot.ticket_drop.shared.domain.Money;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.*;

@Entity
@Table(name = "ticket_tiers")
public class TicketTier {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "name")
    private String name;

    @Embedded
    @AttributeOverride(name = "amount", column = @Column(name = "price"))
    @AttributeOverride(name = "currency", column = @Column(name = "currency"))
    private Money price;

    @Column(name = "capacity")
    private int capacity;

    @Column(name = "sold")
    private  int sold;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id")
    private Event event;

    private OffsetDateTime earlyBirdUntil;

    private BigDecimal earlyBirdPrice;

    @Enumerated(EnumType.STRING)
    private PricingType pricingType;

    @ElementCollection
    @CollectionTable(name = "tier_promo_codes")
    private Set<PromoCode> tierPromoCodes = new HashSet<>();

    protected TicketTier() {
        pricingType = PricingType.REGULAR;
    }

    public TicketTier(String name, Money price, int capacity) {
        this.name = name;
        this.price = price;
        this.capacity = capacity;
        this.sold = 0;
        pricingType = PricingType.REGULAR;
    }

    public String getName() {
        return name;
    }

    public Money getPrice() {
        return price;
    }

    public UUID getId() {
        return id;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getSold() {
        return sold;
    }

    public Event getEvent() {
        return event;
    }

    void setEvent(Event event) {
        this.event = event;
    }

    public OffsetDateTime getEarlyBirdUntil() {
        return earlyBirdUntil;
    }

    public Money getEarlyBirdPrice() {
        if (pricingType == PricingType.EARLY_BIRD)
            return new Money(earlyBirdPrice, price.currency());
        return null;
    }

    public PricingType getPricingType() {
        return pricingType;
    }

    public Set<PromoCode> getTierPromoCodes() {
        return Set.copyOf(tierPromoCodes);
    }

    void reserve(int n){
        if (n <= 0)
            throw new IllegalArgumentException("Must reserve at least 1 seat");

        if (capacity - sold < n)
            throw new EventRuleViolationException("Cannot reserve more than the available amount of seats");

        sold += n;
    }

    void release(int n) {
        if (n <= 0)
            throw new IllegalArgumentException("must release at least 1 seat");

        if (n > sold)
            throw new IllegalArgumentException("Cannot release more than the amount sold");

        sold -= n;
    }

    public void useEarlyBird(Money price, OffsetDateTime until){
        if(Objects.isNull(until))
            throw new IllegalArgumentException("until must not be null");

        if (!price.currency().equals(this.price.currency()))
            throw new EventRuleViolationException("Early bird price cannot be a different currency");

        if (this.price.amount().subtract(price.amount()).signum() <= 0)
            throw new EventRuleViolationException("Early Bird price cannot be higher than regular price");

        if (Money.zero(price.currency()).equals(price))
            throw new EventRuleViolationException("Early bird price cannot be 0");

        earlyBirdPrice = price.amount();
        earlyBirdUntil = until;
        pricingType = PricingType.EARLY_BIRD;
    }

    public void addPromoCode(PromoCode promoCode){
        if(promoCode.type().equals(DiscountType.FIXED)
                && price.amount().subtract(promoCode.value()).signum() <= 0)
            throw new EventRuleViolationException("Fixed discount cannot be larger than price");

        for (PromoCode s : tierPromoCodes) {
            if (s.code().equals(promoCode.code()))
                throw new EventRuleViolationException("No duplicate promo codes");
        }

        tierPromoCodes.add(promoCode);
        pricingType = PricingType.PROMO_CODE;
    }

    public Optional<PromoCode> promoCode(String code){
        for (PromoCode s : tierPromoCodes) {
            if (code.equals(s.code()))
                return Optional.of(s);
        }
        return Optional.empty();
    }
}
