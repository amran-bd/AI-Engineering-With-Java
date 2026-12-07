package com.amran.spring.web;

import com.amran.spring.ai.FraudAnalyst;
import com.amran.spring.ai.FraudAssessment;
import com.amran.spring.domain.Transaction;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.Instant;

@RestController
@RequestMapping("/api/fraud")
public class FraudController {

    public record TransactionRequest(
            @NotBlank String customerId,
            @NotNull @Positive BigDecimal amount,
            @NotBlank String currency,
            @NotBlank String country,
            @NotBlank String deviceId,
            Instant timestamp) {

        Transaction toTransaction() {
            return new Transaction(customerId, amount, currency, country, deviceId,
                    timestamp != null ? timestamp : Instant.now());
        }
    }

    private final FraudAnalyst analyst;

    public FraudController(FraudAnalyst analyst) {
        this.analyst = analyst;
    }

    @PostMapping("/assess")
    public FraudAssessment assess(@Valid @RequestBody TransactionRequest request) {
        return analyst.assess(request.toTransaction().toString());
    }
}
