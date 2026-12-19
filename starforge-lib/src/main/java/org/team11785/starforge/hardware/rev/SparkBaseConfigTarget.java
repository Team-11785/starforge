package org.team11785.starforge.hardware.rev;

import com.revrobotics.spark.ClosedLoopSlot;
import com.revrobotics.spark.FeedbackSensor;
import com.revrobotics.spark.config.LimitSwitchConfig;
import com.revrobotics.spark.config.LimitSwitchConfig.Behavior;
import com.revrobotics.spark.config.LimitSwitchConfig.Type;
import com.revrobotics.spark.config.MAXMotionConfig.MAXMotionPositionMode;
import com.revrobotics.spark.config.SparkBaseConfig;
import com.revrobotics.spark.config.SparkBaseConfig.IdleMode;

/** Writes {@link SparkConfigFactory}'s values into a REVLib {@link SparkBaseConfig}. */
public class SparkBaseConfigTarget implements SparkConfigTarget {
  private static final double NO_INTEGRAL = 0.0;
  private static final boolean ZERO_CENTERED = true;
  private static final boolean WRAPPING_ON = true;
  private static final ClosedLoopSlot[] SLOTS = ClosedLoopSlot.values();

  private final SparkBaseConfig config;

  public SparkBaseConfigTarget(SparkBaseConfig config) {
    this.config = config;
  }

  public SparkBaseConfig config() {
    return config;
  }

  /** The REVLib slot for a slot number, without allocating. */
  public static ClosedLoopSlot slot(int number) {
    return SLOTS[number];
  }

  @Override
  public void motorOutput(boolean inverted, boolean brakeWhenIdle) {
    config.inverted(inverted).idleMode(brakeWhenIdle ? IdleMode.kBrake : IdleMode.kCoast);
  }

  @Override
  public void smartCurrentLimit(int amps) {
    config.smartCurrentLimit(amps);
  }

  @Override
  public void voltageCompensation(double nominalVolts) {
    config.voltageCompensation(nominalVolts);
  }

  @Override
  public void motorEncoderFactors(double positionFactor, double velocityFactor) {
    config
        .encoder
        .positionConversionFactor(positionFactor)
        .velocityConversionFactor(velocityFactor);
  }

  @Override
  public void motorEncoderFilter(boolean hallSensor, int measurementPeriodMs, int averageDepth) {
    if (hallSensor) {
      config.encoder.uvwMeasurementPeriod(measurementPeriodMs).uvwAverageDepth(averageDepth);
    } else {
      config
          .encoder
          .quadratureMeasurementPeriod(measurementPeriodMs)
          .quadratureAverageDepth(averageDepth);
    }
  }

  @Override
  public void absoluteEncoder(
      double positionFactor,
      double velocityFactor,
      double zeroOffsetRotations,
      boolean inverted,
      int averageDepth) {
    config
        .absoluteEncoder
        .positionConversionFactor(positionFactor)
        .velocityConversionFactor(velocityFactor)
        .zeroOffset(zeroOffsetRotations)
        .inverted(inverted)
        .averageDepth(averageDepth)
        .zeroCentered(ZERO_CENTERED);
  }

  @Override
  public void feedbackSensor(SparkFeedbackSensor sensor) {
    config.closedLoop.feedbackSensor(
        sensor == SparkFeedbackSensor.DATA_PORT_ABSOLUTE
            ? FeedbackSensor.kAbsoluteEncoder
            : FeedbackSensor.kPrimaryEncoder);
  }

  @Override
  public void pid(int slot, double kP, double kD) {
    config.closedLoop.pid(kP, NO_INTEGRAL, kD, slot(slot));
  }

  @Override
  public void feedforward(int slot, double kS, double kV, double kA) {
    config.closedLoop.feedForward.kS(kS, slot(slot)).kV(kV, slot(slot)).kA(kA, slot(slot));
  }

  @Override
  public void constantGravity(int slot, double kG) {
    config.closedLoop.feedForward.kG(kG, slot(slot));
  }

  @Override
  public void cosineGravity(int slot, double kCos, double kCosRatio) {
    config.closedLoop.feedForward.kCos(kCos, slot(slot)).kCosRatio(kCosRatio, slot(slot));
  }

  @Override
  public void maxMotion(int slot, double cruiseVelocity, double maxAcceleration) {
    config
        .closedLoop
        .maxMotion
        .cruiseVelocity(cruiseVelocity, slot(slot))
        .maxAcceleration(maxAcceleration, slot(slot))
        .positionMode(MAXMotionPositionMode.kMAXMotionTrapezoidal, slot(slot));
  }

  @Override
  public void positionWrapping(double minInput, double maxInput) {
    config
        .closedLoop
        .positionWrappingEnabled(WRAPPING_ON)
        .positionWrappingInputRange(minInput, maxInput);
  }

  @Override
  public void softLimits(double reverseLimit, double forwardLimit, boolean enabled) {
    config
        .softLimit
        .forwardSoftLimit(forwardLimit)
        .forwardSoftLimitEnabled(enabled)
        .reverseSoftLimit(reverseLimit)
        .reverseSoftLimitEnabled(enabled);
  }

  @Override
  public void forwardLimitSwitch(
      boolean stopsMotor, boolean normallyClosed, boolean setsPosition, double position) {
    LimitSwitchConfig limits = config.limitSwitch;
    limits
        .forwardLimitSwitchTriggerBehavior(behavior(stopsMotor, setsPosition))
        .forwardLimitSwitchType(type(normallyClosed))
        .forwardLimitSwitchPosition(position);
  }

  @Override
  public void reverseLimitSwitch(
      boolean stopsMotor, boolean normallyClosed, boolean setsPosition, double position) {
    LimitSwitchConfig limits = config.limitSwitch;
    limits
        .reverseLimitSwitchTriggerBehavior(behavior(stopsMotor, setsPosition))
        .reverseLimitSwitchType(type(normallyClosed))
        .reverseLimitSwitchPosition(position);
  }

  @Override
  public void signalPeriods(SparkSignalPeriods periods) {
    int output = periods.outputPeriodMs();
    int encoder = periods.encoderPeriodMs();
    int faults = periods.faultPeriodMs();
    config
        .signals
        .appliedOutputPeriodMs(output)
        .busVoltagePeriodMs(output)
        .outputCurrentPeriodMs(output)
        .motorTemperaturePeriodMs(output)
        .limitsPeriodMs(output)
        .primaryEncoderPositionPeriodMs(encoder)
        .primaryEncoderVelocityPeriodMs(encoder)
        .absoluteEncoderPositionPeriodMs(encoder)
        .absoluteEncoderVelocityPeriodMs(encoder)
        .faultsPeriodMs(faults)
        .warningsPeriodMs(faults);
  }

  @Override
  public void follow(int leaderId, boolean opposeLeader) {
    config.follow(leaderId, opposeLeader);
  }

  private static Behavior behavior(boolean stopsMotor, boolean setsPosition) {
    if (!stopsMotor) {
      return Behavior.kKeepMovingMotor;
    }
    return setsPosition ? Behavior.kStopMovingMotorAndSetPosition : Behavior.kStopMovingMotor;
  }

  private static Type type(boolean normallyClosed) {
    return normallyClosed ? Type.kNormallyClosed : Type.kNormallyOpen;
  }
}
