package org.team11785.starforge.feedback.rumble;

import org.wpilib.driverstation.GenericHID;
import org.wpilib.driverstation.GenericHID.RumbleType;

/** Any WPILib controller ({@code XboxController}, {@code PS5Controller}) as a rumble output. */
public class GenericHidRumbleOutput implements RumbleOutput {
  private final GenericHID controller;

  public GenericHidRumbleOutput(GenericHID controller) {
    this.controller = controller;
  }

  @Override
  public void setRumble(double left, double right) {
    controller.setRumble(RumbleType.LEFT_RUMBLE, left);
    controller.setRumble(RumbleType.RIGHT_RUMBLE, right);
  }
}
