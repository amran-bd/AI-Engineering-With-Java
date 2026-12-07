package com.amran.spring.domain;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import org.springframework.stereotype.Component;

import java.util.List;

/** Tools the LLM may call on its own. Exceptions are reported back to the model as tool errors. */
@Component
public class CustomerTools {

    private final CustomerRepository repository;

    public CustomerTools(CustomerRepository repository) {
        this.repository = repository;
    }

    @Tool("Retrieve customer profile: home country, known devices, average transaction amount")
    public Customer getCustomer(@P("Customer id, e.g. C-1001") String customerId) {
        return repository.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown customer: " + customerId));
    }

    @Tool("Retrieve the customer's most recent transactions")
    public List<Transaction> getRecentTransactions(@P("Customer id, e.g. C-1001") String customerId) {
        return repository.recentTransactions(customerId);
    }
}
