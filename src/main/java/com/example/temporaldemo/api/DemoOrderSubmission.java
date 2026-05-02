package com.example.temporaldemo.api;

import com.example.temporaldemo.model.DemoOrderRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.Objects;

/**
 * HTTP request body combining an optional Temporal {@link #temporalWorkflowId} with the validated {@link #order}
 * payload forwarded to the workflow.
 *
 * <p>Splitting the Temporal identifier from business fields highlights an important concept: the
 * <em>Workflow Id</em> is a durable uniqueness key for an execution namespace-wide, while {@code order.orderId} is
 * your domain identifier. They may match for convenience but need not.
 */
public class DemoOrderSubmission {

    /**
     * Explicit Workflow Id to use when starting the execution. When {@code null} or blank, the controller assigns
     * a random UUID so repeated POSTs always create distinct executions.
     *
     * <p><strong>Idempotency tip:</strong> supply the same deterministic Workflow Id when you want “at most one
     * running workflow per business key” semantics — starting twice with the same id yields
     * {@link io.temporal.client.WorkflowExecutionAlreadyStarted}.
     */
    private String temporalWorkflowId;

    /**
     * Domain input validated with the same constraints as if it arrived directly on a REST endpoint.
     */
    @NotNull
    @Valid
    private DemoOrderRequest order;

    /**
     * Framework no-arg constructor.
     */
    public DemoOrderSubmission() {}

    /**
     * Creates a submission with an explicit Temporal Workflow Id override.
     *
     * @param temporalWorkflowId workflow id to use, or {@code null} / blank to auto-generate later
     * @param order validated order payload
     */
    public DemoOrderSubmission(String temporalWorkflowId, DemoOrderRequest order) {
        this.temporalWorkflowId = temporalWorkflowId;
        this.order = order;
    }

    /**
     * Returns the caller-supplied Workflow Id, if any.
     *
     * @return explicit id or {@code null} / blank
     */
    public String getTemporalWorkflowId() {
        return temporalWorkflowId;
    }

    /**
     * Sets the Workflow Id (JSON binding).
     *
     * @param temporalWorkflowId new value
     */
    public void setTemporalWorkflowId(String temporalWorkflowId) {
        this.temporalWorkflowId = temporalWorkflowId;
    }

    /**
     * Returns the nested order body.
     *
     * @return order payload, may be {@code null} before validation
     */
    public DemoOrderRequest getOrder() {
        return order;
    }

    /**
     * Sets the nested order body (JSON binding).
     *
     * @param order new value
     */
    public void setOrder(DemoOrderRequest order) {
        this.order = order;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        DemoOrderSubmission that = (DemoOrderSubmission) o;
        return Objects.equals(temporalWorkflowId, that.temporalWorkflowId) && Objects.equals(order, that.order);
    }

    @Override
    public int hashCode() {
        return Objects.hash(temporalWorkflowId, order);
    }
}
