package org.team11785.starforge.hardware.rev;

/** Keeps every value the factory writes, one field per setting, slots indexed by number. */
public class RecordingSparkConfigTarget implements SparkConfigTarget {
  private static final int SLOTS = SparkConfigFactory.MAX_SLOTS;

  public boolean inverted;
  public boolean brakeWhenIdle;
  public int smartCurrentLimitAmps;
  public double nominalVolts;
  public double positionFactor;
  public double velocityFactor;
  public boolean hallSensor;
  public int measurementPeriodMs;
  public int averageDepth;
  public double absolutePositionFactor;
  public double absoluteVelocityFactor;
  public double absoluteZeroOffset;
  public boolean absoluteInverted;
  public SparkFeedbackSensor feedbackSensor = SparkFeedbackSensor.MOTOR_ENCODER;
  public final double[] kP = new double[SLOTS];
  public final double[] kD = new double[SLOTS];
  public final double[] kS = new double[SLOTS];
  public final double[] kV = new double[SLOTS];
  public final double[] kA = new double[SLOTS];
  public final Double[] kG = new Double[SLOTS];
  public final Double[] kCos = new Double[SLOTS];
  public final double[] kCosRatio = new double[SLOTS];
  public final double[] cruiseVelocity = new double[SLOTS];
  public final double[] maxAcceleration = new double[SLOTS];
  public int slotsWritten;
  public double wrapMin;
  public double wrapMax;
  public boolean wrapping;
  public double reverseSoftLimit;
  public double forwardSoftLimit;
  public boolean softLimitsEnabled;
  public boolean forwardStops;
  public boolean forwardNormallyClosed;
  public boolean forwardSetsPosition;
  public double forwardPosition;
  public boolean reverseStops;
  public boolean reverseNormallyClosed;
  public boolean reverseSetsPosition;
  public double reversePosition;
  public SparkSignalPeriods periods;
  public int followedLeaderId = -1;
  public boolean opposesLeader;

  @Override
  public void motorOutput(boolean inverted, boolean brakeWhenIdle) {
    this.inverted = inverted;
    this.brakeWhenIdle = brakeWhenIdle;
  }

  @Override
  public void smartCurrentLimit(int amps) {
    smartCurrentLimitAmps = amps;
  }

  @Override
  public void voltageCompensation(double nominalVolts) {
    this.nominalVolts = nominalVolts;
  }

  @Override
  public void motorEncoderFactors(double positionFactor, double velocityFactor) {
    this.positionFactor = positionFactor;
    this.velocityFactor = velocityFactor;
  }

  @Override
  public void motorEncoderFilter(boolean hallSensor, int measurementPeriodMs, int averageDepth) {
    this.hallSensor = hallSensor;
    this.measurementPeriodMs = measurementPeriodMs;
    this.averageDepth = averageDepth;
  }

  @Override
  public void absoluteEncoder(
      double positionFactor,
      double velocityFactor,
      double zeroOffsetRotations,
      boolean inverted,
      int averageDepth) {
    absolutePositionFactor = positionFactor;
    absoluteVelocityFactor = velocityFactor;
    absoluteZeroOffset = zeroOffsetRotations;
    absoluteInverted = inverted;
  }

  @Override
  public void feedbackSensor(SparkFeedbackSensor sensor) {
    feedbackSensor = sensor;
  }

  @Override
  public void pid(int slot, double kP, double kD) {
    this.kP[slot] = kP;
    this.kD[slot] = kD;
    slotsWritten = Math.max(slotsWritten, slot + 1);
  }

  @Override
  public void feedforward(int slot, double kS, double kV, double kA) {
    this.kS[slot] = kS;
    this.kV[slot] = kV;
    this.kA[slot] = kA;
  }

  @Override
  public void constantGravity(int slot, double kG) {
    this.kG[slot] = kG;
  }

  @Override
  public void cosineGravity(int slot, double kCos, double kCosRatio) {
    this.kCos[slot] = kCos;
    this.kCosRatio[slot] = kCosRatio;
  }

  @Override
  public void maxMotion(int slot, double cruiseVelocity, double maxAcceleration) {
    this.cruiseVelocity[slot] = cruiseVelocity;
    this.maxAcceleration[slot] = maxAcceleration;
  }

  @Override
  public void positionWrapping(double minInput, double maxInput) {
    wrapping = true;
    wrapMin = minInput;
    wrapMax = maxInput;
  }

  @Override
  public void softLimits(double reverseLimit, double forwardLimit, boolean enabled) {
    reverseSoftLimit = reverseLimit;
    forwardSoftLimit = forwardLimit;
    softLimitsEnabled = enabled;
  }

  @Override
  public void forwardLimitSwitch(
      boolean stopsMotor, boolean normallyClosed, boolean setsPosition, double position) {
    forwardStops = stopsMotor;
    forwardNormallyClosed = normallyClosed;
    forwardSetsPosition = setsPosition;
    forwardPosition = position;
  }

  @Override
  public void reverseLimitSwitch(
      boolean stopsMotor, boolean normallyClosed, boolean setsPosition, double position) {
    reverseStops = stopsMotor;
    reverseNormallyClosed = normallyClosed;
    reverseSetsPosition = setsPosition;
    reversePosition = position;
  }

  @Override
  public void signalPeriods(SparkSignalPeriods periods) {
    this.periods = periods;
  }

  @Override
  public void follow(int leaderId, boolean opposeLeader) {
    followedLeaderId = leaderId;
    opposesLeader = opposeLeader;
  }
}
