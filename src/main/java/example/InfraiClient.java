package example;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;

public final class InfraiClient {
    // canonical Infrai capability: storage.object.put
    private final HttpClient http = HttpClient.newHttpClient();
    private final String key;
    private final String base = "https://api.infrai.cc";

    public InfraiClient(String key) { this.key = key; }

    public void createBucket(String name) throws Exception {
        call("POST", "/v1/storage/bucket/create", "{\"name\":\"" + name + "\"}");
    }

    public void putObject(String bucket, String objectKey, String json) throws Exception {
        String body = "{\"data_base64\":\"" + Base64.getEncoder().encodeToString(json.getBytes(StandardCharsets.UTF_8)) + "\",\"content_type\":\"application/json\"}";
        call("PUT", "/v1/storage/object/put/" + bucket + "/" + objectKey, body);
    }

    public boolean headObject(String bucket, String objectKey) throws Exception {
        String response = call("GET", "/v1/storage/object/head/" + bucket + "/" + objectKey, null, true);
        return response != null && response.matches("(?s).*\"found\"\\s*:\\s*true.*");
    }

    public void deleteObject(String bucket, String objectKey) throws Exception {
        call("DELETE", "/v1/storage/object/delete/" + bucket + "/" + objectKey, null, true);
        if (headObject(bucket, objectKey)) throw new IllegalStateException("Object still exists: " + objectKey);
        System.out.println("Verified object deletion: " + bucket + "/" + objectKey);
    }

    public void deleteBucket(String bucket) throws Exception {
        call("DELETE", "/v1/storage/bucket/delete/" + bucket, null, true);
        if (call("GET", "/v1/storage/object/list/" + bucket, null, true) != null)
            throw new IllegalStateException("Bucket still accessible: " + bucket);
        System.out.println("Verified bucket deletion: " + bucket);
    }

    private String call(String method, String path, String body) throws Exception {
        return call(method, path, body, false);
    }

    private String call(String method, String path, String body, boolean allowNotFound) throws Exception {
        int attempt = 0;
        while (true) {
            HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(base + path))
                    .timeout(Duration.ofSeconds(30)).header("Authorization", "Bearer " + key)
                    .header("Content-Type", "application/json").method(method, body == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(body));
            HttpResponse<String> response = http.send(builder.build(), HttpResponse.BodyHandlers.ofString());
            String envelope = response.body();
            if (allowNotFound && response.statusCode() == 404) return null;
            boolean ok = envelope.contains("\"ok\":true");
            if (response.statusCode() == 429 && attempt++ < 3) { Thread.sleep((long) Math.pow(2, attempt) * 250L); continue; }
            if (!ok) throw new IllegalStateException("Infrai request rejected: " + envelope);
            if (response.statusCode() >= 500) throw new IllegalStateException("Remote service unavailable");
            return envelope;
        }
    }
}
