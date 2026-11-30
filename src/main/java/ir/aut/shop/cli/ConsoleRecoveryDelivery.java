package ir.aut.shop.cli;

import ir.aut.shop.service.RecoveryDelivery;
import java.io.PrintStream;

/** Demonstration channel only; replace with an email/SMS adapter for deployment. */
public final class ConsoleRecoveryDelivery implements RecoveryDelivery {
  private final PrintStream output;

  public ConsoleRecoveryDelivery(PrintStream output) {
    this.output = output;
  }

  @Override
  public void deliver(String contact, String recoveryCode) {
    output.println("[LOCAL RECOVERY SIMULATOR] recoveryCode for " + contact + ": " + recoveryCode);
  }
}
