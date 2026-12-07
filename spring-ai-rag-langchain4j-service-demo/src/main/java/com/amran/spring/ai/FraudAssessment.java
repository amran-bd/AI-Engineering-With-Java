package com.amran.spring.ai;

/** Typed, structured LLM output (maps to the article's example JSON). */
public record FraudAssessment(
        RiskLevel riskLevel,
        double confidence,
        String reason,
        String recommendation) {

    public enum RiskLevel { LOW, MEDIUM, HIGH }
}
