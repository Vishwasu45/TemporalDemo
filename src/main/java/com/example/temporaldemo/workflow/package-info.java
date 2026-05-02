/**
 * Workflow <em>Definitions</em>: the Temporal-facing interface plus the deterministic orchestration implementation.
 *
 * <p><strong>Determinism rule (critical):</strong> workflow code is re-executed from history whenever the worker
 * replays an execution. Therefore workflow methods must not perform non-deterministic operations directly — no
 * random numbers, wall-clock time, network I/O, or database calls unless you use Temporal-safe APIs like
 * {@link io.temporal.workflow.Workflow#randomUUID()}, {@link io.temporal.workflow.Workflow#sleep(Duration)},
 * or side-effectful code inside activities.
 *
 * <p><strong>Task queue:</strong> {@link com.example.temporaldemo.model.DemoTemporalProperties#DEMO_TASK_QUEUE}
 * binds worker pollers, workflow tasks, and client starts together.
 *
 * <p><strong>Signals vs queries:</strong> signals deliver external events that may mutate workflow state; queries
 * are read-only observers that must not block or perform heavy work.
 */
package com.example.temporaldemo.workflow;
