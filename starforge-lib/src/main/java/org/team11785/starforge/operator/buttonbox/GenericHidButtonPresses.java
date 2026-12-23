package org.team11785.starforge.operator.buttonbox;

import org.wpilib.driverstation.DriverStation;
import org.wpilib.driverstation.GenericHID;

/** A button box on a Driver Station joystick port, read through WPILib's {@link GenericHID}. */
public class GenericHidButtonPresses implements ButtonPresses {
  private final GenericHID hid;

  public GenericHidButtonPresses(int port) {
    hid = DriverStation.getGenericHID(port);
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
