package org.team11785.starforge.mechanism.command;

import edu.wpi.first.wpilibj2.command.Command;
import org.team11785.starforge.mechanism.flywheel.Flywheel;

/** Spins the flywheel up and finishes once it is at speed; the flywheel keeps spinning. */
public class SpinUpFlywheel extends Command {
  private final Flywheel flywheel;
  private final double radiansPerSecond;

  public SpinUpFlywheel(Flywheel flywheel, double radiansPerSecond) {
    this.flywheel = flywheel;
    this.radiansPerSecond = radiansPerSecond;
    addRequirements(flywheel);
  }

  @Override
  public void initialize() {
    flywheel.setGoalVelocity(radiansPerSecond);
  }

  @Override
  public boolean isFinished() {
    return flywheel.atGoal();
  }
}
