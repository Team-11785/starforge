package org.team11785.starforge.mechanism.turret.io;

import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.signals.GravityTypeValue;
import org.team11785.starforge.hardware.phoenix.PhoenixContext;
import org.team11785.starforge.hardware.phoenix.TalonFXConfigFactory;
import org.team11785.starforge.hardware.phoenix.TalonFXLiveConfig;
import org.team11785.starforge.hardware.phoenix.TalonFXMotorGroup;
import org.team11785.starforge.mechanism.config.MechanismGains;
import org.team11785.starforge.mechanism.config.MechanismUnits;
import org.team11785.starforge.mechanism.config.MotionConstraints;
import org.team11785.starforge.mechanism.turret.TurretConfig;

/**
 * Talon FX turret on its rotor sensor, seeded with the starting angle at boot; the cable wrap is
 * the Talon's soft limits. Moves use Motion Magic, tracking uses PositionVoltage (or
 * PositionTorqueCurrentFOC) with the target velocity as feedforward. Gravity is off (kG unused).
 */
public class TurretIOTalonFX implements TurretIO {
  private static final int ONLY_SLOT = 0;
  private static final GravityTypeValue NO_GRAVITY_TYPE = GravityTypeValue.Elevator_Static;

  private final MechanismUnits units;
  private final TalonFXMotorGroup motors;
  private final TalonFXLiveConfig liveConfig;
  private MechanismGains gains;

  public TurretIOTalonFX(TurretConfig config, PhoenixContext phoenix) {
    units = MechanismUnits.rotary(config.motors().gearbox());
    gains = config.gains();
    motors =
        new TalonFXMotorGroup(
            config.motors(), configuration(config, units), config.motion().shape(), phoenix);
    liveConfig = new TalonFXLiveConfig(motors.configurator(), units, NO_GRAVITY_TYPE);
    resetAngle(config.startingAngleRadians());
  }

  @Override
  public void updateInputs(TurretIOInputs inputs) {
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
  }

  @Override
  public void runVoltage(double volts) {
    motors.runVoltage(volts);
  }

  @Override
  public void runToAngle(double angleRadians) {
    motors.runMotionMagic(units.toMechanismRotations(angleRadians));
  }

  @Override
  public void trackAngle(double angleRadians, double velocityRadiansPerSecond) {
    motors.runPosition(
        units.toMechanismRotations(angleRadians),
        units.toMechanismRotations(velocityRadiansPerSecond));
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

  private static TalonFXConfiguration configuration(TurretConfig config, MechanismUnits units) {
    return TalonFXConfigFactory.profiledPosition(
        config.motors(),
        units,
        config.gains(),
        NO_GRAVITY_TYPE,
        config.motion(),
        config.cableWrap());
  }
}
