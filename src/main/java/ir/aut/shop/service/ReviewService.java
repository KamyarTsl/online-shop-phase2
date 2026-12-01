package ir.aut.shop.service;

import ir.aut.shop.model.Review;
import ir.aut.shop.model.Rules;
import ir.aut.shop.model.User;

/** Coordinates review service operations. */
public final class ReviewService {
  private int nextId = 1;
  private final AuthService auth;
  private final ProductService products;
  private final PurchaseHistory purchaseHistory;

  public ReviewService(
      AuthService auth, ProductService products, PurchaseHistory purchaseHistory) {
    this.auth = auth;
    this.products = products;
    this.purchaseHistory = purchaseHistory;
  }

  /** Adds or replaces a nonblank bounded comment after verifying a paid purchase. */
  public void addComment(String sessionId, String productId, String text) {
    User user = eligibleUser(sessionId, productId);
    Review old = products.existingReview(user.id(), productId);
    save(
        user,
        productId,
        Rules.text(text, "Review text", Rules.MAX_REVIEW_LENGTH),
        old == null ? null : old.rating());
  }

  /** Adds or replaces a rating in the range 1..5 after verifying a paid purchase. */
  public void rateProduct(String sessionId, String productId, int rating) {
    User user = eligibleUser(sessionId, productId);
    Review old = products.existingReview(user.id(), productId);
    save(user, productId, old == null ? null : old.text(), rating);
  }

  private User eligibleUser(String sessionId, String productId) {
    User user = auth.requireUser(sessionId);
    products.requireProduct(productId);
    if (!purchaseHistory.hasPurchased(user.id(), productId)) {
      throw new SecurityException("A successfully paid purchase is required");
    }
    return user;
  }

  private void save(User user, String productId, String text, Integer rating) {
    Review old = products.existingReview(user.id(), productId);
    String id = old == null ? ("reviewservice-" + nextId++) : old.id();
    products.saveReview(
        new Review(id, user.id(), productId, "Customer " + user.id(), text, rating));
  }
}
