package org.team11785.starforge.hardware.rev;

/**
 * Where {@link SparkConfigFactory} writes a Spark configuration, already in Spark units. The real
 * target fills a REVLib {@code SparkBaseConfig}; tests record the values, so the mapping is checked
 * without REVLib's native library.
 */
public interface SparkConfigTarget {
  void motorOutput(boolean inverted, boolean brakeWhenIdle);

  void smartCurrentLimit(int amps);

  void voltageCompensation(double nominalVolts);

  void motorEncoderFactors(double positionFactor, double velocityFactor);

  /**
   * @param hallSensor true for a NEO or NEO 550 (UVW settings), false for a Vortex (quadrature)
   */
  void motorEncoderFilter(boolean hallSensor, int measurementPeriodMs, int averageDepth);

  void absoluteEncoder(
      double positionFactor,
      double velocityFactor,
      double zeroOffsetRotations,
      boolean inverted,
      int averageDepth);

  void feedbackSensor(SparkFeedbackSensor sensor);

  void pid(int slot, double kP, double kD);

  /** Volts, volts per unit/s and volts per unit/s². */
  void feedforward(int slot, double kS, double kV, double kA);

  void constantGravity(int slot, double kG);

  /**
   * @param kCosRatio converts the feedback position to the rotations whose cosine is taken
   */
  void cosineGravity(int slot, double kCos, double kCosRatio);

  void maxMotion(int slot, double cruiseVelocity, double maxAcceleration);

  void positionWrapping(double minInput, double maxInput);

  void softLimits(double reverseLimit, double forwardLimit, boolean enabled);

  void forwardLimitSwitch(
      boolean stopsMotor, boolean normallyClosed, boolean setsPosition, double position);

  void reverseLimitSwitch(
      boolean stopsMotor, boolean normallyClosed, boolean setsPosition, double position);

  void signalPeriods(SparkSignalPeriods periods);

  void follow(int leaderId, boolean opposeLeader);
}
