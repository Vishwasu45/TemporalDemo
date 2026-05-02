/**
 * HTTP adapters that translate REST calls into Temporal client operations.
 *
 * <p><strong>WorkflowClient responsibilities:</strong> creating typed stubs, starting executions, signalling, querying,
 * cancelling, and terminating. This package demonstrates the smallest useful subset for learning:
 * {@code start}, {@code query}, and {@code signal}.
 *
 * <p><strong>Separation note:</strong> controllers are not workflows. They run in the servlet thread pool while
 * Temporal workers drain task queues on other threads managed by the Spring integration.
 */
package com.example.temporaldemo.api;
