package ir.aut.shop.service;

import ir.aut.shop.model.Money;

/** Immutable result returned by a payment gateway. */
public final class GatewayResult {
  private final String orderId;
  private final Money amount;
  private final String transactionId;
  private final boolean verified;

  public GatewayResult(String orderId, Money amount, String transactionId, boolean verified) {
    this.orderId = orderId;
    this.amount = amount;
    this.transactionId = transactionId;
    this.verified = verified;
  }

  public String orderId() {
    return orderId;
  }

  public Money amount() {
    return amount;
  }

  public String transactionId() {
    return transactionId;
  }

  public boolean verified() {
    return verified;
  }

  @Override
  public String toString() {
    return "GatewayResult["
        + "orderId="
        + orderId
        + ", "
        + "amount="
        + amount
        + ", "
        + "transactionId="
        + transactionId
        + ", "
        + "verified="
        + verified
        + "]";
  }
}
