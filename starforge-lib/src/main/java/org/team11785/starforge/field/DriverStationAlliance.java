package org.team11785.starforge.field;

/** The alliance the Driver Station reports; blue until it reports one. */
public class DriverStationAlliance implements AllianceSource {
  @Override
  public boolean isRed() {
    return AllianceFlip.isRedAlliance();
  }
}
