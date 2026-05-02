package com.example.temporaldemo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Spring Boot entry point for the Temporal learning demo.
 *
 * <p>At runtime this process performs two roles that are often split in production:
 *
 * <ul>
 *   <li><strong>Worker</strong> — configured via {@code spring.temporal} in {@code application.yml}, it
 *       polls the task queue and executes workflow and activity tasks assigned by the Temporal service.
 *   <li><strong>Client</strong> — {@link io.temporal.client.WorkflowClient} is auto-configured so REST
 *       controllers can start Workflow Executions and send queries/signals.
 * </ul>
 *
 * <p><strong>Execution order for local learning:</strong> start the compose stack (Temporal + UI), then
 * run this application, then call the REST API to start a workflow and watch progress in the Web UI.
 *
 * @see com.example.temporaldemo.workflow package for orchestration (workflow) code
 * @see com.example.temporaldemo.activity package for side-effectful activity code
 * @see com.example.temporaldemo.api package for HTTP triggers and WorkflowClient usage
 */
@SpringBootApplication
public class TemporalDemoApplication {

    /**
     * Boots the Spring context, which starts the embedded Temporal Worker alongside the web server.
     *
     * @param args standard Spring Boot main args; not used directly here
     */
    public static void main(String[] args) {
        SpringApplication.run(TemporalDemoApplication.class, args);
    }
}
