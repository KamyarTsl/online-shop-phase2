package ir.aut.shop.model;

/** Immutable presentation data for review. */
public final class ReviewView {
  private final String id;
  private final String displayName;
  private final String text;
  private final Integer rating;

  public ReviewView(String id, String displayName, String text, Integer rating) {
    this.id = id;
    this.displayName = displayName;
    this.text = text;
    this.rating = rating;
  }

  public String id() {
    return id;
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
    return "ReviewView["
        + "id="
        + id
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
