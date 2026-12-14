package example;

public final class RiskPolicy {
    private RiskPolicy() {}

    public static boolean allowSnapshot(PaymentEvent event) {
        return !event.highRisk() && event.amount().signum() >= 0;
    }
}
