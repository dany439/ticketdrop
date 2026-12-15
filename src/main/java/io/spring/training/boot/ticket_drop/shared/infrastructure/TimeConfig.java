package io.spring.training.boot.ticket_drop.shared.infrastructure;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/**
 * Use cases take "now" from this Clock instead of calling OffsetDateTime.now(),
 * so tests can pin the time (early-bird cut-offs, hold expiry).
 */
@Configuration
public class TimeConfig {

    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }
}
