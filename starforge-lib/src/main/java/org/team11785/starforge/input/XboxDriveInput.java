package org.team11785.starforge.input;

import edu.wpi.first.wpilibj2.command.button.CommandXboxController;

/** An Xbox controller: the left stick moves, the right stick turns. */
public class XboxDriveInput implements DriveInput {
  private final CommandXboxController controller;

  public XboxDriveInput(CommandXboxController controller) {
    this.controller = controller;
  }

  @Override
  public double forward() {
    return -controller.getLeftY();
  }

  @Override
  public double left() {
    return -controller.getLeftX();
  }

  @Override
  public double counterClockwise() {
    return -controller.getRightX();
  }
}
