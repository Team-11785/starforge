package org.team11785.starforge.mechanism.enable;

/** An enable state a test switches by hand. */
class FakeEnableState implements EnableState {
  private boolean enabled = false;

  void setEnabled(boolean isEnabled) {
    enabled = isEnabled;
  }

  @Override
  public boolean isEnabled() {
    return enabled;
  }
}
