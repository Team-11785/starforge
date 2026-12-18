package org.team11785.starforge.superstructure.joint;

import org.team11785.starforge.mechanism.roller.Roller;
import org.team11785.starforge.superstructure.SuperstructureJoint;

/**
 * A {@link Roller} as a superstructure joint whose goal is a voltage, so a state can say "tunnel
 * intaking" or "tunnel off". It is at its goal as soon as it is told, and holding means stopping.
 */
public class RollerVoltsJoint implements SuperstructureJoint {
  private final Roller roller;
  private double goalVolts = Double.NaN;

  public RollerVoltsJoint(Roller roller) {
    this.roller = roller;
  }

  @Override
  public String name() {
    return roller.getName();
  }

  @Override
  public void setGoal(double volts) {
    goalVolts = volts;
    roller.runVoltage(volts);
  }

  @Override
  public boolean atGoal() {
    return true;
  }

  @Override
  public double position() {
    return roller.appliedVolts();
  }

  @Override
  public double goal() {
    return goalVolts;
  }

  @Override
  public void hold() {
    goalVolts = Double.NaN;
    roller.stop();
  }
}
