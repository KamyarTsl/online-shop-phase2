package ir.aut.shop.service;

import ir.aut.shop.model.Role;
import ir.aut.shop.model.Rules;
import ir.aut.shop.model.User;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/** Account operations for the in-memory course application. */
public final class AuthService {
  private final Map<String, User> users = new HashMap<>();
  private final Map<String, String> sessions = new HashMap<>();
  private final Map<String, String> resets = new HashMap<>();
  private final RecoveryDelivery delivery;
  private final PasswordHasher hasher = new PasswordHasher();
  private int nextId = 1;

  /**
   * Creates account operations using the supplied recovery delivery channel.
   *
   * @param delivery local channel used to display or deliver recovery codes
   */
  public AuthService(RecoveryDelivery delivery) {
    this.delivery = delivery;
  }

  /**
   * Creates the initial administrator before any account has been registered.
   *
   * @param name administrator display name
   * @param email administrator contact email
   * @param password initial password; only its hash is stored
   * @throws IllegalStateException if account creation has already started
   * @throws IllegalArgumentException if account data is invalid
   */
  public void bootstrapAdmin(String name, String email, String password) {
    if (!users.isEmpty()) {
      throw new IllegalStateException("Bootstrap already closed");
    }
    validatePassword(password);
    User user = new User("user-" + nextId++, Role.ADMIN, name, email, "", hasher.hash(password));
    users.put(user.id(), user);
  }

  /**
   * Registers a customer with a unique valid email or phone.
   *
   * @param name customer display name
   * @param email email, or blank when phone is used
   * @param phone phone, or blank when email is used
   * @param password password within the declared length limits
   * @return identifier of the new customer
   * @throws IllegalArgumentException if data is invalid or a contact is already registered
   */
  public String register(String name, String email, String phone, String password) {
    String validEmail = User.validEmail(email);
    String validPhone = User.validPhone(phone);
    ensureUnique(null, validEmail, validPhone);
    validatePassword(password);
    User user =
        new User(
            "user-" + nextId++, Role.CUSTOMER, name, validEmail, validPhone, hasher.hash(password));
    users.put(user.id(), user);
    return user.id();
  }

  /**
   * Checks credentials and creates an in-memory login session.
   *
   * @param contact registered email or phone
   * @param password supplied password
   * @return session identifier used by protected operations
   * @throws IllegalArgumentException if credentials are invalid
   */
  public String login(String contact, String password) {
    User user = findContact(contact);
    if (user == null || !hasher.matches(password, user.passwordHash())) {
      throw new IllegalArgumentException("Invalid credentials");
    }
    String sessionId = "session-" + nextId++;
    sessions.put(sessionId, user.id());
    return sessionId;
  }

  /**
   * Invalidates the supplied session so it no longer grants access.
   *
   * @param sessionId session to close; an absent session has no effect
   */
  public void logout(String sessionId) {
    sessions.remove(sessionId);
  }

  User requireUser(String sessionId) {
    User user = users.get(sessions.get(sessionId));
    if (user == null) {
      throw new SecurityException("Login required");
    }
    return user;
  }

  User requireAdmin(String sessionId) {
    User user = requireUser(sessionId);
    if (user.role() != Role.ADMIN) {
      throw new SecurityException("Admin access required");
    }
    return user;
  }

  void ensureUnique(String exceptId, String email, String phone) {
    for (User user : users.values()) {
      if (!user.id().equals(exceptId)
          && ((!email.isEmpty() && user.email().equals(email))
              || (!phone.isEmpty() && user.phone().equals(phone)))) {
        throw new IllegalArgumentException("Email or phone already registered");
      }
    }
  }

  /**
   * Sends a new single-use recovery code for an existing contact.
   *
   * @param contact registered email or phone
   * @throws IllegalArgumentException if the contact is not registered
   */
  public void requestPasswordReset(String contact) {
    User user = findContact(contact);
    if (user == null) {
      throw new IllegalArgumentException("Contact is not registered");
    }
    removeUserEntries(resets, user.id());
    String recoveryCode = "recovery-" + nextId++;
    resets.put(recoveryCode, user.id());
    delivery.deliver(contact, recoveryCode);
  }

  /**
   * Changes the password and invalidates the owner's current login sessions.
   *
   * @param recoveryCode unused recovery code from the delivery channel
   * @param newPassword replacement password within the declared limits
   * @throws IllegalArgumentException if the code or new password is invalid
   */
  public void resetPassword(String recoveryCode, String newPassword) {
    String userId = resets.get(recoveryCode);
    if (userId == null) {
      throw new IllegalArgumentException("Invalid recovery code");
    }
    validatePassword(newPassword);
    users.get(userId).changePasswordHash(hasher.hash(newPassword));
    resets.remove(recoveryCode);
    removeUserEntries(sessions, userId);
  }

  private void removeUserEntries(Map<String, String> entries, String userId) {
    Iterator<Map.Entry<String, String>> iterator = entries.entrySet().iterator();
    while (iterator.hasNext()) {
      if (iterator.next().getValue().equals(userId)) {
        iterator.remove();
      }
    }
  }

  private void validatePassword(String password) {
    if (password == null
        || password.length() < Rules.MIN_PASSWORD_LENGTH
        || password.length() > Rules.MAX_PASSWORD_LENGTH) {
      throw new IllegalArgumentException("Password must contain 8..128 characters");
    }
  }

  private User findContact(String contact) {
    String normalized = Rules.text(contact, "Contact", Rules.MAX_EMAIL_LENGTH);
    for (User user : users.values()) {
      if (user.email().equalsIgnoreCase(normalized) || user.phone().equals(normalized)) {
        return user;
      }
    }
    return null;
  }
}
