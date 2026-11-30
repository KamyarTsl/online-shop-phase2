package ir.aut.shop.service;

import ir.aut.shop.model.Address;
import ir.aut.shop.model.ProfileView;
import ir.aut.shop.model.User;

/** Coordinates user service operations. */
public final class UserService {
  private int nextId = 1;
  private final AuthService auth;

  public UserService(AuthService auth) {
    this.auth = auth;
  }

  /** Returns an immutable profile without password data; requires an authenticated session. */
  public ProfileView profile(String sessionId) {
    return view(auth.requireUser(sessionId));
  }

  /** Validates all profile fields and contact uniqueness before changing the user. */
  public void updateProfile(String sessionId, String name, String email, String phone) {
    User user = auth.requireUser(sessionId);
    String normalizedEmail = User.validEmail(email);
    String normalizedPhone = User.validPhone(phone);
    auth.ensureUnique(user.id(), normalizedEmail, normalizedPhone);
    user.updateProfile(name, normalizedEmail, normalizedPhone);
  }

  /** Adds a validated address to the authenticated user and returns its management ID. */
  public String addAddress(String sessionId, Address address, boolean makeDefault) {
    User user = auth.requireUser(sessionId);
    String id = ("userservice-" + nextId++);
    user.putAddress(id, address, makeDefault);
    return id;
  }

  /** Replaces an address owned by the authenticated user; order snapshots are unaffected. */
  public void editAddress(
      String sessionId, String addressId, Address address, boolean makeDefault) {
    User user = auth.requireUser(sessionId);
    address(user, addressId);
    user.putAddress(addressId, address, makeDefault);
  }

  /** Deletes an owned address and selects a fallback default when necessary. */
  public void deleteAddress(String sessionId, String addressId) {
    auth.requireUser(sessionId).removeAddress(addressId);
  }

  Address address(User user, String addressId) {
    Address address = user.addresses().get(addressId);
    if (address == null) {
      throw new IllegalArgumentException("Address not owned by user");
    }
    return address;
  }

  private ProfileView view(User user) {
    return new ProfileView(
        user.id(),
        user.fullName(),
        user.email(),
        user.phone(),
        user.role(),
        user.addresses(),
        user.defaultAddressId());
  }
}
