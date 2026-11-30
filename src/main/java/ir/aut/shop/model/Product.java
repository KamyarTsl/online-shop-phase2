package ir.aut.shop.model;

import java.time.Instant;

/** Product identity, current data, active state and sales count. */
public final class Product {
  private final String id;
  private final Instant createdAt;
  private ProductData data;
  private boolean active = true;
  private int sold;

  public Product(String id, ProductData data) {
    this.id = Rules.text(id, "Product id", Rules.MAX_ID_LENGTH);
    this.data = java.util.Objects.requireNonNull(data);
    this.createdAt = Instant.now();
  }

  public String id() {
    return id;
  }

  public ProductData data() {
    return data;
  }

  public Instant createdAt() {
    return createdAt;
  }

  public boolean active() {
    return active;
  }

  public int sold() {
    return sold;
  }

  public int availableStock() {
    return data.stock();
  }

  /** MODIFIES this; EFFECTS atomically replaces validated data, keeping stock nonnegative. */
  public void edit(ProductData replacement) {
    java.util.Objects.requireNonNull(replacement);
    data = replacement;
  }

  /** Disables new purchases without changing previous order snapshots. */
  public void deactivate() {
    active = false;
  }

  /** Deducts a positive available quantity and updates the number of units sold. */
  public void consume(int quantity) {
    Rules.positive(quantity);
    if (!active || quantity > data.stock()) {
      throw new IllegalStateException("Product inactive or insufficient stock");
    }
    int nextSold = Math.addExact(sold, quantity);
    data =
        new ProductData(
            data.name(),
            data.description(),
            data.brand(),
            data.price(),
            data.stock() - quantity,
            data.categoryId(),
            data.images());
    sold = nextSold;
  }
}
