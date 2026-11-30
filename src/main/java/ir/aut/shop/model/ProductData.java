package ir.aut.shop.model;

import java.util.List;
import java.util.Objects;

/** Validated product input. Price and stock never come from a customer checkout. */
public final class ProductData {
  private final String name;
  private final String description;
  private final String brand;
  private final Money price;
  private final int stock;
  private final String categoryId;
  private final List<String> images;

  public ProductData(
      String name,
      String description,
      String brand,
      Money price,
      int stock,
      String categoryId,
      List<String> images) {

    name = Rules.text(name, "Product name", Rules.MAX_PRODUCT_NAME_LENGTH);
    description = Rules.text(description, "Description", Rules.MAX_DESCRIPTION_LENGTH);
    brand = Rules.text(brand, "Brand", Rules.MAX_NAME_LENGTH);
    Objects.requireNonNull(price, "price");
    if (stock < 0) {
      throw new IllegalArgumentException("Negative stock");
    }
    categoryId = Rules.text(categoryId, "Category id", Rules.MAX_ID_LENGTH);
    images = java.util.Collections.unmodifiableList(new java.util.ArrayList<>(images));
    for (String image : images) {
      Rules.text(image, "Image reference", Rules.MAX_IMAGE_REFERENCE_LENGTH);
    }
    this.name = name;
    this.description = description;
    this.brand = brand;
    this.price = price;
    this.stock = stock;
    this.categoryId = categoryId;
    this.images = images;
  }

  public String name() {
    return name;
  }

  public String description() {
    return description;
  }

  public String brand() {
    return brand;
  }

  public Money price() {
    return price;
  }

  public int stock() {
    return stock;
  }

  public String categoryId() {
    return categoryId;
  }

  public List<String> images() {
    return images;
  }

  @Override
  public boolean equals(Object other) {
    if (this == other) {
      return true;
    }
    if (!(other instanceof ProductData)) {
      return false;
    }
    ProductData value = (ProductData) other;
    return java.util.Objects.equals(name, value.name)
        && java.util.Objects.equals(description, value.description)
        && java.util.Objects.equals(brand, value.brand)
        && java.util.Objects.equals(price, value.price)
        && java.util.Objects.equals(stock, value.stock)
        && java.util.Objects.equals(categoryId, value.categoryId)
        && java.util.Objects.equals(images, value.images);
  }

  @Override
  public int hashCode() {
    return java.util.Objects.hash(name, description, brand, price, stock, categoryId, images);
  }

  @Override
  public String toString() {
    return "ProductData["
        + "name="
        + name
        + ", "
        + "description="
        + description
        + ", "
        + "brand="
        + brand
        + ", "
        + "price="
        + price
        + ", "
        + "stock="
        + stock
        + ", "
        + "categoryId="
        + categoryId
        + ", "
        + "images="
        + images
        + "]";
  }
}
