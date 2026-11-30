package ir.aut.shop.model;

import java.util.LinkedHashMap;
import java.util.Map;

/** AF: items maps product identity to desired quantity. RI: every quantity is positive. */
public final class Cart {
  private final String ownerId;
  private final Map<String, Integer> items = new LinkedHashMap<>();

  public Cart(String ownerId) {
    this.ownerId = Rules.text(ownerId, "Owner", Rules.MAX_ID_LENGTH);
  }

  public String ownerId() {
    return ownerId;
  }

  public Map<String, Integer> items() {
    return java.util.Collections.unmodifiableMap(new java.util.LinkedHashMap<>(items));
  }

  /** Adds or replaces a line with a positive quantity. */
  public void setQuantity(String productId, int quantity) {
    items.put(Rules.text(productId, "Product id", Rules.MAX_ID_LENGTH), Rules.positive(quantity));
  }

  /** Removes an existing cart line; rejects an absent product. */
  public void remove(String productId) {
    if (items.remove(productId) == null) {
      throw new IllegalArgumentException("Product is not in cart");
    }
  }

  /** Removes all cart lines. */
  public void clear() {
    items.clear();
  }
}
