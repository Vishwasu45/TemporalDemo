package com.example.temporaldemo.workflow;

import com.example.temporaldemo.model.DemoOrderRequest;
import com.example.temporaldemo.model.DemoOrderResult;
import com.example.temporaldemo.model.DemoOrderStatus;
import io.temporal.workflow.QueryMethod;
import io.temporal.workflow.SignalMethod;
import io.temporal.workflow.WorkflowInterface;
import io.temporal.workflow.WorkflowMethod;

/**
 * Temporal <em>workflow definition</em> for a contrived “place order” flow used purely for learning.
 *
 * <p>This interface is the public contract of the workflow type. Temporal generates a <em>workflow type</em>
 * string from the interface name (unless customized). Clients obtain a stub of this interface to start executions
 * or interact with existing ones.
 *
 * <p>Implementations must be registered on a worker that polls the same task queue used when starting work.
 *
 * @see DemoOrderWorkflowImpl for the orchestration logic and activity scheduling
 */
@WorkflowInterface
public interface DemoOrderWorkflow {

    /**
     * Primary workflow method. A running {@code Workflow Execution} begins by invoking this method with the
     * arguments supplied via {@link io.temporal.client.WorkflowOptions.Builder#setWorkflowTaskQueue(String)} and
     * {@link io.temporal.client.WorkflowClient#newWorkflowStub(Class, io.temporal.client.WorkflowOptions)}.
     *
     * <p>This method is expected to contain only orchestration: call activities, decide branching, and manage
     * durable timers. Long-running blocking I/O belongs in activities.
     *
     * @param request immutable-ish input describing the fake order; persisted in history
     * @return aggregate outcome surfaced to callers via {@code getResult} APIs
     */
    @WorkflowMethod
    DemoOrderResult fulfillOrder(DemoOrderRequest request);

    /**
     * Query handler exposing read-only workflow state to external observers (REST, CLI, UI).
     *
     * <p>Queries must not mutate workflow fields in production code. They execute on the same worker code that
     * replays the workflow, so keep them fast and side-effect free.
     *
     * @return snapshot of progress suitable for demos
     */
    @QueryMethod
    DemoOrderStatus getStatus();

    /**
     * Signal handler demonstrating asynchronous external input.
     *
     * <p>Signals may arrive while the main workflow method is blocked inside an activity or timer. This demo
     * sets a boolean flag read between orchestration steps; more advanced patterns await signals with
     * {@link io.temporal.workflow.Workflow#await(java.time.Duration, java.util.function.Supplier)}.
     */
    @SignalMethod
    void requestCancel();
}
