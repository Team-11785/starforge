package org.team11785.starforge.input;

/** A drive input the test sets directly, standing in for any controller. */
class FakeDriveInput implements DriveInput {
  double forward = 0.0;
  double left = 0.0;
  double counterClockwise = 0.0;

  @Override
  public double forward() {
    return forward;
  }

  @Override
  public double left() {
    return left;
  }

  @Override
  public double counterClockwise() {
    return counterClockwise;
  }
}
