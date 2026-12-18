package org.team11785.starforge.hardware.phoenix;

import com.ctre.phoenix6.configs.MotionMagicConfigs;
import com.ctre.phoenix6.configs.Slot0Configs;
import com.ctre.phoenix6.configs.Slot1Configs;
import com.ctre.phoenix6.configs.Slot2Configs;
import com.ctre.phoenix6.configs.SlotConfigs;
import com.ctre.phoenix6.configs.SoftwareLimitSwitchConfigs;
import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.signals.GravityTypeValue;
import com.ctre.phoenix6.signals.InvertedValue;
import com.ctre.phoenix6.signals.NeutralModeValue;
import org.team11785.starforge.mechanism.config.CurrentLimits;
import org.team11785.starforge.mechanism.config.HardwareLimits;
import org.team11785.starforge.mechanism.config.MechanismGains;
import org.team11785.starforge.mechanism.config.MechanismUnits;
import org.team11785.starforge.mechanism.config.MotionConstraints;
import org.team11785.starforge.mechanism.config.MotorGroupConfig;
import org.team11785.starforge.mechanism.config.SoftLimits;

/** Builds Talon FX configurations from Starforge's records, converting to mechanism rotations. */
public final class TalonFXConfigFactory {
  private static final int SLOT_0 = 0;
  private static final int SLOT_1 = 1;
  private static final int EXPO_GAINS_SLOT = 0;

  private TalonFXConfigFactory() {}

  /** A position mechanism driven by Motion Magic, with soft limits. */
  public static TalonFXConfiguration profiledPosition(
      MotorGroupConfig motors,
      MechanismUnits units,
      MechanismGains gains,
      GravityTypeValue gravityType,
      MotionConstraints motion,
      SoftLimits limits) {
    return profiledPosition(
        motors, units, new MechanismGains[] {gains}, gravityType, motion, limits);
  }

  /** A position mechanism with one gain slot per entry (at most three), slot 0 first. */
  public static TalonFXConfiguration profiledPosition(
      MotorGroupConfig motors,
      MechanismUnits units,
      MechanismGains[] slotGains,
      GravityTypeValue gravityType,
      MotionConstraints motion,
      SoftLimits limits) {
    TalonFXConfiguration configuration = base(motors, units);
    for (int slot = 0; slot < slotGains.length; slot++) {
      assignSlot(configuration, slot(slot, units, slotGains[slot], gravityType));
    }
    fillMotionMagic(configuration.MotionMagic, units, slotGains[EXPO_GAINS_SLOT], motion);
    fillSoftLimits(configuration.SoftwareLimitSwitch, units, limits, limits.isBounded());
    return configuration;
  }

  /** A velocity or voltage mechanism. */
  public static TalonFXConfiguration velocity(
      MotorGroupConfig motors, MechanismUnits units, MechanismGains gains) {
    TalonFXConfiguration configuration = base(motors, units);
    assignSlot(configuration, slot(SLOT_0, units, gains, GravityTypeValue.Elevator_Static));
    return configuration;
  }

  /** A follower: only neutral mode and current limits, since it copies the leader's output. */
  public static TalonFXConfiguration follower(MotorGroupConfig motors) {
    TalonFXConfiguration configuration = new TalonFXConfiguration();
    applyMotorOutput(configuration, motors);
    applyCurrentLimits(configuration, motors.currentLimits());
    return configuration;
  }

  /** Writes one slot's gains in mechanism rotations, keeping its slot number. */
  public static void fillSlot(
      SlotConfigs slot, MechanismUnits units, MechanismGains gains, GravityTypeValue gravityType) {
    slot.kP = units.gainPerMechanismRotation(gains.kP());
    slot.kD = units.gainPerMechanismRotation(gains.kD());
    slot.kS = gains.kS();
    slot.kG = gains.kG();
    slot.kV = units.gainPerMechanismRotation(gains.kV());
    slot.kA = units.gainPerMechanismRotation(gains.kA());
    slot.GravityType = gravityType;
  }

  public static void fillMotionMagic(
      MotionMagicConfigs motionMagic,
      MechanismUnits units,
      MechanismGains gains,
      MotionConstraints motion) {
    motionMagic.MotionMagicCruiseVelocity = units.toMechanismRotations(motion.cruiseVelocity());
    motionMagic.MotionMagicAcceleration = units.toMechanismRotations(motion.acceleration());
    motionMagic.MotionMagicJerk = units.toMechanismRotations(motion.jerk());
    motionMagic.MotionMagicExpo_kV = units.gainPerMechanismRotation(gains.kV());
    motionMagic.MotionMagicExpo_kA = units.gainPerMechanismRotation(gains.kA());
  }

  public static void fillSoftLimits(
      SoftwareLimitSwitchConfigs softLimits,
      MechanismUnits units,
      SoftLimits limits,
      boolean enabled) {
    softLimits.ForwardSoftLimitEnable = enabled;
    softLimits.ReverseSoftLimitEnable = enabled;
    if (limits.isBounded()) {
      softLimits.ForwardSoftLimitThreshold = units.toMechanismRotations(limits.maximum());
      softLimits.ReverseSoftLimitThreshold = units.toMechanismRotations(limits.minimum());
    }
  }

  /**
   * Adds hardware limit switches. The Talon stops output toward a pressed switch in its own 1 kHz
   * loop, and with auto-set it sets its position each time the switch is hit.
   */
  public static void fillHardwareLimits(
      TalonFXConfiguration configuration, HardwareLimits limits, MechanismUnits units) {
    HardwareLimitFill.fill(configuration.HardwareLimitSwitch, limits, units);
  }

  private static TalonFXConfiguration base(MotorGroupConfig motors, MechanismUnits units) {
    TalonFXConfiguration configuration = new TalonFXConfiguration();
    applyMotorOutput(configuration, motors);
    applyCurrentLimits(configuration, motors.currentLimits());
    configuration.Feedback.SensorToMechanismRatio = units.sensorToMechanismRatio();
    return configuration;
  }

  private static SlotConfigs slot(
      int number, MechanismUnits units, MechanismGains gains, GravityTypeValue gravityType) {
    SlotConfigs slot = new SlotConfigs();
    slot.SlotNumber = number;
    fillSlot(slot, units, gains, gravityType);
    return slot;
  }

  private static void assignSlot(TalonFXConfiguration configuration, SlotConfigs slot) {
    switch (slot.SlotNumber) {
      case SLOT_0 -> configuration.Slot0 = Slot0Configs.from(slot);
      case SLOT_1 -> configuration.Slot1 = Slot1Configs.from(slot);
      default -> configuration.Slot2 = Slot2Configs.from(slot);
    }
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

  private static void applyCurrentLimits(TalonFXConfiguration configuration, CurrentLimits limits) {
    configuration.CurrentLimits.StatorCurrentLimit = limits.statorAmpsPerMotor();
    configuration.CurrentLimits.StatorCurrentLimitEnable = true;
    configuration.CurrentLimits.SupplyCurrentLimit = limits.supplyAmpsPerMotor();
    configuration.CurrentLimits.SupplyCurrentLimitEnable = true;
    configuration.CurrentLimits.SupplyCurrentLowerLimit = limits.supplyLowerAmpsPerMotor();
    configuration.CurrentLimits.SupplyCurrentLowerTime = limits.supplyLowerTimeSeconds();
    configuration.TorqueCurrent.PeakForwardTorqueCurrent = limits.statorAmpsPerMotor();
    configuration.TorqueCurrent.PeakReverseTorqueCurrent = -limits.statorAmpsPerMotor();
  }
}
