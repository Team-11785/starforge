package org.team11785.starforge.mechanism.pivot;

import edu.wpi.first.math.geometry.Rotation3d;

/** The axis an AdvantageScope component turns about, in its mount's frame. */
public enum ComponentAxis {
  /** About x: a climber that swings out sideways. */
  ROLL,
  /** About y: an arm or wrist that tips forward and back. */
  PITCH,
  /** About z: a turret. */
  YAW;

  private static final double NONE = 0.0;

  public Rotation3d rotation(double angleRadians) {
    return switch (this) {
      case ROLL -> new Rotation3d(angleRadians, NONE, NONE);
      case PITCH -> new Rotation3d(NONE, angleRadians, NONE);
      case YAW -> new Rotation3d(NONE, NONE, angleRadians);
    };
  }
}
