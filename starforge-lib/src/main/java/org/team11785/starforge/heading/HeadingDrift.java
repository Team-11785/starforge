package org.team11785.starforge.heading;

/**
 * How fast a heading source loses track, as a random walk: the error grows with the square root of
 * time and of the angle turned.
 *
 * @param radiansPerRootSecond drift while still
 * @param radiansPerRootRadian scale error while turning
 */
public record HeadingDrift(double radiansPerRootSecond, double radiansPerRootRadian) {
  /** About 0.5° after a minute still and 0.7° after a full turn, a cautious Pigeon 2. */
  public static final HeadingDrift GYRO = new HeadingDrift(0.001, 0.005);

  /** Wheels scrub when they turn the robot: about 7° after a full turn. */
  public static final HeadingDrift WHEEL_ENCODERS = new HeadingDrift(0.005, 0.05);

  /** The heading variance (rad²) one odometry sample adds. */
  public double varianceOf(double seconds, double turnedRadians) {
    return radiansPerRootSecond * radiansPerRootSecond * seconds
        + radiansPerRootRadian * radiansPerRootRadian * Math.abs(turnedRadians);
  }
}
