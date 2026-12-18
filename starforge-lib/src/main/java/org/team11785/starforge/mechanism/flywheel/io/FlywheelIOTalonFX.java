package org.team11785.starforge.mechanism.flywheel.io;

import org.team11785.starforge.hardware.phoenix.PhoenixContext;
import org.team11785.starforge.hardware.phoenix.TalonFXConfigFactory;
import org.team11785.starforge.hardware.phoenix.TalonFXMotorGroup;
import org.team11785.starforge.mechanism.config.MechanismUnits;
import org.team11785.starforge.mechanism.flywheel.FlywheelConfig;

/** Talon FX flywheel using VelocityVoltage. */
public class FlywheelIOTalonFX implements FlywheelIO {
  private final MechanismUnits units;
  private final TalonFXMotorGroup motors;

  public FlywheelIOTalonFX(FlywheelConfig config, PhoenixContext phoenix) {
    units = MechanismUnits.rotary(config.motors().gearbox());
    motors =
        new TalonFXMotorGroup(
            config.motors(),
            TalonFXConfigFactory.velocity(config.motors(), units, config.gains()),
            phoenix);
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
}
