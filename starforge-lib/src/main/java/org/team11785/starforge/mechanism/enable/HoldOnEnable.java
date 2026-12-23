package org.team11785.starforge.mechanism.enable;

/**
 * Decides when a mechanism should hold where it is: on the first loop of an enable, unless a
 * command already gave it a goal during this enable (an auto scheduled in {@code autonomousStart}
 * runs before the subsystem's first enabled periodic). Call {@link #commanded()} whenever the
 * mechanism is given an output and {@link #shouldHold()} exactly once per loop.
 */
public class HoldOnEnable {
  private final EnableState state;
  private boolean wasEnabled = false;
  private boolean commandedThisEnable = false;

  public HoldOnEnable(EnableState state) {
    this.state = state;
  }

  public void commanded() {
    if (state.isEnabled()) {
      commandedThisEnable = true;
    }
  }

  public boolean shouldHold() {
    boolean enabled = state.isEnabled();
    boolean justEnabled = enabled && !wasEnabled;
    wasEnabled = enabled;
    if (!enabled) {
      commandedThisEnable = false;
    }
    return justEnabled && !commandedThisEnable;
  }
}
