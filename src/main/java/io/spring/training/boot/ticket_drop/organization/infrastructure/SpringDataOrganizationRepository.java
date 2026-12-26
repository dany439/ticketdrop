package io.spring.training.boot.ticket_drop.organization.infrastructure;

import io.spring.training.boot.ticket_drop.organization.application.view.EventRevenue;
import io.spring.training.boot.ticket_drop.organization.application.view.NearlySoldOutEvent;
import io.spring.training.boot.ticket_drop.organization.application.view.PercentageSoldPerTier;
import io.spring.training.boot.ticket_drop.organization.domain.Organization;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

interface SpringDataOrganizationRepository extends JpaRepository<Organization, UUID> {
    @Query(value = "SELECT e.title AS title, SUM(o.quantity * o.price_per_seat) AS revenue\n" +
            "       FROM events AS e join ticket_tiers AS t ON e.id = t.event_id\n" +
            "       JOIN order_items AS o ON o.ticket_tier_id = t.id\n" +
            "       JOIN orders ON orders.id = o.order_id AND orders.status='CONFIRMED'\n" +
            "       WHERE e.org_id = :id\n" +
            "    GROUP BY e.id, e.title\n" +
            "    ORDER BY 2 DESC", nativeQuery = true)
    List<EventRevenue> getRevenuePerEvent(@Param("id") UUID id);

    @Query(value= """
                    SELECT e.title AS title
                        FROM events e JOIN ticket_tiers t ON e.id = t.event_id
                        WHERE e.org_id = :id
                        GROUP BY e.id, e.title
                        HAVING (SUM((capacity - sold)) * 100.0 / SUM(t.capacity) < 10.0)
                        ORDER BY SUM((capacity - sold)) * 100.0 / SUM(t.capacity) ASC
                    """, nativeQuery = true)
    List<NearlySoldOutEvent> getNearlySoldOut(@Param("id") UUID id);

    @Query(value = """
                    SELECT e.title AS title, t.name AS "tierName", t.sold AS sold, t.capacity AS capacity, round(sold*100.0/capacity, 1) AS "percentageSold"
                        FROM events e JOIN ticket_tiers t ON e.id = t.event_id
                        WHERE e.org_id = :id
                        ORDER BY e.start_date_time, t.name
                    """, nativeQuery = true)
    List<PercentageSoldPerTier> getPercentageSoldPerTier(@Param("id") UUID id);

}
