package org.team11785.starforge.mechanism.pivot.io;

import org.team11785.starforge.hardware.rev.SparkConfigTarget;
import org.team11785.starforge.hardware.rev.SparkFeedbackSensor;
import org.team11785.starforge.hardware.rev.SparkSignalPeriods;

/** Accepts every write and keeps nothing; the factory's values are tested in hardware.rev. */
class UnusedSparkConfigTarget implements SparkConfigTarget {
  @Override
  public void motorOutput(boolean inverted, boolean brakeWhenIdle) {}

  @Override
  public void smartCurrentLimit(int amps) {}

  @Override
  public void voltageCompensation(double nominalVolts) {}

  @Override
  public void motorEncoderFactors(double positionFactor, double velocityFactor) {}

  @Override
  public void motorEncoderFilter(boolean hallSensor, int measurementPeriodMs, int averageDepth) {}

  @Override
  public void absoluteEncoder(
      double positionFactor,
      double velocityFactor,
      double zeroOffsetRotations,
      boolean inverted,
      int averageDepth) {}

  @Override
  public void feedbackSensor(SparkFeedbackSensor sensor) {}

  @Override
  public void pid(int slot, double kP, double kD) {}

  @Override
  public void feedforward(int slot, double kS, double kV, double kA) {}

  @Override
  public void constantGravity(int slot, double kG) {}

  @Override
  public void cosineGravity(int slot, double kCos, double kCosRatio) {}

  @Override
  public void maxMotion(int slot, double cruiseVelocity, double maxAcceleration) {}

  @Override
  public void positionWrapping(double minInput, double maxInput) {}

  @Override
  public void softLimits(double reverseLimit, double forwardLimit, boolean enabled) {}

  @Override
  public void forwardLimitSwitch(
      boolean stopsMotor, boolean normallyClosed, boolean setsPosition, double position) {}

  @Override
  public void reverseLimitSwitch(
      boolean stopsMotor, boolean normallyClosed, boolean setsPosition, double position) {}

  @Override
  public void signalPeriods(SparkSignalPeriods periods) {}

  @Override
  public void follow(int leaderId, boolean opposeLeader) {}
}
