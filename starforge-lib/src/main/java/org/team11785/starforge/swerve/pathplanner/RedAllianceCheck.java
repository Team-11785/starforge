package org.team11785.starforge.swerve.pathplanner;

import java.util.function.BooleanSupplier;
import org.team11785.starforge.field.AllianceFlip;

/** Tells PathPlanner to mirror paths when we are on the red alliance. */
public class RedAllianceCheck implements BooleanSupplier {
  @Override
  public boolean getAsBoolean() {
    return AllianceFlip.isRedAlliance();
  }
}
