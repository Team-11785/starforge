package org.team11785.starforge.swerve.path;

import org.team11785.starforge.field.AllianceSource;
import org.team11785.starforge.field.FieldSymmetry;
import org.team11785.starforge.swerve.setpoint.WheelLimits;

/** A path written once for blue. Both alliances' versions are built up front, so none is late. */
public class AlliancePath implements PathSource {
  private final DrivePath blue;
  private final DrivePath red;
  private final AllianceSource alliance;

  public AlliancePath(
      PathShape blueShape, FieldSymmetry symmetry, AllianceSource alliance, WheelLimits limits) {
    blue = new DrivePath(blueShape, limits);
    red = new DrivePath(blueShape.flipped(symmetry), limits);
    this.alliance = alliance;
  }

  @Override
  public DrivePath path() {
    return alliance.isRed() ? red : blue;
  }
}
