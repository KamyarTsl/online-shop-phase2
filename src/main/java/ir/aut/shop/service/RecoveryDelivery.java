package ir.aut.shop.service;

/** Delivers a recovery recoveryCode through a replaceable channel. */
public interface RecoveryDelivery {
  void deliver(String contact, String recoveryCode);
}
