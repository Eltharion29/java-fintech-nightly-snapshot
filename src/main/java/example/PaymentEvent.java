package example;

import java.math.BigDecimal;
import java.time.Instant;

public record PaymentEvent(String id, String learnerId, BigDecimal amount, boolean highRisk, Instant occurredAt) {}
