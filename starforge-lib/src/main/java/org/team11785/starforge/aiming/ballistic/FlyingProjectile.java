package org.team11785.starforge.aiming.ballistic;

/** A piece in flight, field frame, z up. Mutable and reused so flights allocate nothing. */
public class FlyingProjectile {
  private static final double NOT_STARTED = 0.0;

  double x;
  double y;
  double z;
  double vx;
  double vy;
  double vz;
  double timeSeconds = NOT_STARTED;

  public void launch(
      double startX,
      double startY,
      double startZ,
      double velocityX,
      double velocityY,
      double velocityZ) {
    x = startX;
    y = startY;
    z = startZ;
    vx = velocityX;
    vy = velocityY;
    vz = velocityZ;
    timeSeconds = NOT_STARTED;
  }

  public double x() {
    return x;
  }

  public double y() {
    return y;
  }

  public double z() {
    return z;
  }

  public double vx() {
    return vx;
  }

  public double vy() {
    return vy;
  }

  public double vz() {
    return vz;
  }

  public double timeSeconds() {
    return timeSeconds;
  }
}
