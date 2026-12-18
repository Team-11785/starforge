package org.team11785.starforge.mechanism.roller.io;

import org.team11785.starforge.hardware.phoenix.PhoenixContext;
import org.team11785.starforge.hardware.phoenix.TalonFXConfigFactory;
import org.team11785.starforge.hardware.phoenix.TalonFXMotorGroup;
import org.team11785.starforge.mechanism.config.MechanismUnits;
import org.team11785.starforge.mechanism.roller.RollerConfig;

/** Talon FX roller. It has no piece sensor of its own; pair it with a current detector. */
public class RollerIOTalonFX implements RollerIO {
  private final MechanismUnits units;
  private final TalonFXMotorGroup motors;

  public RollerIOTalonFX(RollerConfig config, PhoenixContext phoenix) {
    units = MechanismUnits.rotary(config.motors().gearbox());
    motors =
        new TalonFXMotorGroup(
            config.motors(),
            TalonFXConfigFactory.velocity(config.motors(), units, config.gains()),
            phoenix);
  }

  @Override
  public void updateInputs(RollerIOInputs inputs) {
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
