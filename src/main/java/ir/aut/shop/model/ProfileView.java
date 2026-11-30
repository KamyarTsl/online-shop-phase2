package ir.aut.shop.model;

/** Immutable presentation data for profile. */
public final class ProfileView {
  private final String id;
  private final String fullName;
  private final String email;
  private final String phone;
  private final Role role;
  private final java.util.Map<String, Address> addresses;
  private final String defaultAddressId;

  public ProfileView(
      String id,
      String fullName,
      String email,
      String phone,
      Role role,
      java.util.Map<String, Address> addresses,
      String defaultAddressId) {

    addresses = java.util.Collections.unmodifiableMap(new java.util.LinkedHashMap<>(addresses));
    this.id = id;
    this.fullName = fullName;
    this.email = email;
    this.phone = phone;
    this.role = role;
    this.addresses = addresses;
    this.defaultAddressId = defaultAddressId;
  }

  public String id() {
    return id;
  }

  public String fullName() {
    return fullName;
  }

  public String email() {
    return email;
  }

  public String phone() {
    return phone;
  }

  public Role role() {
    return role;
  }

  public java.util.Map<String, Address> addresses() {
    return addresses;
  }

  public String defaultAddressId() {
    return defaultAddressId;
  }

  @Override
  public String toString() {
    return "ProfileView["
        + "id="
        + id
        + ", "
        + "fullName="
        + fullName
        + ", "
        + "email="
        + email
        + ", "
        + "phone="
        + phone
        + ", "
        + "role="
        + role
        + ", "
        + "addresses="
        + addresses
        + ", "
        + "defaultAddressId="
        + defaultAddressId
        + "]";
  }
}
