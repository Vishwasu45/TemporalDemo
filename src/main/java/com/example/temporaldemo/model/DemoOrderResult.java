package com.example.temporaldemo.model;

import java.io.Serializable;
import java.util.Objects;

/**
 * Terminal return value of {@link com.example.temporaldemo.workflow.DemoOrderWorkflow#fulfillOrder(DemoOrderRequest)}.
 *
 * <p>When the workflow method completes successfully, Temporal records a <em>WorkflowExecutionCompleted</em> event
 * carrying this payload. Clients may retrieve results via
 * {@link io.temporal.client.WorkflowStub#getResult(Class)} or typed workflow stub equivalents.
 *
 * <p>For early cancellation, the workflow still returns a result object with {@link #isSuccess()} {@code false}
 * so REST callers receive a deterministic outcome without throwing across process boundaries.
 */
public class DemoOrderResult implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Echo of the business order id for correlation in logs and API responses.
     */
    private String orderId;

    /**
     * {@code true} if all activities completed without cancellation; {@code false} if cancelled or failed logically.
     */
    private boolean success;

    /**
     * Human-readable explanation suitable for demos (not an error code enum).
     */
    private String message;

    /**
     * Framework no-arg constructor.
     */
    public DemoOrderResult() {}

    /**
     * Creates a workflow outcome description.
     *
     * @param orderId business order identifier echoed back to callers
     * @param success whether the workflow considers the order fulfilled
     * @param message narrative summary for operators
     */
    public DemoOrderResult(String orderId, boolean success, String message) {
        this.orderId = orderId;
        this.success = success;
        this.message = message;
    }

    /**
     * Returns the correlated business order id.
     *
     * @return order id or {@code null} if unset
     */
    public String getOrderId() {
        return orderId;
    }

    /**
     * Sets the business order id on the DTO.
     *
     * @param orderId new value
     */
    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    /**
     * Returns whether the workflow finished in a success state.
     *
     * @return success flag
     */
    public boolean isSuccess() {
        return success;
    }

    /**
     * Sets the success flag on the DTO.
     *
     * @param success new value
     */
    public void setSuccess(boolean success) {
        this.success = success;
    }

    /**
     * Returns the explanatory message shown to demo users.
     *
     * @return message text or {@code null}
     */
    public String getMessage() {
        return message;
    }

    /**
     * Sets the explanatory message.
     *
     * @param message new value
     */
    public void setMessage(String message) {
        this.message = message;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        DemoOrderResult that = (DemoOrderResult) o;
        return success == that.success && Objects.equals(orderId, that.orderId) && Objects.equals(message, that.message);
    }

    @Override
    public int hashCode() {
        return Objects.hash(orderId, success, message);
    }
}
