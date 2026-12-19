package org.team11785.starforge.hardware.rev;

import com.revrobotics.spark.SparkBase.ControlType;

/** REVLib's control type for each {@link SparkSetpointKind}. */
final class SparkControlTypes {
  private SparkControlTypes() {}

  static ControlType of(SparkSetpointKind kind) {
    return switch (kind) {
      case VOLTAGE -> ControlType.kVoltage;
      case VELOCITY -> ControlType.kVelocity;
      case POSITION -> ControlType.kPosition;
      case MAXMOTION_POSITION -> ControlType.kMAXMotionPositionControl;
    };
  }
}
