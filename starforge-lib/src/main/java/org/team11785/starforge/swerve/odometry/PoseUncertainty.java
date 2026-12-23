package org.team11785.starforge.swerve.odometry;

import org.team11785.starforge.heading.HeadingDrift;
import org.team11785.starforge.vision.trust.MeasurementStdDevs;

/**
 * How well the robot knows its pose. Driving, turning and slipping grow it; vision shrinks it. That
 * is what decides how much a vision pose counts: a parked robot averages its frames, and one that
 * just slipped believes the next frame.
 */
public class PoseUncertainty {
  private static final double UNKNOWN_POSITION_METERS = 100.0;
  private static final double UNKNOWN_HEADING_RADIANS = 10.0;
  private static final double PLACED_POSITION_METERS = 0.1;
  private static final double PLACED_HEADING_RADIANS = 0.035;
  private static final double MAX_SURPRISE = 5.0;
  private static final double DOUBT_FACTOR = 1.5;

  private final WheelDrift wheelDrift;
  private final ScalarUncertainty position = new ScalarUncertainty(UNKNOWN_POSITION_METERS);
  private final ScalarUncertainty heading = new ScalarUncertainty(UNKNOWN_HEADING_RADIANS);

  public PoseUncertainty(WheelDrift wheelDrift) {
    this.wheelDrift = wheelDrift;
  }

  /** Someone told the robot where it is, about as well as people place a robot. */
  public void poseWasSet() {
    position.reset(PLACED_POSITION_METERS);
    heading.reset(PLACED_HEADING_RADIANS);
  }

  /** Counts one odometry sample's drift. */
  public void moved(OdometryStep step, HeadingDrift headingDrift) {
    position.grow(wheelDrift.varianceOf(step.seconds(), step.drivenMeters(), step.slippedMeters()));
    heading.grow(headingDrift.varianceOf(step.seconds(), step.turnedRadians()));
  }

  /**
   * Whether a vision pose this far off could be true. One that could not makes the robot doubt its
   * own pose a little, so a camera that keeps insisting wins within about half a second.
   */
  public boolean believes(
      double errorMeters, double errorRadians, double linearStdDev, double angularStdDev) {
    if (position.surprise(errorMeters, linearStdDev) <= MAX_SURPRISE
        && heading.surprise(errorRadians, angularStdDev) <= MAX_SURPRISE) {
      return true;
    }
    position.scale(DOUBT_FACTOR);
    heading.scale(DOUBT_FACTOR);
    return false;
  }

  /** Counts a position measurement in and returns the share of its error to correct. */
  public double fusePosition(double linearStdDev) {
    return position.fuse(linearStdDev);
  }

  /** Counts a heading measurement in and returns the share of its error to correct. */
  public double fuseHeading(double angularStdDev) {
    return heading.fuse(angularStdDev);
  }

  public MeasurementStdDevs standardDeviations() {
    return new MeasurementStdDevs(position.standardDeviation(), heading.standardDeviation());
  }
}
