package com.amran.spring.domain;

import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/** Demo data. Swap for a JPA/JDBC repository in a real service. */
@Repository
public class CustomerRepository {

    private static final Instant NOW = Instant.now();

    private final Map<String, Customer> customers = Map.of(
            "C-1001", new Customer("C-1001", "Aiko Tanaka", "JP", Set.of("dev-aiko-phone", "dev-aiko-laptop"), 8_500),
            "C-1002", new Customer("C-1002", "Somchai Prasert", "TH", Set.of("dev-somchai-phone"), 1_200));

    private final Map<String, List<Transaction>> history = Map.of(
            "C-1001", List.of(
                    new Transaction("C-1001", new BigDecimal("7200"), "USD", "JP", "dev-aiko-phone", NOW.minus(3, ChronoUnit.DAYS)),
                    new Transaction("C-1001", new BigDecimal("9100"), "USD", "JP", "dev-aiko-laptop", NOW.minus(9, ChronoUnit.DAYS))),
            "C-1002", List.of(
                    new Transaction("C-1002", new BigDecimal("950"), "USD", "TH", "dev-somchai-phone", NOW.minus(2, ChronoUnit.DAYS)),
                    new Transaction("C-1002", new BigDecimal("1400"), "USD", "TH", "dev-somchai-phone", NOW.minus(6, ChronoUnit.DAYS))));

    public Optional<Customer> findById(String id) {
        return Optional.ofNullable(customers.get(id));
    }

    public List<Transaction> recentTransactions(String id) {
        return history.getOrDefault(id, List.of());
    }
}
