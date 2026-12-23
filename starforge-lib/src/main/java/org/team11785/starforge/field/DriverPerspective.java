package org.team11785.starforge.field;

import org.wpilib.math.geometry.Rotation2d;

/**
 * Which way "forward" is for the driver. In the 2027 field frame the origin is the field center and
 * +X points at the blue alliance wall, so blue drivers look along -X and red drivers along +X. This
 * is the only place that knows it.
 */
public class DriverPerspective {
  private static final double ALONG_FIELD_X = 1.0;
  private static final double AGAINST_FIELD_X = -1.0;

  private final AllianceSource alliance;

  public DriverPerspective(AllianceSource alliance) {
    this.alliance = alliance;
  }

  /** The perspective of the alliance the Driver Station reports; blue until it reports one. */
  public static DriverPerspective ofDriverStation() {
    return new DriverPerspective(new DriverStationAlliance());
  }

  /** The field heading of a robot that points straight away from its drivers. */
  public Rotation2d forwardHeading() {
    return alliance.isRed() ? Rotation2d.ZERO : Rotation2d.PI;
  }

  /** The robot's heading as the driver sees it: zero when it points away from them. */
  public Rotation2d headingSeenByDriver(Rotation2d fieldHeading) {
    return fieldHeading.minus(forwardHeading());
  }

  /** What to multiply a driver-frame x or y by to get it in the field frame. */
  public double fieldSign() {
    return alliance.isRed() ? ALONG_FIELD_X : AGAINST_FIELD_X;
  }
}
