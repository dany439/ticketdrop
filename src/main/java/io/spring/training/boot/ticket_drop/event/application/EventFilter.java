package io.spring.training.boot.ticket_drop.event.application;

import io.spring.training.boot.ticket_drop.event.domain.EventStatus;

import java.time.LocalDate;

/** Optional filters for the event list. A null field means "don't filter on it". */
public record EventFilter(String city, LocalDate from, LocalDate to, EventStatus status) {
}
