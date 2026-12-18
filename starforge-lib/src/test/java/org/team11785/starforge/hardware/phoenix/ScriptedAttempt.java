package org.team11785.starforge.hardware.phoenix;

import com.ctre.phoenix6.StatusCode;

/** Fails until a set number of tries have been made, then succeeds. */
class ScriptedAttempt implements PhoenixAttempt {
  private final int failuresBeforeSuccess;
  int tries = 0;

  ScriptedAttempt(int failuresBeforeSuccess) {
    this.failuresBeforeSuccess = failuresBeforeSuccess;
  }

  @Override
  public StatusCode attempt(double timeoutSeconds) {
    tries++;
    return tries > failuresBeforeSuccess ? StatusCode.OK : StatusCode.RxTimeout;
  }
}
