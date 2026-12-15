package io.spring.training.boot.ticket_drop.organization.application;

import io.spring.training.boot.ticket_drop.organization.application.view.EventRevenue;
import io.spring.training.boot.ticket_drop.organization.application.view.NearlySoldOutEvent;
import io.spring.training.boot.ticket_drop.organization.application.view.PercentageSoldPerTier;
import io.spring.training.boot.ticket_drop.organization.domain.OrganizationNotFoundException;
import io.spring.training.boot.ticket_drop.organization.infrastructure.OrganizationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class OrganizationService {
    private final OrganizationRepository organizationRepository;

    public OrganizationService(OrganizationRepository organizationRepository) {
        this.organizationRepository = organizationRepository;
    }

    public List<EventRevenue> getRevenuePerEvent(UUID id) {
        requireExists(id);
        return organizationRepository.getRevenuePerEvent(id);
    }

    public List<NearlySoldOutEvent> getNearlySoldOut(UUID id) {
        requireExists(id);
        return organizationRepository.getNearlySoldOut(id);
    }

    public List<PercentageSoldPerTier> getPercentageSoldPerTier(UUID id) {
        requireExists(id);
        return organizationRepository.getPercentageSoldPerTier(id);
    }

    // An unknown org would otherwise return an empty list, which looks like "no sales" instead of "no such org".
    private void requireExists(UUID id) {
        if (!organizationRepository.existsById(id)) {
            throw new OrganizationNotFoundException(id);
        }
    }
}
