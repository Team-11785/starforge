package org.team11785.starforge.superstructure;

import org.team11785.starforge.mechanism.enable.EnableState;

/** An enable state a test switches by hand; starts enabled. */
final class FakeEnableState implements EnableState {
  private boolean enabled = true;

  void setEnabled(boolean isEnabled) {
    enabled = isEnabled;
  }

  @Override
  public boolean isEnabled() {
    return enabled;
  }
}
