package ir.aut.shop.model;

/** Address value; an order retains this immutable value when the profile changes. */
public final class Address {
  private final String recipient;
  private final String phone;
  private final String country;
  private final String city;
  private final String street;
  private final String postalCode;
  private final String title;

  public Address(
      String recipient,
      String phone,
      String country,
      String city,
      String street,
      String postalCode,
      String title) {

    recipient = Rules.text(recipient, "Recipient", Rules.MAX_NAME_LENGTH);
    phone = Rules.text(phone, "Phone", Rules.MAX_PHONE_LENGTH);
    if (!phone.matches("\\+?[0-9]{7,15}")) {
      throw new IllegalArgumentException("Invalid phone");
    }
    country = Rules.text(country, "Country", Rules.MAX_NAME_LENGTH);
    city = Rules.text(city, "City", Rules.MAX_NAME_LENGTH);
    street = Rules.text(street, "Street", Rules.MAX_STREET_LENGTH);
    postalCode = Rules.text(postalCode, "Postal code", Rules.MAX_POSTAL_CODE_LENGTH);
    if (!postalCode.matches("[A-Za-z0-9 -]{3,20}")) {
      throw new IllegalArgumentException("Invalid postal code");
    }
    title = Rules.text(title, "Title", Rules.MAX_NAME_LENGTH);
    this.recipient = recipient;
    this.phone = phone;
    this.country = country;
    this.city = city;
    this.street = street;
    this.postalCode = postalCode;
    this.title = title;
  }

  public String recipient() {
    return recipient;
  }

  public String phone() {
    return phone;
  }

  public String country() {
    return country;
  }

  public String city() {
    return city;
  }

  public String street() {
    return street;
  }

  public String postalCode() {
    return postalCode;
  }

  public String title() {
    return title;
  }

  @Override
  public boolean equals(Object other) {
    if (this == other) {
      return true;
    }
    if (!(other instanceof Address)) {
      return false;
    }
    Address value = (Address) other;
    return java.util.Objects.equals(recipient, value.recipient)
        && java.util.Objects.equals(phone, value.phone)
        && java.util.Objects.equals(country, value.country)
        && java.util.Objects.equals(city, value.city)
        && java.util.Objects.equals(street, value.street)
        && java.util.Objects.equals(postalCode, value.postalCode)
        && java.util.Objects.equals(title, value.title);
  }

  @Override
  public int hashCode() {
    return java.util.Objects.hash(recipient, phone, country, city, street, postalCode, title);
  }

  @Override
  public String toString() {
    return "Address["
        + "recipient="
        + recipient
        + ", "
        + "phone="
        + phone
        + ", "
        + "country="
        + country
        + ", "
        + "city="
        + city
        + ", "
        + "street="
        + street
        + ", "
        + "postalCode="
        + postalCode
        + ", "
        + "title="
        + title
        + "]";
  }
}
