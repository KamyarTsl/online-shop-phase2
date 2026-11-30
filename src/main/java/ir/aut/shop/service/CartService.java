package ir.aut.shop.service;

import ir.aut.shop.model.Cart;
import ir.aut.shop.model.CartView;
import ir.aut.shop.model.Money;
import ir.aut.shop.model.OrderLine;
import ir.aut.shop.model.Product;
import ir.aut.shop.model.Rules;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Coordinates cart service operations. */
public final class CartService {
  private final AuthService auth;
  private final ProductService products;
  private final Map<String, Cart> carts = new HashMap<>();

  public CartService(AuthService auth, ProductService products) {
    this.auth = auth;
    this.products = products;
  }

  Cart ownCart(String sessionId) {
    String userId = auth.requireUser(sessionId).id();
    if (!carts.containsKey(userId)) {
      carts.put(userId, new Cart(userId));
    }
    return carts.get(userId);
  }

  /** Adds a positive quantity to the current user cart, checking cumulative availability. */
  public void addProduct(String sessionId, String productId, int quantity) {
    Cart cart = ownCart(sessionId);
    int total = Math.addExact(cart.items().getOrDefault(productId, 0), Rules.positive(quantity));
    validateQuantity(productId, total);
    cart.setQuantity(productId, total);
  }

  /** Replaces the quantity of an existing owned cart line after stock validation. */
  public void changeQuantity(String sessionId, String productId, int quantity) {
    Cart cart = ownCart(sessionId);
    if (!cart.items().containsKey(productId)) {
      throw new IllegalArgumentException("Product is not in cart");
    }
    validateQuantity(productId, quantity);
    cart.setQuantity(productId, quantity);
  }

  /** Removes an owned cart line; rejects a product absent from that cart. */
  public void removeProduct(String sessionId, String productId) {
    ownCart(sessionId).remove(productId);
  }

  /** Removes all lines from the authenticated user cart. */
  public void clear(String sessionId) {
    ownCart(sessionId).clear();
  }

  /** Calculates a read-only cart snapshot with current server-side catalog prices. */
  public CartView view(String sessionId) {
    List<OrderLine> lines = lines(ownCart(sessionId));
    Money total = Money.ZERO;
    for (OrderLine line : lines) {
      total = total.add(line.lineTotal());
    }
    return new CartView(lines, total);
  }

  List<OrderLine> lines(Cart cart) {
    List<OrderLine> result = new java.util.ArrayList<>();
    for (Map.Entry<String, Integer> entry : cart.items().entrySet()) {
      Product product = products.requireProduct(entry.getKey());
      result.add(
          new OrderLine(
              product.id(), product.data().name(), product.data().price(), entry.getValue()));
    }
    return result;
  }

  void validateQuantity(String productId, int quantity) {
    Product product = products.requireProduct(productId);
    if (!product.active() || Rules.positive(quantity) > product.availableStock()) {
      throw new IllegalArgumentException("Inactive product or insufficient available stock");
    }
  }
}
