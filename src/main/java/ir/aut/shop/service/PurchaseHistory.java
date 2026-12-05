package ir.aut.shop.service;

/** Read-only purchase eligibility for customer feedback. */
@FunctionalInterface
public interface PurchaseHistory {
  /** Returns whether the specified user has a paid order containing the product. */
  boolean hasPurchased(String userId, String productId);
}
