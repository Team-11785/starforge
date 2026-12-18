package org.team11785.starforge.mechanism.sim;

/**
 * The frame of a simulated elevator carriage: level, accelerating along the mast with the elevator.
 * Pivots on the carriage are assumed to turn in the mast's plane.
 */
public class CarriageMotion implements MountMotion {
  private static final double LEVEL = 0.0;

  private final SimPlant elevator;
  private final double mastCos;
  private final double mastSin;

  public CarriageMotion(SimPlant elevator, double mastAngleRadians) {
    this.elevator = elevator;
    mastCos = Math.cos(mastAngleRadians);
    mastSin = Math.sin(mastAngleRadians);
  }

  @Override
  public double frameAngleRadians() {
    return LEVEL;
  }

  @Override
  public double horizontalAccelerationMetersPerSecondSquared() {
    return elevator.acceleration() * mastCos;
  }

  @Override
  public double verticalAccelerationMetersPerSecondSquared() {
    return elevator.acceleration() * mastSin;
  }
}
