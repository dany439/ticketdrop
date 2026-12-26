package io.spring.training.boot.ticket_drop.organization.application;

import io.spring.training.boot.ticket_drop.organization.application.view.EventRevenue;
import io.spring.training.boot.ticket_drop.organization.application.view.NearlySoldOutEvent;
import io.spring.training.boot.ticket_drop.organization.application.view.PercentageSoldPerTier;

import java.util.List;
import java.util.UUID;

/** Read-side port for the organizer reports (the native SQL lives in infrastructure). */
public interface OrganizationReports {
    List<EventRevenue> revenuePerEvent(UUID orgId);

    List<NearlySoldOutEvent> nearlySoldOut(UUID orgId);

    List<PercentageSoldPerTier> percentageSoldPerTier(UUID orgId);
}
