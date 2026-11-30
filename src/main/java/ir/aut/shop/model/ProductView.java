package ir.aut.shop.model;

/** Immutable presentation data for product. */
public final class ProductView {
  private final String id;
  private final ProductData data;
  private final boolean active;
  private final int availableStock;
  private final int sold;
  private final double averageRating;
  private final java.time.Instant createdAt;

  public ProductView(
      String id,
      ProductData data,
      boolean active,
      int availableStock,
      int sold,
      double averageRating,
      java.time.Instant createdAt) {
    this.id = id;
    this.data = data;
    this.active = active;
    this.availableStock = availableStock;
    this.sold = sold;
    this.averageRating = averageRating;
    this.createdAt = createdAt;
  }

  public String id() {
    return id;
  }

  public ProductData data() {
    return data;
  }

  public boolean active() {
    return active;
  }

  public int availableStock() {
    return availableStock;
  }

  public int sold() {
    return sold;
  }

  public double averageRating() {
    return averageRating;
  }

  public java.time.Instant createdAt() {
    return createdAt;
  }

  @Override
  public String toString() {
    return "ProductView["
        + "id="
        + id
        + ", "
        + "data="
        + data
        + ", "
        + "active="
        + active
        + ", "
        + "availableStock="
        + availableStock
        + ", "
        + "sold="
        + sold
        + ", "
        + "averageRating="
        + averageRating
        + ", "
        + "createdAt="
        + createdAt
        + "]";
  }
}
