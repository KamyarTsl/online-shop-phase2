package ir.aut.shop.model;

/** Public review contains no phone, email or payment information. */
public final class Review {
  private final String id;
  private final String userId;
  private final String productId;
  private final String displayName;
  private final String text;
  private final Integer rating;

  public Review(
      String id, String userId, String productId, String displayName, String text, Integer rating) {

    id = Rules.text(id, "Review id", Rules.MAX_ID_LENGTH);
    userId = Rules.text(userId, "User id", Rules.MAX_ID_LENGTH);
    productId = Rules.text(productId, "Product id", Rules.MAX_ID_LENGTH);
    displayName = Rules.text(displayName, "Display name", Rules.MAX_NAME_LENGTH);
    if (text != null) {
      text = Rules.text(text, "Review text", Rules.MAX_REVIEW_LENGTH);
    }
    if (rating != null && (rating < Rules.MIN_RATING || rating > Rules.MAX_RATING)) {
      throw new IllegalArgumentException("Rating must be 1..5");
    }
    if (text == null && rating == null) {
      throw new IllegalArgumentException("Review text or rating required");
    }
    this.id = id;
    this.userId = userId;
    this.productId = productId;
    this.displayName = displayName;
    this.text = text;
    this.rating = rating;
  }

  public String id() {
    return id;
  }

  public String userId() {
    return userId;
  }

  public String productId() {
    return productId;
  }

  public String displayName() {
    return displayName;
  }

  public String text() {
    return text;
  }

  public Integer rating() {
    return rating;
  }

  @Override
  public String toString() {
    return "Review["
        + "id="
        + id
        + ", "
        + "userId="
        + userId
        + ", "
        + "productId="
        + productId
        + ", "
        + "displayName="
        + displayName
        + ", "
        + "text="
        + text
        + ", "
        + "rating="
        + rating
        + "]";
  }
}
