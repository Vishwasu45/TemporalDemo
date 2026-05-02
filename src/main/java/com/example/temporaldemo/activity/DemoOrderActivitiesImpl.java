package com.example.temporaldemo.activity;

import com.example.temporaldemo.model.DemoTemporalProperties;
import io.temporal.activity.Activity;
import io.temporal.spring.boot.ActivityImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Concrete activity implementation executed by the Temporal worker thread pool.
 *
 * <p>This class is a Spring {@link Component} so dependency injection remains available for real integrations
 * (repositories, {@code WebClient} beans, etc.). For the learning demo we only log and simulate failures.
 *
 * <p><strong>Attempt-aware behavior:</strong> {@link io.temporal.activity.Activity#getExecutionContext()} exposes
 * the current attempt number. {@link #processPayment(String, long)} throws when {@code attempt == 1} so the
 * second attempt (after retry backoff) succeeds — watch this in the Web UI event history.
 */
@Component
@ActivityImpl(taskQueues = DemoTemporalProperties.DEMO_TASK_QUEUE)
public class DemoOrderActivitiesImpl implements DemoOrderActivities {

    private static final Logger log = LoggerFactory.getLogger(DemoOrderActivitiesImpl.class);

    /**
     * Structured stdout logging differentiates activity progress during demos.
     *
     * @param orderId echoed correlation id
     * @param itemId item key
     * @param quantity reserved units
     */
    @Override
    public void reserveInventory(String orderId, String itemId, int quantity) {
        log.info(
                "[Activity:reserveInventory] orderId={} itemId={} qty={} (simulated success)",
                orderId,
                itemId,
                quantity);
    }

    /**
     * Simulates a flaky payment provider: fails the first attempt, succeeds thereafter.
     *
     * <p><strong>Why inside the activity?</strong> Workflows must remain deterministic; random failures belong in
     * activities where each attempt is a fresh execution that Temporal can retry with backoff.
     *
     * @param orderId echoed correlation id
     * @param amountCents charged amount in cents
     * @throws IllegalStateException simulated transient failure on the first attempt only
     */
    @Override
    public void processPayment(String orderId, long amountCents) {
        int attempt = Activity.getExecutionContext().getInfo().getAttempt();
        log.info(
                "[Activity:processPayment] orderId={} amountCents={} attempt={}",
                orderId,
                amountCents,
                attempt);

        if (attempt < 2) {
            throw new IllegalStateException(
                    "Simulated transient payment failure on attempt " + attempt + " for order " + orderId);
        }

        log.info("[Activity:processPayment] orderId={} payment succeeded after retry.", orderId);
    }

    /**
     * Final fulfillment step logging hook for classroom tracing.
     *
     * @param orderId echoed correlation id
     */
    @Override
    public void scheduleShipment(String orderId) {
        log.info("[Activity:scheduleShipment] orderId={} shipment scheduled (simulated).", orderId);
    }
}
