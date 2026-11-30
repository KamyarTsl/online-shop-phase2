package ir.aut.shop.model;

/** Immutable presentation data for payment. */
public final class PaymentView {
  private final String id;
  private final String orderId;
  private final Money amount;
  private final PaymentStatus status;

  public PaymentView(String id, String orderId, Money amount, PaymentStatus status) {
    this.id = id;
    this.orderId = orderId;
    this.amount = amount;
    this.status = status;
  }

  public String id() {
    return id;
  }

  public String orderId() {
    return orderId;
  }

  public Money amount() {
    return amount;
  }

  public PaymentStatus status() {
    return status;
  }

  @Override
  public String toString() {
    return "PaymentView["
        + "id="
        + id
        + ", "
        + "orderId="
        + orderId
        + ", "
        + "amount="
        + amount
        + ", "
        + "status="
        + status
        + "]";
  }
}
