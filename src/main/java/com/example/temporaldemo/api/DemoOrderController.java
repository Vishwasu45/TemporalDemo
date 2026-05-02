package com.example.temporaldemo.api;

import com.example.temporaldemo.model.DemoOrderRequest;
import com.example.temporaldemo.model.DemoOrderStatus;
import com.example.temporaldemo.model.DemoTemporalProperties;
import com.example.temporaldemo.workflow.DemoOrderWorkflow;
import io.temporal.client.WorkflowClient;
import io.temporal.client.WorkflowExecutionAlreadyStarted;
import io.temporal.client.WorkflowNotFoundException;
import io.temporal.client.WorkflowOptions;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST façade over {@link WorkflowClient} operations for the demo order workflow.
 *
 * <p>Endpoints deliberately map 1:1 with common lifecycle operations you will use in real services:
 *
 * <ul>
 *   <li><strong>POST</strong> — {@link WorkflowClient#start(Object)} via typed stub method reference
 *   <li><strong>GET</strong> — {@link DemoOrderWorkflow#getStatus()} query through a stub bound to an existing Workflow Id
 *   <li><strong>POST cancel</strong> — {@link DemoOrderWorkflow#requestCancel()} signal
 * </ul>
 */
@RestController
@RequestMapping("/api/demo-orders")
public class DemoOrderController {

    private final WorkflowClient workflowClient;

    /**
     * Constructs the controller with the auto-configured {@link WorkflowClient} bean supplied by the Temporal
     * Spring Boot starter.
     *
     * @param workflowClient client used to create stubs (must not be {@code null})
     */
    public DemoOrderController(WorkflowClient workflowClient) {
        this.workflowClient = workflowClient;
    }

    /**
     * Starts a {@link DemoOrderWorkflow} execution on {@link DemoTemporalProperties#DEMO_TASK_QUEUE}.
     *
     * <p>The Temporal Workflow Id is chosen as follows:
     *
     * <ol>
     *   <li>If {@link DemoOrderSubmission#getTemporalWorkflowId()} is non-blank, that value is used.
     *   <li>Otherwise a random UUID string is generated so every POST creates a fresh execution by default.
     * </ol>
     *
     * <p><strong>Learning checkpoint:</strong> open http://localhost:8080 after starting the compose stack, locate
     * the new Workflow Id, and watch activity retries triggered by {@code processPayment}.
     *
     * @param submission validated request wrapper containing nested {@link DemoOrderRequest}
     * @return HTTP 202 with identifiers, HTTP 409 if the Workflow Id already exists, or HTTP 400 for validation errors
     */
    @PostMapping
    public ResponseEntity<DemoOrderStartResponse> startDemoOrder(@Valid @RequestBody DemoOrderSubmission submission) {
        DemoOrderRequest order = submission.getOrder();
        String workflowId =
                submission.getTemporalWorkflowId() == null || submission.getTemporalWorkflowId().isBlank()
                        ? UUID.randomUUID().toString()
                        : submission.getTemporalWorkflowId().trim();

        DemoOrderWorkflow stub =
                workflowClient.newWorkflowStub(
                        DemoOrderWorkflow.class,
                        WorkflowOptions.newBuilder()
                                .setTaskQueue(DemoTemporalProperties.DEMO_TASK_QUEUE)
                                .setWorkflowId(workflowId)
                                .build());

        try {
            WorkflowClient.start(stub::fulfillOrder, order);
        } catch (WorkflowExecutionAlreadyStarted e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(
                            new DemoOrderStartResponse(
                                    workflowId,
                                    order.getOrderId(),
                                    "Workflow already exists for temporalWorkflowId="
                                            + workflowId
                                            + ". Use a new id or query the existing run."));
        }

        DemoOrderStartResponse body =
                new DemoOrderStartResponse(
                        workflowId,
                        order.getOrderId(),
                        "Started.workflow — open Temporal UI (port 8080) and query using Workflow Id.");

        return ResponseEntity.status(HttpStatus.ACCEPTED).body(body);
    }

    /**
     * Executes a strongly consistent {@link DemoOrderWorkflow#getStatus()} query against the live execution.
     *
     * <p>Queries do not mutate workflow state and return quickly relative to the workflow’s overall runtime.
     *
     * @param workflowId Temporal Workflow Id used when the execution started
     * @return HTTP 200 with {@link DemoOrderStatus}, or HTTP 404 if no such execution exists for the default namespace
     */
    @GetMapping("/{workflowId}/status")
    public ResponseEntity<DemoOrderStatus> getStatus(@PathVariable String workflowId) {
        DemoOrderWorkflow stub = workflowClient.newWorkflowStub(DemoOrderWorkflow.class, workflowId);
        try {
            return ResponseEntity.ok(stub.getStatus());
        } catch (WorkflowNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Sends an asynchronous cancellation {@link DemoOrderWorkflow#requestCancel()} signal.
     *
     * <p>The workflow implementation cooperatively stops scheduling new activities once it observes the flag; this
     * differs from {@link WorkflowClient#newWorkflowStub(Class, String)} cancellation APIs which are not shown here.
     *
     * @param workflowId Temporal Workflow Id to signal
     * @return HTTP 202 if the signal was delivered, HTTP 404 if the execution cannot be found
     */
    @PostMapping("/{workflowId}/cancel")
    public ResponseEntity<String> requestCancel(@PathVariable String workflowId) {
        DemoOrderWorkflow stub = workflowClient.newWorkflowStub(DemoOrderWorkflow.class, workflowId);
        try {
            stub.requestCancel();
            return ResponseEntity.status(HttpStatus.ACCEPTED).body("Cancel signal sent for workflowId=" + workflowId);
        } catch (WorkflowNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
