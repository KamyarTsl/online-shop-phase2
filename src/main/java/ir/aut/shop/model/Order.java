package ir.aut.shop.model;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

/** Order identity and immutable line prices with controlled status transitions. */
public final class Order {
  private final String id;
  private final String ownerId;
  private final List<OrderLine> lines;
  private final Money total;
  private final Instant createdAt = Instant.now();
  private Address address;
  private OrderStatus status = OrderStatus.AWAITING_PAYMENT;

  public Order(String id, String ownerId, List<OrderLine> lines) {
    this.id = Rules.text(id, "Order id", Rules.MAX_ID_LENGTH);
    this.ownerId = Rules.text(ownerId, "Owner", Rules.MAX_ID_LENGTH);
    this.lines = java.util.Collections.unmodifiableList(new java.util.ArrayList<>(lines));
    if (lines.isEmpty()) {
      throw new IllegalArgumentException("Empty order");
    }
    Money sum = Money.ZERO;
    for (OrderLine line : lines) {
      sum = sum.add(line.lineTotal());
    }
    this.total = sum;
  }

  public String id() {
    return id;
  }

  public String ownerId() {
    return ownerId;
  }

  public List<OrderLine> lines() {
    return lines;
  }

  public Money total() {
    return total;
  }

  public Instant createdAt() {
    return createdAt;
  }

  public Address address() {
    return address;
  }

  public OrderStatus status() {
    return status;
  }

  /** Selects the shipping value while the order is awaiting payment. */
  public void selectAddress(Address address) {
    requirePayable();
    this.address = Objects.requireNonNull(address);
  }

  /** Rejects operations that require an unpaid order when it has already been paid. */
  public void requirePayable() {
    if (status != OrderStatus.AWAITING_PAYMENT) {
      throw new IllegalStateException("Order is not payable");
    }
  }

  /** Marks an unpaid order as paid after a shipping address has been selected. */
  public void markPaid() {
    requirePayable();
    if (address == null) {
      throw new IllegalStateException("Select shipping address first");
    }
    status = OrderStatus.PAID;
  }

  /** Applies only the next allowed processing, shipping or delivery transition. */
  public void advance(OrderStatus next) {
    boolean allowed =
        (status == OrderStatus.PAID && next == OrderStatus.PROCESSING)
            || (status == OrderStatus.PROCESSING && next == OrderStatus.SHIPPED)
            || (status == OrderStatus.SHIPPED && next == OrderStatus.DELIVERED);
    if (!allowed) {
      throw new IllegalStateException("Invalid order status transition");
    }
    status = next;
  }
}
