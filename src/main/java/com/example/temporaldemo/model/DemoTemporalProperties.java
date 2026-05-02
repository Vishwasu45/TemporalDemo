package com.example.temporaldemo.model;

/**
 * Shared string constants for this demo so REST code, workflow annotations, and YAML stay aligned.
 *
 * <p>The task queue name must match {@code spring.temporal.workers[].task-queue} in {@code application.yml} and
 * the {@code taskQueues} attributes on {@link io.temporal.spring.boot.WorkflowImpl} /
 * {@link io.temporal.spring.boot.ActivityImpl}.
 *
 * <p><strong>Why a constant?</strong> A mismatch between client {@link io.temporal.client.WorkflowOptions} and
 * worker polling configuration is a frequent “tasks never run” issue. Centralizing the literal reduces copy/paste
 * errors when learning.
 */
public final class DemoTemporalProperties {

    /**
     * Logical name of the task queue both the worker polls and workflow executions use.
     *
     * <p><strong>Vocabulary:</strong> a <em>task queue</em> is how the Temporal service routes tasks to workers.
     * Multiple workers may poll the same queue for horizontal scale.
     */
    public static final String DEMO_TASK_QUEUE = "demo-task-queue";

    private DemoTemporalProperties() {}
}
