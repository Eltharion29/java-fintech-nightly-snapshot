package example;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public final class NightlySnapshotService implements AutoCloseable {
    private final InfraiClient client;
    private final String bucket;
    private final java.util.Set<String> objectKeys = new java.util.LinkedHashSet<>();

    public NightlySnapshotService(InfraiClient client, String bucket) throws Exception {
        this.client = client; this.bucket = bucket; client.createBucket(bucket);
    }

    public String snapshot(LocalDate date, List<PaymentEvent> events) throws Exception {
        List<PaymentEvent> accepted = events.stream().filter(RiskPolicy::allowSnapshot).collect(Collectors.toList());
        String key = "snapshots/" + date + ".json";
        client.headObject(bucket, key);
        String json = "{\"date\":\"" + date + "\",\"events\":" + accepted.size() + "}";
        objectKeys.add(key);
        client.putObject(bucket, key, json);
        return "stored " + key + " (" + accepted.size() + " events)";
    }
    @Override
    public void close() throws Exception {
        Exception failure = null;
        for (String key : objectKeys) {
            try { client.deleteObject(bucket, key); }
            catch (Exception error) {
                if (failure == null) failure = error; else failure.addSuppressed(error);
            }
        }
        try { client.deleteBucket(bucket); }
        catch (Exception error) {
            if (failure == null) failure = error; else failure.addSuppressed(error);
        }
        if (failure != null) throw failure;
    }
}

