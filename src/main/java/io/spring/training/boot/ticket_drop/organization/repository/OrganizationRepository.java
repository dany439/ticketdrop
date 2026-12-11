package io.spring.training.boot.ticket_drop.organization.repository;

import io.spring.training.boot.ticket_drop.organization.domain.Organization;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface OrganizationRepository extends JpaRepository<Organization, UUID> {
}
