package org.team11785.starforge.input;

import org.wpilib.math.util.MathUtil;

/**
 * A {@link DriveInput} with {@link JoystickShaping}'s feel applied, without allocating: the
 * translation gets a round deadband and is squared along its own direction, the rotation is
 * deadbanded and squared keeping its sign.
 */
public class ShapedDriveInput implements DriveInput {
  private final DriveInput raw;
  private final double deadband;

  public ShapedDriveInput(DriveInput raw, double deadband) {
    this.raw = raw;
    this.deadband = deadband;
  }

  @Override
  public double forward() {
    return raw.forward() * translationScale();
  }

  @Override
  public double left() {
    return raw.left() * translationScale();
  }

  @Override
  public double counterClockwise() {
    return JoystickShaping.shapeAxis(raw.counterClockwise(), deadband);
  }

  /** Shaped length over raw length, so each axis keeps the stick's direction. */
  private double translationScale() {
    double rawLength = Math.hypot(raw.forward(), raw.left());
    double shapedLength = MathUtil.applyDeadband(rawLength, deadband);
    if (shapedLength == 0.0) {
      return 0.0;
    }
    return shapedLength * shapedLength / rawLength;
  }
}
