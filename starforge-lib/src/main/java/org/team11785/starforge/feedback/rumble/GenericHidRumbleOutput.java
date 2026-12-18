package org.team11785.starforge.feedback.rumble;

import edu.wpi.first.wpilibj.GenericHID;
import edu.wpi.first.wpilibj.GenericHID.RumbleType;

/** Any WPILib controller ({@code XboxController}, {@code PS5Controller}) as a rumble output. */
public class GenericHidRumbleOutput implements RumbleOutput {
  private final GenericHID controller;

  public GenericHidRumbleOutput(GenericHID controller) {
    this.controller = controller;
  }

  @Override
  public void setRumble(double left, double right) {
    controller.setRumble(RumbleType.kLeftRumble, left);
    controller.setRumble(RumbleType.kRightRumble, right);
  }
}
