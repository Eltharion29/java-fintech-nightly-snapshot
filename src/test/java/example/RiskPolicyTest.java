package example;

import java.math.BigDecimal;
import java.time.Instant;

public final class RiskPolicyTest {
    public static void main(String[] args) {
        var safe = new PaymentEvent("ok", "learner", BigDecimal.TEN, false, Instant.EPOCH);
        var risky = new PaymentEvent("risk", "learner", BigDecimal.TEN, true, Instant.EPOCH);
        if (!RiskPolicy.allowSnapshot(safe) || RiskPolicy.allowSnapshot(risky)) throw new AssertionError("risk policy decision changed");
        System.out.println("RiskPolicyTest passed: safe accepted, high-risk rejected");
    }
}
