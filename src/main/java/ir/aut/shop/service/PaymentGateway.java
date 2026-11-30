package ir.aut.shop.service;

import ir.aut.shop.model.Money;

/** Payment verification source. Clients cannot supply a paid amount to PaymentService. */
public interface PaymentGateway {
  String request(String orderId, Money amount);

  GatewayResult verify(String paymentReference);
}
