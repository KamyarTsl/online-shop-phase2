package ir.aut.shop.model;

import java.util.LinkedHashMap;
import java.util.Map;

/** Customer or administrator identity, profile and address values. */
public final class User {
  private final String id;
  private final Role role;
  private String fullName;
  private String email;
  private String phone;
  private String passwordHash;
  private final Map<String, Address> addresses = new LinkedHashMap<>();
  private String defaultAddressId;

  public User(
      String id, Role role, String fullName, String email, String phone, String passwordHash) {
    this.id = Rules.text(id, "User id", Rules.MAX_ID_LENGTH);
    this.role = java.util.Objects.requireNonNull(role);
    updateProfile(fullName, email, phone);
    changePasswordHash(passwordHash);
  }

  public String id() {
    return id;
  }

  public Role role() {
    return role;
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

  public String passwordHash() {
    return passwordHash;
  }

  public Map<String, Address> addresses() {
    return java.util.Collections.unmodifiableMap(new java.util.LinkedHashMap<>(addresses));
  }

  public String defaultAddressId() {
    return defaultAddressId;
  }

  /** Normalizes an optional email and rejects an invalid nonempty address. */
  public static String validEmail(String email) {
    if (email == null || email.trim().isEmpty()) {
      return "";
    }
    String result = email.trim().toLowerCase(java.util.Locale.ROOT);
    if (result.length() > Rules.MAX_EMAIL_LENGTH
        || !result.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {
      throw new IllegalArgumentException("Invalid email");
    }
    return result;
  }

  /** Validates an optional phone number and returns its trimmed form. */
  public static String validPhone(String phone) {
    if (phone == null || phone.trim().isEmpty()) {
      return "";
    }
    String result = phone.trim();
    if (!result.matches("\\+?[0-9]{7,15}")) {
      throw new IllegalArgumentException("Invalid phone");
    }
    return result;
  }

  /** Validates all profile values before replacing them; at least one contact is required. */
  public void updateProfile(String fullName, String email, String phone) {
    String newName = Rules.text(fullName, "Full name", Rules.MAX_NAME_LENGTH);
    String newEmail = validEmail(email);
    String newPhone = validPhone(phone);
    if (newEmail.isEmpty() && newPhone.isEmpty()) {
      throw new IllegalArgumentException("Email or phone is required");
    }
    this.fullName = newName;
    this.email = newEmail;
    this.phone = newPhone;
  }

  /** Stores a required encoded hash, never a plaintext password. */
  public void changePasswordHash(String newHash) {
    passwordHash = Rules.text(newHash, "Password hash", Rules.MAX_PASSWORD_HASH_LENGTH);
  }

  /** Stores an immutable address value and selects it as default when requested. */
  public void putAddress(String addressId, Address address, boolean makeDefault) {
    Rules.text(addressId, "Address id", Rules.MAX_ID_LENGTH);
    addresses.put(addressId, java.util.Objects.requireNonNull(address));
    if (makeDefault || defaultAddressId == null) {
      defaultAddressId = addressId;
    }
  }

  /** Removes an existing address and chooses a fallback default if necessary. */
  public void removeAddress(String addressId) {
    if (addresses.remove(addressId) == null) {
      throw new IllegalArgumentException("Address not found");
    }
    if (addressId.equals(defaultAddressId)) {
      defaultAddressId = addresses.isEmpty() ? null : addresses.keySet().iterator().next();
    }
  }
}
