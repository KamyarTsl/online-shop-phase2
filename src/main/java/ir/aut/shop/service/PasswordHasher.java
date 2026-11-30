package ir.aut.shop.service;

import ir.aut.shop.model.Rules;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/** One-way password representation for the local course application. */
public final class PasswordHasher {
  private static final int SALT_BYTE_COUNT = 16;
  private static final String HASH_ALGORITHM = "SHA-256";
  private final SecureRandom random = new SecureRandom();

  /** Creates a salted one-way password representation after validating its length. */
  public String hash(String password) {
    if (password == null
        || password.length() < Rules.MIN_PASSWORD_LENGTH
        || password.length() > Rules.MAX_PASSWORD_LENGTH) {
      throw new IllegalArgumentException("Password must contain 8..128 characters");
    }
    byte[] saltBytes = new byte[SALT_BYTE_COUNT];
    random.nextBytes(saltBytes);
    String salt = Base64.getEncoder().encodeToString(saltBytes);
    return salt + ":" + digest(salt, password);
  }

  /** Checks a supplied password against its stored salted representation. */
  public boolean matches(String password, String stored) {
    if (password == null || password.length() > Rules.MAX_PASSWORD_LENGTH) {
      return false;
    }
    String[] parts = stored.split(":");
    return parts.length == 2 && digest(parts[0], password).equals(parts[1]);
  }

  private String digest(String salt, String password) {
    try {
      MessageDigest digest = MessageDigest.getInstance(HASH_ALGORITHM);
      byte[] bytes = digest.digest((salt + ":" + password).getBytes(StandardCharsets.UTF_8));
      return Base64.getEncoder().encodeToString(bytes);
    } catch (NoSuchAlgorithmException exception) {
      throw new IllegalStateException("Required Java hash algorithm is unavailable", exception);
    }
  }
}
