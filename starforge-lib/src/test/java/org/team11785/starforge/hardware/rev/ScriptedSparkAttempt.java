package org.team11785.starforge.hardware.rev;

import com.revrobotics.REVLibError;

/** Times out until a set number of tries have been made, then succeeds. */
class ScriptedSparkAttempt implements SparkAttempt {
  private final int failuresBeforeSuccess;
  int tries = 0;

  ScriptedSparkAttempt(int failuresBeforeSuccess) {
    this.failuresBeforeSuccess = failuresBeforeSuccess;
  }

  @Override
  public REVLibError attempt() {
    tries++;
    return tries > failuresBeforeSuccess ? REVLibError.kOk : REVLibError.kTimeout;
  }
}
