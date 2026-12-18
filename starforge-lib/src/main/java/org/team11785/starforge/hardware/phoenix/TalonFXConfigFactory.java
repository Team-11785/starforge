package org.team11785.starforge.hardware.phoenix;

import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.signals.GravityTypeValue;
import com.ctre.phoenix6.signals.InvertedValue;
import com.ctre.phoenix6.signals.NeutralModeValue;
import org.team11785.starforge.mechanism.config.MechanismGains;
import org.team11785.starforge.mechanism.config.MechanismUnits;
import org.team11785.starforge.mechanism.config.MotionConstraints;
import org.team11785.starforge.mechanism.config.MotorGroupConfig;
import org.team11785.starforge.mechanism.config.SoftLimits;

/** Builds Talon FX configurations from Starforge's records, converting to mechanism rotations. */
public final class TalonFXConfigFactory {
  private TalonFXConfigFactory() {}

  /** A position mechanism driven by Motion Magic, with soft limits. */
  public static TalonFXConfiguration profiledPosition(
      MotorGroupConfig motors,
      MechanismUnits units,
      MechanismGains gains,
      GravityTypeValue gravityType,
      MotionConstraints motion,
      SoftLimits limits) {
    TalonFXConfiguration configuration = velocity(motors, units, gains);
    configuration.Slot0.GravityType = gravityType;
    applyMotionMagic(configuration, units, gains, motion);
    applySoftLimits(configuration, units, limits);
    return configuration;
  }

  /** A velocity or voltage mechanism. */
  public static TalonFXConfiguration velocity(
      MotorGroupConfig motors, MechanismUnits units, MechanismGains gains) {
    TalonFXConfiguration configuration = new TalonFXConfiguration();
    applyMotorOutput(configuration, motors);
    applyCurrentLimits(configuration, motors);
    configuration.Feedback.SensorToMechanismRatio = units.sensorToMechanismRatio();
    applySlot0(configuration, units, gains);
    return configuration;
  }

  /** A follower: only neutral mode and current limits, since it copies the leader's output. */
  public static TalonFXConfiguration follower(MotorGroupConfig motors) {
    TalonFXConfiguration configuration = new TalonFXConfiguration();
    applyMotorOutput(configuration, motors);
    applyCurrentLimits(configuration, motors);
    return configuration;
  }

  private static void applyMotorOutput(
      TalonFXConfiguration configuration, MotorGroupConfig motors) {
    configuration.MotorOutput.Inverted =
        motors.leaderInverted()
            ? InvertedValue.Clockwise_Positive
            : InvertedValue.CounterClockwise_Positive;
    configuration.MotorOutput.NeutralMode =
        motors.brakeWhenIdle() ? NeutralModeValue.Brake : NeutralModeValue.Coast;
  }

  private static void applyCurrentLimits(
      TalonFXConfiguration configuration, MotorGroupConfig motors) {
    configuration.CurrentLimits.StatorCurrentLimit = motors.currentLimits().statorAmpsPerMotor();
    configuration.CurrentLimits.StatorCurrentLimitEnable = true;
    configuration.CurrentLimits.SupplyCurrentLimit = motors.currentLimits().supplyAmpsPerMotor();
    configuration.CurrentLimits.SupplyCurrentLimitEnable = true;
  }

  private static void applySlot0(
      TalonFXConfiguration configuration, MechanismUnits units, MechanismGains gains) {
    configuration.Slot0.kP = units.gainPerMechanismRotation(gains.kP());
    configuration.Slot0.kD = units.gainPerMechanismRotation(gains.kD());
    configuration.Slot0.kS = gains.kS();
    configuration.Slot0.kG = gains.kG();
    configuration.Slot0.kV = units.gainPerMechanismRotation(gains.kV());
    configuration.Slot0.kA = units.gainPerMechanismRotation(gains.kA());
  }

  private static void applyMotionMagic(
      TalonFXConfiguration configuration,
      MechanismUnits units,
      MechanismGains gains,
      MotionConstraints motion) {
    configuration.MotionMagic.MotionMagicCruiseVelocity =
        units.toMechanismRotations(motion.cruiseVelocity());
    configuration.MotionMagic.MotionMagicAcceleration =
        units.toMechanismRotations(motion.acceleration());
    configuration.MotionMagic.MotionMagicJerk = units.toMechanismRotations(motion.jerk());
    configuration.MotionMagic.MotionMagicExpo_kV = units.gainPerMechanismRotation(gains.kV());
    configuration.MotionMagic.MotionMagicExpo_kA = units.gainPerMechanismRotation(gains.kA());
  }

  private static void applySoftLimits(
      TalonFXConfiguration configuration, MechanismUnits units, SoftLimits limits) {
    boolean enabled = limits.isBounded();
    configuration.SoftwareLimitSwitch.ForwardSoftLimitEnable = enabled;
    configuration.SoftwareLimitSwitch.ReverseSoftLimitEnable = enabled;
    if (enabled) {
      configuration.SoftwareLimitSwitch.ForwardSoftLimitThreshold =
          units.toMechanismRotations(limits.maximum());
      configuration.SoftwareLimitSwitch.ReverseSoftLimitThreshold =
          units.toMechanismRotations(limits.minimum());
    }
  }
}
