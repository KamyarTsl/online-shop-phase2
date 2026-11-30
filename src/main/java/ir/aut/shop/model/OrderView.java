package ir.aut.shop.model;

/** Immutable presentation data for order. */
public final class OrderView {
  private final String id;
  private final String ownerId;
  private final java.util.List<OrderLine> lines;
  private final Money total;
  private final Address address;
  private final OrderStatus status;
  private final java.time.Instant createdAt;

  public OrderView(
      String id,
      String ownerId,
      java.util.List<OrderLine> lines,
      Money total,
      Address address,
      OrderStatus status,
      java.time.Instant createdAt) {

    lines = java.util.Collections.unmodifiableList(new java.util.ArrayList<>(lines));
    this.id = id;
    this.ownerId = ownerId;
    this.lines = lines;
    this.total = total;
    this.address = address;
    this.status = status;
    this.createdAt = createdAt;
  }

  public String id() {
    return id;
  }

  public String ownerId() {
    return ownerId;
  }

  public java.util.List<OrderLine> lines() {
    return lines;
  }

  public Money total() {
    return total;
  }

  public Address address() {
    return address;
  }

  public OrderStatus status() {
    return status;
  }

  public java.time.Instant createdAt() {
    return createdAt;
  }

  @Override
  public String toString() {
    return "OrderView["
        + "id="
        + id
        + ", "
        + "ownerId="
        + ownerId
        + ", "
        + "lines="
        + lines
        + ", "
        + "total="
        + total
        + ", "
        + "address="
        + address
        + ", "
        + "status="
        + status
        + ", "
        + "createdAt="
        + createdAt
        + "]";
  }
}
