package ir.aut.shop.model;

/** Shared input limits and validation rules for the domain. */
public final class Rules {
  public static final int MIN_PASSWORD_LENGTH = 8;
  public static final int MAX_PASSWORD_LENGTH = 128;
  public static final int MAX_ID_LENGTH = 100;
  public static final int MAX_NAME_LENGTH = 100;
  public static final int MAX_PRODUCT_NAME_LENGTH = 150;
  public static final int MAX_DESCRIPTION_LENGTH = 2000;
  public static final int MAX_EMAIL_LENGTH = 254;
  public static final int MAX_IMAGE_REFERENCE_LENGTH = 500;
  public static final int MAX_REVIEW_LENGTH = 1000;
  public static final int MAX_REASON_LENGTH = 300;
  public static final int MAX_PASSWORD_HASH_LENGTH = 500;
  public static final int MAX_STREET_LENGTH = 500;
  public static final int MAX_PHONE_LENGTH = 16;
  public static final int MAX_POSTAL_CODE_LENGTH = 20;
  public static final int MIN_RATING = 1;
  public static final int MAX_RATING = 5;
  public static final int MAX_SEARCH_LENGTH = 100;
  public static final int MAX_TRANSACTION_LENGTH = 100;

  private Rules() {}

  /**
   * Returns trimmed required text within its allowed length.
   *
   * @param value supplied text
   * @param label field name used in validation messages
   * @param maximum maximum length after trimming
   * @return validated trimmed text
   * @throws IllegalArgumentException if text is missing or too long
   */
  public static String text(String value, String label, int maximum) {
    if (value == null || value.trim().isEmpty() || value.trim().length() > maximum) {
      throw new IllegalArgumentException(label + " is required; maximum " + maximum);
    }
    return value.trim();
  }

  /** Returns a positive quantity or rejects a value less than one. */
  public static int positive(int value) {
    if (value < 1) {
      throw new IllegalArgumentException("Quantity must be positive");
    }
    return value;
  }
}
