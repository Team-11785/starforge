package org.team11785.starforge.operator.chargedup;

import org.team11785.starforge.superstructure.AtGoal;
import org.team11785.starforge.swerve.align.DriveToPoseController;

/** The drive-to-pose controller's at-goal flag, as the app's "aligned" light. */
final class ControllerAtGoal implements AtGoal {
  private final DriveToPoseController controller;

  ControllerAtGoal(DriveToPoseController controller) {
    this.controller = controller;
  }

  @Override
  public boolean atGoal() {
    return controller.atGoal();
  }
}
