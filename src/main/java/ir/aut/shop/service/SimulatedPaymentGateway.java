package ir.aut.shop.service;

import ir.aut.shop.model.Money;
import java.util.HashMap;
import java.util.Map;

/** Local teaching simulator; has no bank connection and handles no card data. */
public final class SimulatedPaymentGateway implements PaymentGateway {
  private int nextId = 1;
  private final Map<String, GatewayResult> results = new HashMap<>();
  private boolean nextSuccessful = true;

  /** Selects the result for the next local simulated payment request. */
  public void nextOutcome(boolean successful) {
    nextSuccessful = successful;
  }

  @Override
  public String request(String orderId, Money amount) {
    String reference = ("simulatedpaymentgateway-" + nextId++);
    results.put(
        reference,
        new GatewayResult(
            orderId, amount, ("simulatedpaymentgateway-" + nextId++), nextSuccessful));
    nextSuccessful = true;
    return reference;
  }

  @Override
  public GatewayResult verify(String paymentReference) {
    GatewayResult result = results.get(paymentReference);
    if (result == null) {
      throw new IllegalArgumentException("Unknown gateway reference");
    }
    return result;
  }
}
