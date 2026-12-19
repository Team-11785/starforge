package org.team11785.starforge.operator.buttonbox;

import edu.wpi.first.wpilibj.GenericHID;

/** A button box on a Driver Station joystick port, read through WPILib's {@link GenericHID}. */
public class GenericHidButtonPresses implements ButtonPresses {
  private final GenericHID hid;

  public GenericHidButtonPresses(int port) {
    hid = new GenericHID(port);
  }

  @Override
  public boolean wasPressed(int button) {
    return hid.getRawButtonPressed(button);
  }

  @Override
  public boolean isConnected() {
    return hid.isConnected();
  }
}
