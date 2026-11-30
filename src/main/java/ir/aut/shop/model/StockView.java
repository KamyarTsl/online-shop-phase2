package ir.aut.shop.model;

/** Immutable presentation data for stock. */
public final class StockView {
  private final String productId;
  private final String name;
  private final int physicalStock;

  public StockView(String productId, String name, int physicalStock) {
    this.productId = productId;
    this.name = name;
    this.physicalStock = physicalStock;
  }

  public String productId() {
    return productId;
  }

  public String name() {
    return name;
  }

  public int physicalStock() {
    return physicalStock;
  }

  @Override
  public String toString() {
    return "Product " + productId + ": " + name + ", stock=" + physicalStock;
  }
}
