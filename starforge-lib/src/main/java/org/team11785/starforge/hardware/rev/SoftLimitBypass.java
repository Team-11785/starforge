package org.team11785.starforge.hardware.rev;

/**
 * A Talon request can ignore the soft limits for one request; a Spark cannot, so homing turns them
 * off and the next ordinary request turns them back on. Each change is sent once, not every loop.
 * Without soft limits configured nothing is ever sent.
 */
public class SoftLimitBypass {
  private final SoftLimitSwitch limitSwitch;
  private final boolean limitsConfigured;
  private boolean bypassed = false;

  public SoftLimitBypass(SoftLimitSwitch limitSwitch, boolean limitsConfigured) {
    this.limitSwitch = limitSwitch;
    this.limitsConfigured = limitsConfigured;
  }

  /** Before a homing request. */
  public void bypass() {
    if (limitsConfigured && !bypassed) {
      bypassed = true;
      limitSwitch.enableSoftLimits(false);
    }
  }

  /** Before any other request. */
  public void restore() {
    if (bypassed) {
      bypassed = false;
      limitSwitch.enableSoftLimits(true);
    }
  }
}
