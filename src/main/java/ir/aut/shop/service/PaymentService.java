package ir.aut.shop.service;

import ir.aut.shop.model.Order;
import ir.aut.shop.model.Payment;
import ir.aut.shop.model.PaymentStatus;
import ir.aut.shop.model.PaymentView;
import ir.aut.shop.model.Rules;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Coordinates payment service operations. */
public final class PaymentService {
  private final OrderService orders;
  private final PaymentGateway gateway;
  private final Map<String, Payment> payments = new LinkedHashMap<>();
  private final Set<String> successfulTransactions = new HashSet<>();

  public PaymentService(OrderService orders, PaymentGateway gateway) {
    this.orders = orders;
    this.gateway = gateway;
  }

  /** Starts one attempt using the server-owned order total; rejects paid or pending orders. */
  public String startPayment(String sessionId, String orderId) {
    Order order = orders.ownOrder(sessionId, orderId);
    orders.ensurePurchasable(order);
    boolean pending = false;
    for (Payment payment : payments.values()) {
      if (payment.orderId().equals(orderId) && payment.status() == PaymentStatus.PENDING) {
        pending = true;
      }
    }
    if (pending) {
      throw new IllegalStateException("Payment verification is pending");
    }
    String reference = gateway.request(orderId, order.total());
    if (payments.containsKey(reference)) {
      throw new IllegalStateException("Duplicate reference");
    }
    payments.put(reference, new Payment(reference, orderId, order.total()));
    return reference;
  }

  /** EFFECTS verifies trusted gateway data and records a success at most once. */
  public PaymentView verifyPayment(String sessionId, String paymentReference) {
    Payment payment = requirePayment(paymentReference);
    Order order = orders.ownOrder(sessionId, payment.orderId());
    if (payment.status() != PaymentStatus.PENDING) {
      return view(payment);
    }
    order.requirePayable();
    GatewayResult result = gateway.verify(paymentReference);
    boolean verified =
        result.verified()
            && order.id().equals(result.orderId())
            && payment.amount().equals(result.amount())
            && result.transactionId() != null
            && !result.transactionId().trim().isEmpty()
            && result.transactionId().length() <= Rules.MAX_TRANSACTION_LENGTH
            && !successfulTransactions.contains(result.transactionId());
    if (verified) {
      orders.ensurePurchasable(order);
      orders.confirmPayment(order);
      successfulTransactions.add(result.transactionId());
    }
    String transactionId = result.transactionId();
    if (transactionId == null
        || transactionId.trim().isEmpty()
        || transactionId.length() > Rules.MAX_TRANSACTION_LENGTH) {
      transactionId = "INVALID-" + payment.id();
    }
    payment.complete(verified, transactionId);
    return view(payment);
  }

  /** Returns safe payment attempt summaries after checking order ownership. */
  public List<PaymentView> history(String sessionId, String orderId) {
    orders.ownOrder(sessionId, orderId);
    List<PaymentView> result = new java.util.ArrayList<>();
    for (Payment payment : payments.values()) {
      if (payment.orderId().equals(orderId)) {
        result.add(view(payment));
      }
    }
    return result;
  }

  private Payment requirePayment(String reference) {
    Payment payment = payments.get(reference);
    if (payment == null) {
      throw new IllegalArgumentException("Payment not found");
    }
    return payment;
  }

  private PaymentView view(Payment payment) {
    return new PaymentView(payment.id(), payment.orderId(), payment.amount(), payment.status());
  }
}
