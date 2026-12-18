package org.team11785.starforge.mechanism.flywheel.io;

import com.ctre.phoenix6.signals.GravityTypeValue;
import org.team11785.starforge.hardware.phoenix.PhoenixContext;
import org.team11785.starforge.hardware.phoenix.TalonFXConfigFactory;
import org.team11785.starforge.hardware.phoenix.TalonFXLiveConfig;
import org.team11785.starforge.hardware.phoenix.TalonFXMotorGroup;
import org.team11785.starforge.mechanism.config.MechanismGains;
import org.team11785.starforge.mechanism.config.MechanismUnits;
import org.team11785.starforge.mechanism.flywheel.FlywheelConfig;

/** Talon FX flywheel using VelocityVoltage, or VelocityTorqueCurrentFOC when configured. */
public class FlywheelIOTalonFX implements FlywheelIO {
  private static final int ONLY_SLOT = 0;

  private final MechanismUnits units;
  private final TalonFXMotorGroup motors;
  private final TalonFXLiveConfig liveConfig;

  public FlywheelIOTalonFX(FlywheelConfig config, PhoenixContext phoenix) {
    units = MechanismUnits.rotary(config.motors().gearbox());
    motors =
        new TalonFXMotorGroup(
            config.motors(),
            TalonFXConfigFactory.velocity(config.motors(), units, config.gains()),
            phoenix);
    liveConfig =
        new TalonFXLiveConfig(motors.configurator(), units, GravityTypeValue.Elevator_Static);
  }

  @Override
  public void updateInputs(FlywheelIOInputs inputs) {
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
  public void runVelocity(double radiansPerSecond) {
    motors.runVelocity(units.toMechanismRotations(radiansPerSecond));
  }

  @Override
  public void stop() {
    motors.stop();
  }

  @Override
  public void useGains(MechanismGains gains) {
    liveConfig.useGains(ONLY_SLOT, gains);
  }
}
