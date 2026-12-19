package org.team11785.starforge.operator.buttonbox;

import java.util.HashSet;
import java.util.Set;

/** Buttons the test presses; each press is read once. */
final class FakeButtonPresses implements ButtonPresses {
  private final Set<Integer> pressed = new HashSet<>();
  private boolean connected = true;

  void press(int button) {
    pressed.add(button);
  }

  void unplug() {
    connected = false;
  }

  @Override
  public boolean wasPressed(int button) {
    return pressed.remove(button);
  }

  @Override
  public boolean isConnected() {
    return connected;
  }
}
