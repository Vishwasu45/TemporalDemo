package com.example.temporaldemo.activity;

import io.temporal.activity.ActivityInterface;
import io.temporal.activity.ActivityMethod;

/**
 * Activity definition grouping pretend “business capabilities” invoked by {@link com.example.temporaldemo.workflow.DemoOrderWorkflowImpl}.
 *
 * <p>Each {@link ActivityMethod} becomes a distinct <em>activity type</em> registered with the worker. Default name
 * is the unqualified method name unless overridden via {@link ActivityMethod#name()}.
 *
 * <p>Implementations live in Spring beans annotated with {@link io.temporal.spring.boot.ActivityImpl} so the
 * Temporal Spring Boot starter can register them on the worker.
 */
@ActivityInterface
public interface DemoOrderActivities {

    /**
     * Pretends to reserve stock for an item, logging intent to stdout.
     *
     * <p>In a real system this would execute a database transaction or call an inventory microservice.
     *
     * @param orderId business identifier correlating logs
     * @param itemId catalogue item key
     * @param quantity units to reserve
     */
    @ActivityMethod
    void reserveInventory(String orderId, String itemId, int quantity);

    /**
     * Pretends to charge a payment instrument.
     *
     * <p>The implementation deliberately throws on the first activity attempt to showcase Temporal’s activity
     * retry policy configured in the workflow. Subsequent attempts succeed.
     *
     * @param orderId business identifier correlating logs
     * @param amountCents monetary amount in minor units
     */
    @ActivityMethod
    void processPayment(String orderId, long amountCents);

    /**
     * Pretends to book courier pickup or warehouse shipment.
     *
     * @param orderId business identifier correlating logs
     */
    @ActivityMethod
    void scheduleShipment(String orderId);
}
