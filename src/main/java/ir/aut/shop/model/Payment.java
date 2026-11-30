package ir.aut.shop.model;

/** One payment attempt linked to one order. */
public final class Payment {
  private final String id;
  private final String orderId;
  private final Money amount;
  private PaymentStatus status = PaymentStatus.PENDING;
  private String transactionId;

  public Payment(String id, String orderId, Money amount) {
    this.id = Rules.text(id, "Payment id", Rules.MAX_ID_LENGTH);
    this.orderId = Rules.text(orderId, "Order id", Rules.MAX_ID_LENGTH);
    this.amount = java.util.Objects.requireNonNull(amount);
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

  public String transactionId() {
    return transactionId;
  }

  /** Records the result of one pending attempt; completed attempts cannot be changed. */
  public void complete(boolean verified, String transactionId) {
    if (status != PaymentStatus.PENDING) {
      throw new IllegalStateException("Payment already completed");
    }
    this.transactionId = Rules.text(transactionId, "Transaction", Rules.MAX_TRANSACTION_LENGTH);
    status = verified ? PaymentStatus.SUCCEEDED : PaymentStatus.FAILED;
  }
}
