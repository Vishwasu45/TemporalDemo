package com.example.temporaldemo.api;

import java.util.Objects;

/**
 * Response returned after {@link DemoOrderController} successfully schedules a workflow start.
 *
 * <p>Starting a workflow is asynchronous from the cluster’s perspective: this response only means Temporal accepted
 * the start request. Use queries or the Web UI to observe progress.
 */
public class DemoOrderStartResponse {

    /**
     * Workflow Id used for subsequent query/signal routes.
     */
    private String workflowId;

    /**
     * Echo of the business {@code orderId} for humans scanning logs.
     */
    private String businessOrderId;

    /**
     * Friendly sentence reminding learners to open the Temporal UI.
     */
    private String hint;

    /**
     * No-arg constructor for JSON serialization symmetry.
     */
    public DemoOrderStartResponse() {}

    /**
     * Fully populates the REST response body.
     *
     * @param workflowId Temporal Workflow Id just started
     * @param businessOrderId domain identifier echoed for convenience
     * @param hint operator-facing sentence
     */
    public DemoOrderStartResponse(String workflowId, String businessOrderId, String hint) {
        this.workflowId = workflowId;
        this.businessOrderId = businessOrderId;
        this.hint = hint;
    }

    /**
     * Returns the Temporal Workflow Id for follow-up API calls.
     *
     * @return workflow id string
     */
    public String getWorkflowId() {
        return workflowId;
    }

    /**
     * Sets the Workflow Id on the DTO.
     *
     * @param workflowId new value
     */
    public void setWorkflowId(String workflowId) {
        this.workflowId = workflowId;
    }

    /**
     * Returns the business order identifier echoed from the submitted payload.
     *
     * @return business id
     */
    public String getBusinessOrderId() {
        return businessOrderId;
    }

    /**
     * Sets the business order identifier on the DTO.
     *
     * @param businessOrderId new value
     */
    public void setBusinessOrderId(String businessOrderId) {
        this.businessOrderId = businessOrderId;
    }

    /**
     * Returns the instructional hint string.
     *
     * @return hint text
     */
    public String getHint() {
        return hint;
    }

    /**
     * Sets the instructional hint string.
     *
     * @param hint new value
     */
    public void setHint(String hint) {
        this.hint = hint;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        DemoOrderStartResponse that = (DemoOrderStartResponse) o;
        return Objects.equals(workflowId, that.workflowId)
                && Objects.equals(businessOrderId, that.businessOrderId)
                && Objects.equals(hint, that.hint);
    }

    @Override
    public int hashCode() {
        return Objects.hash(workflowId, businessOrderId, hint);
    }
}
