package io.spring.training.boot.ticket_drop.organization.api;

import io.spring.training.boot.ticket_drop.organization.application.view.EventRevenue;
import io.spring.training.boot.ticket_drop.organization.application.view.NearlySoldOutEvent;
import io.spring.training.boot.ticket_drop.organization.application.view.PercentageSoldPerTier;
import io.spring.training.boot.ticket_drop.organization.application.OrganizationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping(path = "/organizations")
public class OrganizationController {

    private final OrganizationService organizationService;
    public OrganizationController(OrganizationService organizationService) {
        this.organizationService = organizationService;
    }

    @GetMapping("/{id}/reports/revenue")
    public ResponseEntity<List<EventRevenue>> getEventRevenue(@PathVariable("id") UUID id){
        var response = organizationService.getRevenuePerEvent(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/reports/nearly-sold-out")
    public ResponseEntity<List<NearlySoldOutEvent>> getNearlySoldOut(@PathVariable("id") UUID id){
        var response = organizationService.getNearlySoldOut(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/reports/sell-through")
    public ResponseEntity<List<PercentageSoldPerTier>> getPercentageSoldPerTier(@PathVariable("id") UUID id){
        var response = organizationService.getPercentageSoldPerTier(id);
        return ResponseEntity.ok(response);
    }
}
