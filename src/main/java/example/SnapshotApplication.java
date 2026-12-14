package example;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public final class SnapshotApplication {
    public static void main(String[] args) throws Exception {
        String key = System.getenv("INFRAI_API_KEY");
        if (key == null || key.isBlank()) throw new IllegalStateException("Set INFRAI_API_KEY");
        String bucket = "snapshot-" + java.util.UUID.randomUUID().toString().replace("-", "").substring(0, 20);
        System.out.println("Demo bucket: " + bucket);
        try (var service = new NightlySnapshotService(new InfraiClient(key), bucket)) {
            var events = List.of(new PaymentEvent("p-100", "learner-7", new BigDecimal("24.50"), false, Instant.now()));
            System.out.println(service.snapshot(LocalDate.now(), events));
        }
    }
}
