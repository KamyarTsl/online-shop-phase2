package ir.aut.shop.model;

/** Immutable presentation data for cart. */
public final class CartView {
  private final java.util.List<OrderLine> lines;
  private final Money total;

  public CartView(java.util.List<OrderLine> lines, Money total) {

    lines = java.util.Collections.unmodifiableList(new java.util.ArrayList<>(lines));
    this.lines = lines;
    this.total = total;
  }

  public java.util.List<OrderLine> lines() {
    return lines;
  }

  public Money total() {
    return total;
  }

  @Override
  public String toString() {
    return "CartView[" + "lines=" + lines + ", " + "total=" + total + "]";
  }
}
