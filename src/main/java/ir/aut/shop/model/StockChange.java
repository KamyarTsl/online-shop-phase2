package ir.aut.shop.model;

import java.time.Instant;

/** Immutable stock adjustment history for a product. */
public final class StockChange {
  private final String productId;
  private final String actorId;
  private final int beforeStock;
  private final int afterStock;
  private final String reason;
  private final Instant occurredAt;

  public StockChange(
      String productId,
      String actorId,
      int beforeStock,
      int afterStock,
      String reason,
      Instant occurredAt) {

    Rules.text(productId, "Product", Rules.MAX_ID_LENGTH);
    Rules.text(actorId, "Actor", Rules.MAX_ID_LENGTH);
    reason = Rules.text(reason, "Reason", Rules.MAX_REASON_LENGTH);
    if (beforeStock < 0 || afterStock < 0) {
      throw new IllegalArgumentException("Negative stock");
    }
    java.util.Objects.requireNonNull(occurredAt);
    this.productId = productId;
    this.actorId = actorId;
    this.beforeStock = beforeStock;
    this.afterStock = afterStock;
    this.reason = reason;
    this.occurredAt = occurredAt;
  }

  public String productId() {
    return productId;
  }

  public String actorId() {
    return actorId;
  }

  public int beforeStock() {
    return beforeStock;
  }

  public int afterStock() {
    return afterStock;
  }

  public String reason() {
    return reason;
  }

  public Instant occurredAt() {
    return occurredAt;
  }

  @Override
  public String toString() {
    return "StockChange["
        + "productId="
        + productId
        + ", "
        + "actorId="
        + actorId
        + ", "
        + "beforeStock="
        + beforeStock
        + ", "
        + "afterStock="
        + afterStock
        + ", "
        + "reason="
        + reason
        + ", "
        + "occurredAt="
        + occurredAt
        + "]";
  }
}
