package ir.aut.shop.model;

/** Validated optional criteria used when searching products. */
public final class ProductFilter {
  private final String categoryId;
  private final Money minimumPrice;
  private final Money maximumPrice;
  private final String brand;
  private final Integer minimumRating;
  private final boolean inStockOnly;

  public ProductFilter(
      String categoryId,
      Money minimumPrice,
      Money maximumPrice,
      String brand,
      Integer minimumRating,
      boolean inStockOnly) {

    if (minimumPrice != null
        && maximumPrice != null
        && minimumPrice.amount().compareTo(maximumPrice.amount()) > 0) {
      throw new IllegalArgumentException("Minimum price exceeds maximum");
    }
    if (minimumRating != null
        && (minimumRating < Rules.MIN_RATING || minimumRating > Rules.MAX_RATING)) {
      throw new IllegalArgumentException("Rating must be 1..5");
    }
    this.categoryId = categoryId;
    this.minimumPrice = minimumPrice;
    this.maximumPrice = maximumPrice;
    this.brand = brand;
    this.minimumRating = minimumRating;
    this.inStockOnly = inStockOnly;
  }

  public String categoryId() {
    return categoryId;
  }

  public Money minimumPrice() {
    return minimumPrice;
  }

  public Money maximumPrice() {
    return maximumPrice;
  }

  public String brand() {
    return brand;
  }

  public Integer minimumRating() {
    return minimumRating;
  }

  public boolean inStockOnly() {
    return inStockOnly;
  }

  @Override
  public boolean equals(Object other) {
    if (this == other) {
      return true;
    }
    if (!(other instanceof ProductFilter)) {
      return false;
    }
    ProductFilter value = (ProductFilter) other;
    return java.util.Objects.equals(categoryId, value.categoryId)
        && java.util.Objects.equals(minimumPrice, value.minimumPrice)
        && java.util.Objects.equals(maximumPrice, value.maximumPrice)
        && java.util.Objects.equals(brand, value.brand)
        && java.util.Objects.equals(minimumRating, value.minimumRating)
        && java.util.Objects.equals(inStockOnly, value.inStockOnly);
  }

  @Override
  public int hashCode() {
    return java.util.Objects.hash(
        categoryId, minimumPrice, maximumPrice, brand, minimumRating, inStockOnly);
  }

  @Override
  public String toString() {
    return "ProductFilter["
        + "categoryId="
        + categoryId
        + ", "
        + "minimumPrice="
        + minimumPrice
        + ", "
        + "maximumPrice="
        + maximumPrice
        + ", "
        + "brand="
        + brand
        + ", "
        + "minimumRating="
        + minimumRating
        + ", "
        + "inStockOnly="
        + inStockOnly
        + "]";
  }

  public static ProductFilter all() {
    return new ProductFilter(null, null, null, null, null, false);
  }
}
