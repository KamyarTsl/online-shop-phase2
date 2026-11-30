package ir.aut.shop.model;

import java.util.Objects;

/** Immutable product and price snapshot, independent of later catalog changes. */
public final class OrderLine {
  private final String productId;
  private final String productName;
  private final Money unitPrice;
  private final int quantity;

  public OrderLine(String productId, String productName, Money unitPrice, int quantity) {

    productId = Rules.text(productId, "Product id", Rules.MAX_ID_LENGTH);
    productName = Rules.text(productName, "Product name", Rules.MAX_PRODUCT_NAME_LENGTH);
    Objects.requireNonNull(unitPrice);
    Rules.positive(quantity);
    this.productId = productId;
    this.productName = productName;
    this.unitPrice = unitPrice;
    this.quantity = quantity;
  }

  public String productId() {
    return productId;
  }

  public String productName() {
    return productName;
  }

  public Money unitPrice() {
    return unitPrice;
  }

  public int quantity() {
    return quantity;
  }

  @Override
  public boolean equals(Object other) {
    if (this == other) {
      return true;
    }
    if (!(other instanceof OrderLine)) {
      return false;
    }
    OrderLine value = (OrderLine) other;
    return java.util.Objects.equals(productId, value.productId)
        && java.util.Objects.equals(productName, value.productName)
        && java.util.Objects.equals(unitPrice, value.unitPrice)
        && java.util.Objects.equals(quantity, value.quantity);
  }

  @Override
  public int hashCode() {
    return java.util.Objects.hash(productId, productName, unitPrice, quantity);
  }

  @Override
  public String toString() {
    return "OrderLine["
        + "productId="
        + productId
        + ", "
        + "productName="
        + productName
        + ", "
        + "unitPrice="
        + unitPrice
        + ", "
        + "quantity="
        + quantity
        + "]";
  }

  public Money lineTotal() {
    return unitPrice.multiply(quantity);
  }
}
