/**
 * Activity <em>Definitions</em> and Spring-managed implementations executed outside workflow sandboxing rules.
 *
 * <p><strong>Purpose:</strong> activities encapsulate side effects — HTTP calls, database writes, message publishing,
 * and any logic that need not be deterministically replayed. Temporal executes each activity attempt on a worker
 * thread with plain Java semantics.
 *
 * <p><strong>Idempotency:</strong> activities may run more than once because of retries, worker crashes, or
 * timeouts. Production systems often guard external effects with idempotency keys (the demo uses the business
 * {@code orderId} in log messages to rehearse that idea).
 *
 * <p><strong>Heartbeats:</strong> long activities should heartbeat so Temporal can detect stuck workers and
 * support cancellation propagation. This demo keeps activities short for clarity.
 */
package com.example.temporaldemo.activity;
