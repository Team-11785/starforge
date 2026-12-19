package org.team11785.starforge.aiming;

/**
 * The shot to take this loop, refilled in place by {@link ShootOnTheMove} so nothing is allocated
 * per loop. Headings are field-relative and are where the shot must leave toward, not where the
 * robot faces.
 */
public class MovingShotSolution {
  private double launcherX;
  private double launcherY;
  private double virtualTargetX;
  private double virtualTargetY;
  private double distanceMeters;
  private double fieldHeadingRadians;
  private double headingRateRadPerSec;
  private double flywheelRadiansPerSecond;
  private double hoodRadians;
  private double timeOfFlightSeconds;
  private int iterations;
  private boolean converged;

  void setLauncher(double x, double y) {
    launcherX = x;
    launcherY = y;
  }

  void setVirtualTarget(double x, double y, int iterationsUsed, boolean didConverge) {
    virtualTargetX = x;
    virtualTargetY = y;
    iterations = iterationsUsed;
    converged = didConverge;
  }

  void setAim(double distance, double fieldHeading, double headingRate) {
    distanceMeters = distance;
    fieldHeadingRadians = fieldHeading;
    headingRateRadPerSec = headingRate;
  }

  void setShot(double flywheelSpeed, double hood, double timeOfFlight) {
    flywheelRadiansPerSecond = flywheelSpeed;
    hoodRadians = hood;
    timeOfFlightSeconds = timeOfFlight;
  }

  public double launcherX() {
    return launcherX;
  }

  public double launcherY() {
    return launcherY;
  }

  public double virtualTargetX() {
    return virtualTargetX;
  }

  public double virtualTargetY() {
    return virtualTargetY;
  }

  /** From the launcher to the virtual target: the distance the shot map is read at. */
  public double distanceMeters() {
    return distanceMeters;
  }

  public double fieldHeadingRadians() {
    return fieldHeadingRadians;
  }

  /** How fast the field heading turns while the robot keeps its velocity: the aim feedforward. */
  public double headingRateRadPerSec() {
    return headingRateRadPerSec;
  }

  public double flywheelRadiansPerSecond() {
    return flywheelRadiansPerSecond;
  }

  public double hoodRadians() {
    return hoodRadians;
  }

  public double timeOfFlightSeconds() {
    return timeOfFlightSeconds;
  }

  public int iterations() {
    return iterations;
  }

  public boolean converged() {
    return converged;
  }
}
