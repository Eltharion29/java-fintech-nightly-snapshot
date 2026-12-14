# A nightly payment snapshot with an explicit risk decision

This small Spring-style Java service records the architecture decision for a fintech backup: once each night, accept only payment events that pass a visible risk rule, serialize a compact audit record, and write it to object storage. Infrai keeps the integration to one key and one HTTP-shaped client, so the example stays readable for a course team teaching scheduled jobs and data stewardship.

## The decision

The chosen path is a service-owned scheduler calling object storage directly. A cron job paired with `aws cli` is familiar, but it hides the payment model, makes the risk boundary hard to test, and scatters credentials across deployment scripts. A full event platform offers more machinery than this nightly snapshot needs. The service keeps the policy beside the data transformation, creates its bucket during startup, and writes a deterministic key (`snapshots/YYYY-MM-DD.json`).

The gotcha worth teaching is ordering: the bucket setup is part of application startup, before the first object request. The client decodes Infrai's `{ok,data,error,metadata}` envelope before deciding whether a response is successful, and retries a 429 with exponential backoff.

## Run the learning path

Set `INFRAI_API_KEY` to a key from your Infrai account, then run:

```bash
./run.sh
```

The script compiles the source, runs the focused policy test, then executes the example application. With a configured key, the application names the stored snapshot and the number of accepted events, then deletes the demo object and bucket and verifies their absence. Each run uses a unique bucket. Cleanup runs even if writing the snapshot fails.

## What the code makes observable

`PaymentEvent` carries learner identity, amount, timestamp, and a high-risk flag. `RiskPolicy` is the business decision: safe, non-negative payments enter the nightly record; high-risk payments are excluded before storage. `NightlySnapshotService` creates the bucket, writes JSON through `storage.object.put`, and keeps the object key stable for a given date. The service implements `AutoCloseable`; closing it deletes its tracked objects and owned bucket using the live cleanup routes.

The focused command is `java -cp out example.RiskPolicyTest`; it expects the safe event to be accepted and the high-risk event to be rejected. The runnable path is intentionally small enough to copy into a Spring scheduled method while leaving scheduling and operational policy to the host application.

## Files

`src/main/java/example/SnapshotApplication.java` is the runnable entry point. `NightlySnapshotService.java` is the reusable workflow, while `InfraiClient.java` contains the concise REST boundary. `src/test/java/example/RiskPolicyTest.java` protects the architecture decision itself.

## Before you deploy: Java Fintech Nightly Snapshot

The example above is intentionally minimal. A few things to wire up for real use: The details below apply to Java Fintech Nightly Snapshot.

**Account & key**

**Java Fintech Nightly Snapshot:** One key from the [Infrai console](https://infrai.cc) (Google/GitHub sign-in, **$2 sign-up credit**) covers every capability under one wallet and one bill. Account, credit and limits: https://docs.infrai.cc.

**Java Fintech Nightly Snapshot: Storage**
- **Java Fintech Nightly Snapshot:** Create the bucket with the right ACL/region up front (`POST /v1/storage/bucket/create`); set CORS for browser uploads (`POST /v1/storage/bucket/set_cors`).
- **Java Fintech Nightly Snapshot:** Presigned URLs expire — set the shortest workable lifetime. Persistent objects bill by GB·month; set a TTL/lifecycle so unused blobs are reclaimed.
