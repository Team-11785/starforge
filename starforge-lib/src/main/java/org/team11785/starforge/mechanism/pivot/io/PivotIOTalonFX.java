package org.team11785.starforge.mechanism.pivot.io;

import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.signals.GravityTypeValue;
import org.team11785.starforge.hardware.phoenix.HardLimitState;
import org.team11785.starforge.hardware.phoenix.PhoenixContext;
import org.team11785.starforge.hardware.phoenix.TalonFXConfigFactory;
import org.team11785.starforge.hardware.phoenix.TalonFXLiveConfig;
import org.team11785.starforge.hardware.phoenix.TalonFXMotorGroup;
import org.team11785.starforge.mechanism.config.MechanismGains;
import org.team11785.starforge.mechanism.config.MechanismUnits;
import org.team11785.starforge.mechanism.config.MotionConstraints;
import org.team11785.starforge.mechanism.pivot.PivotConfig;

/**
 * Talon FX pivot. On the rotor sensor it is seeded with the starting angle at boot; with a fused or
 * remote CANcoder it reads the absolute angle. Arm_Cosine gravity works because 0 rotations is
 * horizontal.
 */
public class PivotIOTalonFX implements PivotIO {
  private static final int ONLY_SLOT = 0;

  private final MechanismUnits units;
  private final TalonFXMotorGroup motors;
  private final TalonFXLiveConfig liveConfig;
  private final HardLimitState hardLimits;
  private MechanismGains gains;

  public PivotIOTalonFX(PivotConfig config, PhoenixContext phoenix) {
    units = MechanismUnits.rotary(config.motors().gearbox());
    gains = config.gains();
    motors =
        new TalonFXMotorGroup(
            config.motors(), configuration(config, units), config.motion().shape(), phoenix);
    liveConfig = new TalonFXLiveConfig(motors.configurator(), units, GravityTypeValue.Arm_Cosine);
    hardLimits = motors.hardLimitState(config.hardwareLimits(), phoenix);
    if (!config.encoder().type().readsAbsoluteAngle()) {
      resetAngle(config.startingAngleRadians());
    }
  }

  @Override
  public void updateInputs(PivotIOInputs inputs) {
    inputs.connected = motors.leaderConnected();
    inputs.followerConnected = motors.followerConnected();
    inputs.positionRadians = units.toUnits(motors.positionRotations());
    inputs.velocityRadiansPerSecond = units.toUnits(motors.velocityRotationsPerSecond());
    inputs.appliedVolts = motors.appliedVolts();
    inputs.supplyCurrentAmps = motors.supplyCurrentAmps();
    inputs.statorCurrentAmps = motors.statorCurrentAmps();
    inputs.followerStatorCurrentAmps = motors.followerStatorCurrentAmps();
    inputs.temperatureCelsius = motors.temperatureCelsius();
    inputs.followerTemperatureCelsius = motors.followerTemperatureCelsius();
    inputs.forwardLimit = hardLimits.forwardAsserted();
    inputs.reverseLimit = hardLimits.reverseAsserted();
  }

  @Override
  public void runVoltage(double volts) {
    motors.runVoltage(volts);
  }

  @Override
  public void runHomingVoltage(double volts) {
    motors.runVoltageIgnoringSoftLimits(volts);
  }

  @Override
  public void runToAngle(double angleRadians) {
    motors.runMotionMagic(units.toMechanismRotations(angleRadians));
  }

  @Override
  public void stop() {
    motors.stop();
  }

  @Override
  public void resetAngle(double angleRadians) {
    motors.resetPosition(units.toMechanismRotations(angleRadians));
  }

  @Override
  public void useMotion(MotionConstraints constraints) {
    liveConfig.useMotion(constraints, gains);
  }

  @Override
  public void useGains(MechanismGains newGains) {
    gains = newGains;
    liveConfig.useGains(ONLY_SLOT, newGains);
  }

  private static TalonFXConfiguration configuration(PivotConfig config, MechanismUnits units) {
    TalonFXConfiguration configuration =
        TalonFXConfigFactory.profiledPosition(
            config.motors(),
            units,
            config.gains(),
            GravityTypeValue.Arm_Cosine,
            config.motion(),
            config.travel());
    if (config.encoder().type().readsAbsoluteAngle()) {
      PivotCANcoderFeedback.attach(configuration, config);
    }
    TalonFXConfigFactory.fillHardwareLimits(configuration, config.hardwareLimits(), units);
    return configuration;
  }
}
