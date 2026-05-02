package com.example.temporaldemo.workflow;

import com.example.temporaldemo.activity.DemoOrderActivities;
import com.example.temporaldemo.model.DemoOrderRequest;
import com.example.temporaldemo.model.DemoOrderResult;
import com.example.temporaldemo.model.DemoOrderStatus;
import com.example.temporaldemo.model.DemoTemporalProperties;
import io.temporal.activity.ActivityOptions;
import io.temporal.common.RetryOptions;
import io.temporal.spring.boot.WorkflowImpl;
import io.temporal.workflow.Workflow;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Deterministic orchestration for {@link DemoOrderWorkflow}.
 *
 * <p>This class is instantiated by the Temporal SDK worker when executing a workflow task. Its fields represent
 * <em>durable workflow state</em> reconstructed during replay from workflow history.
 *
 * <p><strong>Activities:</strong> each call to the activities stub generates schedule/complete events in history.
 * The SDK replays those completions on subsequent workflow task executions without re-invoking the activity
 * implementation unless a retry or failure-recovery path dictates it.
 *
 * <p><strong>Retries in this demo:</strong> {@link #activityOptions()} configures exponential backoff for
 * activities. The payment activity deliberately fails on its first attempt so you can observe automatic retries in
 * the Temporal Web UI.
 */
@WorkflowImpl(taskQueues = DemoTemporalProperties.DEMO_TASK_QUEUE)
public class DemoOrderWorkflowImpl implements DemoOrderWorkflow {

    /** Latest phase label reflected in {@link #getStatus()} for visibility. */
    private String phase = "STARTED";

    /** Set to {@code true} when {@link #requestCancel()} signal runs. */
    private boolean cancelled;

    /** Append-only milestone log surfaced through queries. */
    private final List<String> stepsCompleted = new ArrayList<>();

    private final DemoOrderActivities activities =
            Workflow.newActivityStub(DemoOrderActivities.class, activityOptions());

    /**
     * Builds activity invocation options applied to all activities in this workflow unless overridden per stub.
     *
     * <p><strong>Timeouts:</strong> {@code startToCloseTimeout} bounds a single activity attempt from dispatch
     * to completion. {@code scheduleToCloseTimeout} bounds cumulative scheduling across all attempts (including
     * retries).
     *
     * <p><strong>Retries:</strong> {@link RetryOptions} describe backoff for <em>activity task</em> failures.
     * Workflow task failures follow different rules — consult Temporal documentation for the distinction.
     *
     * @return configured {@link ActivityOptions} reused by the stub
     */
    private static ActivityOptions activityOptions() {
        return ActivityOptions.newBuilder()
                .setStartToCloseTimeout(Duration.ofSeconds(10))
                .setScheduleToCloseTimeout(Duration.ofMinutes(2))
                .setRetryOptions(
                        RetryOptions.newBuilder()
                                .setInitialInterval(Duration.ofMillis(300))
                                .setBackoffCoefficient(2.0)
                                .setMaximumAttempts(5)
                                .build())
                .build();
    }

    /**
     * Runs the demo sequence: reserve inventory, charge payment, schedule shipment — unless cancelled between
     * steps.
     *
     * <p>Each step records a milestone in {@link #stepsCompleted} so {@link #getStatus()} exposes progress.
     *
     * @param request input describing the pretend order
     * @return success result or a cancellation outcome
     */
    @Override
    public DemoOrderResult fulfillOrder(DemoOrderRequest request) {
        recordStep("Workflow accepted request for business orderId=" + request.getOrderId());
        phase = "RESERVING";

        if (cancelled) {
            return cancelledResult(request.getOrderId());
        }

        activities.reserveInventory(request.getOrderId(), request.getItemId(), request.getQuantity());
        recordStep("Inventory reserved");
        phase = "PAYING";

        if (cancelled) {
            return cancelledResult(request.getOrderId());
        }

        activities.processPayment(request.getOrderId(), request.getAmountCents());
        recordStep("Payment captured");
        phase = "SHIPPING";

        if (cancelled) {
            return cancelledResult(request.getOrderId());
        }

        activities.scheduleShipment(request.getOrderId());
        recordStep("Shipment scheduled");
        phase = "COMPLETED";

        return new DemoOrderResult(
                request.getOrderId(),
                true,
                "Demo order fulfilled successfully through Temporal activities.");
    }

    /**
     * Query implementation returning an immutable-friendly snapshot DTO.
     *
     * @return current status view
     */
    @Override
    public DemoOrderStatus getStatus() {
        return new DemoOrderStatus(phase, cancelled, stepsCompleted);
    }

    /**
     * Signal implementation marking the execution for cooperative cancellation between activities.
     *
     * <p>This does not forcibly terminate in-flight activity attempts; it prevents subsequent steps once observed.
     */
    @Override
    public void requestCancel() {
        cancelled = true;
        phase = "CANCEL_REQUESTED";
        recordStep("Cancel signal received");
    }

    /**
     * Appends a milestone string and updates durable workflow memory.
     *
     * @param step human-readable description stored in workflow state
     */
    private void recordStep(String step) {
        stepsCompleted.add(step);
    }

    /**
     * Builds a {@link DemoOrderResult} indicating cancellation was honored before completion.
     *
     * @param orderId business order identifier echoed for correlation
     * @return non-success result explaining cancellation
     */
    private DemoOrderResult cancelledResult(String orderId) {
        phase = "CANCELLED";
        return new DemoOrderResult(
                orderId,
                false,
                "Demo order stopped after cancellation signal; subsequent activities were skipped.");
    }
}
