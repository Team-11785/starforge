package org.team11785.starforge.heading;

import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.math.geometry.Twist2d;

/** A heading source that turns a fixed amount every sample and can be unplugged. */
class TurningFakeHeading implements HeadingSource {
  private final Rotation2d turnPerSample;
  private Rotation2d heading = Rotation2d.kZero;
  private boolean connected = true;
  private int periodicCalls = 0;

  TurningFakeHeading(double degreesPerSample) {
    turnPerSample = Rotation2d.fromDegrees(degreesPerSample);
  }

  void setConnected(boolean connected) {
    this.connected = connected;
  }

  int periodicCalls() {
    return periodicCalls;
  }

  @Override
  public void periodic() {
    periodicCalls++;
  }

  @Override
  public Rotation2d headingAt(int sampleIndex, Twist2d wheelTwist) {
    heading = heading.plus(turnPerSample);
    return heading;
  }

  @Override
  public boolean isConnected() {
    return connected;
  }
}
