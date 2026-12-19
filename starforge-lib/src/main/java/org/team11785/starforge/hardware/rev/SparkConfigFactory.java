package org.team11785.starforge.hardware.rev;

import org.team11785.starforge.mechanism.config.CurrentLimits;
import org.team11785.starforge.mechanism.config.HardwareLimits;
import org.team11785.starforge.mechanism.config.LimitSwitchSource;
import org.team11785.starforge.mechanism.config.LimitSwitchSourceType;
import org.team11785.starforge.mechanism.config.MechanismGains;
import org.team11785.starforge.mechanism.config.MotionConstraints;
import org.team11785.starforge.mechanism.config.MotorGroupConfig;
import org.team11785.starforge.mechanism.config.SoftLimits;

/**
 * Writes Starforge's records into a {@link SparkConfigTarget} in Spark units, the REV counterpart
 * of {@code TalonFXConfigFactory}. Only the stator limit has a Spark equivalent (the smart current
 * limit); the supply limits, jerk and the Expo profile do not.
 */
public final class SparkConfigFactory {
  /** A Spark has four closed-loop slots. */
  public static final int MAX_SLOTS = 4;

  /**
   * 10 ms and a depth of 2 cut the NEO's default velocity filter lag (32 ms, depth 8) to about a
   * tenth, as AdvantageKit's Spark swerve template does.
   */
  public static final int ENCODER_MEASUREMENT_PERIOD_MS = 10;

  public static final int ENCODER_AVERAGE_DEPTH = 2;
  static final int ABSOLUTE_AVERAGE_DEPTH = 2;

  private static final String LIMIT_SOURCE_TEXT =
      "A Spark reads hardware limit switches only on its data port, not %s";
  private static final String TOO_MANY_SLOTS_TEXT = "A Spark has at most %d gain slots, not %d";

  private SparkConfigFactory() {}

  /**
   * Output, current limit, voltage compensation, the motor encoder in mechanism units and the
   * status frame periods: everything every Spark leader needs.
   */
  public static void base(
      SparkConfigTarget target,
      MotorGroupConfig motors,
      SparkMotorType motor,
      SparkUnits units,
      SparkSettings settings) {
    common(target, motors, settings);
    target.motorOutput(motors.leaderInverted(), motors.brakeWhenIdle());
    target.motorEncoderFactors(units.positionFactor(), units.velocityFactor());
    target.motorEncoderFilter(
        motor.hallSensor(), ENCODER_MEASUREMENT_PERIOD_MS, ENCODER_AVERAGE_DEPTH);
  }

  /** A follower copies the leader's output, inverted against it when the ids say so. */
  public static void follower(
      SparkConfigTarget target, MotorGroupConfig motors, SparkSettings settings) {
    common(target, motors, settings);
    target.motorOutput(false, motors.brakeWhenIdle());
    target.follow(motors.ids().leaderId(), motors.ids().followerOpposesLeader());
  }

  /** One gain slot per entry, slot 0 first, with the feedforward where {@code placement} says. */
  public static void slots(
      SparkConfigTarget target,
      SparkUnits units,
      MechanismGains[] slotGains,
      SparkGravityType gravity,
      SparkFeedforwardPlacement placement) {
    requireSlotCount(slotGains.length);
    for (int slot = 0; slot < slotGains.length; slot++) {
      fillSlot(target, slot, units, placement.gainsOnSpark(slotGains[slot]), gravity);
    }
  }

  /** One slot's PID (duty cycle units) and feedforward (volts per mechanism unit). */
  public static void fillSlot(
      SparkConfigTarget target,
      int slot,
      SparkUnits units,
      MechanismGains gains,
      SparkGravityType gravity) {
    target.pid(slot, units.proportionalGain(gains.kP()), units.derivativeGain(gains.kD()));
    target.feedforward(slot, gains.kS(), gains.kV(), gains.kA());
    gravity.write(target, slot, gains.kG());
  }

  /** MAXMotion cruise velocity and acceleration in mechanism units, for every used slot. */
  public static void maxMotion(SparkConfigTarget target, MotionConstraints motion, int slotCount) {
    for (int slot = 0; slot < slotCount; slot++) {
      target.maxMotion(slot, motion.cruiseVelocity(), motion.acceleration());
    }
  }

  /** Soft limits in mechanism units, enabled only when both ends are finite. */
  public static void softLimits(SparkConfigTarget target, SoftLimits limits) {
    if (limits.isBounded()) {
      target.softLimits(limits.minimum(), limits.maximum(), true);
    } else {
      target.softLimits(0.0, 0.0, false);
    }
  }

  /**
   * Limit switches on the data port. The Spark stops output toward a pressed switch in its own
   * loop, and with auto-set it sets the motor encoder's position each time the switch is hit.
   */
  public static void hardwareLimits(SparkConfigTarget target, HardwareLimits limits) {
    LimitSwitchSource forward = requireDataPort(limits.forward());
    LimitSwitchSource reverse = requireDataPort(limits.reverse());
    target.forwardLimitSwitch(
        forward.enabled(), forward.normallyClosed(), setsPosition(forward), forward.autosetValue());
    target.reverseLimitSwitch(
        reverse.enabled(), reverse.normallyClosed(), setsPosition(reverse), reverse.autosetValue());
  }

  /**
   * Closes the loop on a through-bore on the data port, reading radians in (-π, π].
   *
   * @param addedOffsetRotations Starforge's offset convention: added to the raw reading
   * @param encoderRotationsPerMechanismRotation 1 with the encoder on the output shaft
   */
  public static void absoluteFeedback(
      SparkConfigTarget target,
      double addedOffsetRotations,
      boolean inverted,
      double encoderRotationsPerMechanismRotation) {
    double positionFactor = SparkUnits.absolutePositionFactor(encoderRotationsPerMechanismRotation);
    target.absoluteEncoder(
        positionFactor,
        SparkUnits.velocityFactorFor(positionFactor),
        SparkUnits.zeroOffsetFromAddedOffset(addedOffsetRotations),
        inverted,
        ABSOLUTE_AVERAGE_DEPTH);
    target.feedbackSensor(SparkFeedbackSensor.DATA_PORT_ABSOLUTE);
  }

  private static void common(
      SparkConfigTarget target, MotorGroupConfig motors, SparkSettings settings) {
    target.smartCurrentLimit(smartCurrentLimitAmps(motors.currentLimits()));
    target.voltageCompensation(settings.nominalVolts());
    target.signalPeriods(settings.signals());
  }

  /** The smart current limit limits motor (stator) current, so it takes the stator limit. */
  static int smartCurrentLimitAmps(CurrentLimits limits) {
    return (int) Math.round(limits.statorAmpsPerMotor());
  }

  private static boolean setsPosition(LimitSwitchSource source) {
    return source.enabled() && source.autosetPosition();
  }

  private static LimitSwitchSource requireDataPort(LimitSwitchSource source) {
    LimitSwitchSourceType type = source.type();
    if (type != LimitSwitchSourceType.DISABLED && type != LimitSwitchSourceType.SPARK_DATA_PORT) {
      throw new IllegalArgumentException(String.format(LIMIT_SOURCE_TEXT, type));
    }
    return source;
  }

  private static void requireSlotCount(int count) {
    if (count > MAX_SLOTS) {
      throw new IllegalArgumentException(String.format(TOO_MANY_SLOTS_TEXT, MAX_SLOTS, count));
    }
  }
}
