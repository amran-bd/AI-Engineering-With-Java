package com.amran.spring.ai;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface FraudAnalyst {

    @SystemMessage("""
            You are a fraud investigation analyst at a financial institution.
            Use the available tools to look up the customer's profile and recent transactions
            before deciding. Compare the new transaction with the customer's normal behaviour
            (home country, known devices, typical amounts).
            Rules: confidence is between 0 and 1. Keep the reason to one or two sentences.
            Recommend manual review for HIGH risk.
            """)
    @UserMessage("Assess this transaction for fraud risk: {{transaction}}")
    FraudAssessment assess(@V("transaction") String transaction);
}
