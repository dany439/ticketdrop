package io.spring.training.boot.ticket_drop.order.infrastructure;

import io.spring.training.boot.ticket_drop.order.domain.Hold;
import io.spring.training.boot.ticket_drop.order.domain.HoldRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
class JpaHoldRepositoryAdapter implements HoldRepository {

    private final SpringDataHoldRepository springData;

    JpaHoldRepositoryAdapter(SpringDataHoldRepository springData) {
        this.springData = springData;
    }

    @Override
    public Optional<Hold> findById(UUID id) {
        return springData.findById(id);
    }
}
