package com.example.temporaldemo.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Objects;

/**
 * Input for the demo order workflow: enough data to drive three pretend business steps
 * (inventory, payment, shipment) without touching a real database.
 *
 * <p>This class crosses three boundaries:
 *
 * <ol>
 *   <li>HTTP request body deserialized by Spring MVC (see validation annotations).
 *   <li>Argument to {@link com.example.temporaldemo.workflow.DemoOrderWorkflow#fulfillOrder(DemoOrderRequest)}.
 *   <li>Fields copied or passed into individual activity calls as needed.
 * </ol>
 *
 * <p>Temporal stores workflow arguments in the immutable <em>event history</em>; treat every field as part of
 * the persisted contract for replays.
 */
public class DemoOrderRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Business identifier for the order, chosen by the caller (often a UUID string).
     *
     * <p>This is separate from the Temporal {@code Workflow Id}. The workflow can correlate them in its state.
     */
    @NotBlank
    private String orderId;

    /**
     * Catalogue identifier for the item being “purchased” in the demo.
     */
    @NotBlank
    private String itemId;

    /**
     * Number of units to reserve; must be positive for the happy path.
     */
    @NotNull
    @Min(1)
    private Integer quantity;

    /**
     * Amount in the smallest currency unit for the demo (e.g. cents), used by the fake payment activity.
     */
    @NotNull
    @Min(0)
    private Long amountCents;

    /**
     * No-arg constructor for frameworks (JSON deserialization, Temporal payload reflection).
     */
    public DemoOrderRequest() {}

    /**
     * Creates a fully specified demo order request.
     *
     * @param orderId business order key; must not be null in normal use
     * @param itemId catalogue item key
     * @param quantity unit count ({@code >= 1} for a typical demo)
     * @param amountCents non-negative monetary amount in minor units
     */
    public DemoOrderRequest(String orderId, String itemId, Integer quantity, Long amountCents) {
        this.orderId = orderId;
        this.itemId = itemId;
        this.quantity = quantity;
        this.amountCents = amountCents;
    }

    /**
     * Returns the business order identifier carried through activities for logging and idempotency examples.
     *
     * @return order id string or {@code null} if not set by the framework yet
     */
    public String getOrderId() {
        return orderId;
    }

    /**
     * Sets the business order identifier (used by JSON deserialization).
     *
     * @param orderId new value
     */
    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    /**
     * Returns the item identifier used by the inventory reservation activity.
     *
     * @return item id or {@code null} if unset
     */
    public String getItemId() {
        return itemId;
    }

    /**
     * Sets the item identifier (used by JSON deserialization).
     *
     * @param itemId new value
     */
    public void setItemId(String itemId) {
        this.itemId = itemId;
    }

    /**
     * Returns the purchase quantity.
     *
     * @return quantity or {@code null} if unset
     */
    public Integer getQuantity() {
        return quantity;
    }

    /**
     * Sets the purchase quantity (used by JSON deserialization).
     *
     * @param quantity new value
     */
    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    /**
     * Returns the monetary amount in minor currency units for the fake payment step.
     *
     * @return amount in cents (or equivalent) or {@code null} if unset
     */
    public Long getAmountCents() {
        return amountCents;
    }

    /**
     * Sets the monetary amount (used by JSON deserialization).
     *
     * @param amountCents new value
     */
    public void setAmountCents(Long amountCents) {
        this.amountCents = amountCents;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        DemoOrderRequest that = (DemoOrderRequest) o;
        return Objects.equals(orderId, that.orderId)
                && Objects.equals(itemId, that.itemId)
                && Objects.equals(quantity, that.quantity)
                && Objects.equals(amountCents, that.amountCents);
    }

    @Override
    public int hashCode() {
        return Objects.hash(orderId, itemId, quantity, amountCents);
    }
}
