package com.example.temporaldemo.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Read model exposed by the workflow through a {@link io.temporal.workflow.QueryMethod}.
 *
 * <p><strong>Queries</strong> are synchronous, read-only operations executed against the latest <em>consistent</em>
 * workflow state on the worker. They must not mutate workflow fields unless you deliberately use unrecommended
 * patterns — this type is a snapshot DTO assembled from workflow fields.
 *
 * <p>The {@code stepsCompleted} list teaches <em>choreography visibility</em>: you can surface intermediate
 * progress to operators without waiting for the workflow method to return.
 */
public class DemoOrderStatus implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * High-level phase label for UI / API consumers (not an exhaustive enum to keep the demo approachable).
     */
    private String phase;

    /**
     * Whether a cancel signal has been received and acknowledged by the workflow execution.
     */
    private boolean cancelled;

    /**
     * Human-readable milestones appended as the workflow completes activities (defensive copy on read/write).
     */
    private List<String> stepsCompleted;

    /**
     * Framework constructor for JSON or reflection-based construction.
     */
    public DemoOrderStatus() {
        this.stepsCompleted = new ArrayList<>();
    }

    /**
     * Constructs a status snapshot with copied step history.
     *
     * @param phase current workflow phase label
     * @param cancelled whether cancellation has been requested
     * @param stepsCompleted ordered milestones; copied defensively
     */
    public DemoOrderStatus(String phase, boolean cancelled, List<String> stepsCompleted) {
        this.phase = phase;
        this.cancelled = cancelled;
        this.stepsCompleted = stepsCompleted == null ? new ArrayList<>() : new ArrayList<>(stepsCompleted);
    }

    /**
     * Returns the coarse-grained phase string (for example {@code "STARTED"}, {@code "COMPLETED"}).
     *
     * @return phase or {@code null} if not yet assigned
     */
    public String getPhase() {
        return phase;
    }

    /**
     * Sets the phase label when building a response object from workflow state.
     *
     * @param phase new label
     */
    public void setPhase(String phase) {
        this.phase = phase;
    }

    /**
     * Returns true if a cancellation signal was observed by the workflow.
     *
     * @return cancellation flag
     */
    public boolean isCancelled() {
        return cancelled;
    }

    /**
     * Sets the cancellation flag on the DTO.
     *
     * @param cancelled new value
     */
    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }

    /**
     * Returns an unmodifiable view of milestones recorded so far.
     *
     * @return immutable list of step descriptions
     */
    public List<String> getStepsCompleted() {
        return Collections.unmodifiableList(
                stepsCompleted == null ? Collections.emptyList() : stepsCompleted);
    }

    /**
     * Replaces the milestone list with a defensive copy.
     *
     * @param stepsCompleted new ordered steps; may be {@code null} (treated as empty)
     */
    public void setStepsCompleted(List<String> stepsCompleted) {
        this.stepsCompleted = stepsCompleted == null ? new ArrayList<>() : new ArrayList<>(stepsCompleted);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        DemoOrderStatus that = (DemoOrderStatus) o;
        return cancelled == that.cancelled
                && Objects.equals(phase, that.phase)
                && Objects.equals(stepsCompleted, that.stepsCompleted);
    }

    @Override
    public int hashCode() {
        return Objects.hash(phase, cancelled, stepsCompleted);
    }
}
