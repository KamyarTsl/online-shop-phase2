package ir.aut.shop.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/** Nonnegative amount in IRR with two decimal places at most. */
public final class Money {
  private static final int DECIMAL_PLACES = 2;
  public static final Money ZERO = new Money(BigDecimal.ZERO);
  private final BigDecimal amount;

  public Money(BigDecimal amount) {

    Objects.requireNonNull(amount, "amount");
    if (amount.signum() < 0) {
      throw new IllegalArgumentException("Negative amount");
    }
    amount = amount.setScale(DECIMAL_PLACES, RoundingMode.UNNECESSARY);
    this.amount = amount;
  }

  public BigDecimal amount() {
    return amount;
  }

  @Override
  public boolean equals(Object other) {
    if (this == other) {
      return true;
    }
    if (!(other instanceof Money)) {
      return false;
    }
    Money value = (Money) other;
    return java.util.Objects.equals(amount, value.amount);
  }

  @Override
  public int hashCode() {
    return java.util.Objects.hash(amount);
  }

  /** Parses a nonnegative decimal amount in IRR. */
  public static Money of(String amount) {
    return new Money(new BigDecimal(amount));
  }

  /** Returns the sum without modifying either amount. */
  public Money add(Money other) {
    return new Money(amount.add(other.amount));
  }

  /** Returns the line total for a positive quantity. */
  public Money multiply(int quantity) {
    return new Money(amount.multiply(BigDecimal.valueOf(Rules.positive(quantity))));
  }

  @Override
  public String toString() {
    return amount.toPlainString() + " IRR";
  }
}
