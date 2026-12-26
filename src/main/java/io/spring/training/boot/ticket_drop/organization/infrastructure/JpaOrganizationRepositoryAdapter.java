package io.spring.training.boot.ticket_drop.organization.infrastructure;

import io.spring.training.boot.ticket_drop.organization.application.OrganizationReports;
import io.spring.training.boot.ticket_drop.organization.application.view.EventRevenue;
import io.spring.training.boot.ticket_drop.organization.application.view.NearlySoldOutEvent;
import io.spring.training.boot.ticket_drop.organization.application.view.PercentageSoldPerTier;
import io.spring.training.boot.ticket_drop.organization.domain.Organization;
import io.spring.training.boot.ticket_drop.organization.domain.OrganizationRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
class JpaOrganizationRepositoryAdapter implements OrganizationRepository, OrganizationReports {

    private final SpringDataOrganizationRepository springData;

    JpaOrganizationRepositoryAdapter(SpringDataOrganizationRepository springData) {
        this.springData = springData;
    }

    @Override
    public Optional<Organization> findById(UUID id) {
        return springData.findById(id);
    }

    @Override
    public boolean existsById(UUID id) {
        return springData.existsById(id);
    }

    @Override
    public List<EventRevenue> revenuePerEvent(UUID orgId) {
        return springData.getRevenuePerEvent(orgId);
    }

    @Override
    public List<NearlySoldOutEvent> nearlySoldOut(UUID orgId) {
        return springData.getNearlySoldOut(orgId);
    }

    @Override
    public List<PercentageSoldPerTier> percentageSoldPerTier(UUID orgId) {
        return springData.getPercentageSoldPerTier(orgId);
    }
}
