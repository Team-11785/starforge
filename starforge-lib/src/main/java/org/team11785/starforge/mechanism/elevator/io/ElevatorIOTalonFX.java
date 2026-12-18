package org.team11785.starforge.mechanism.elevator.io;

import com.ctre.phoenix6.signals.GravityTypeValue;
import org.team11785.starforge.hardware.phoenix.PhoenixContext;
import org.team11785.starforge.hardware.phoenix.TalonFXConfigFactory;
import org.team11785.starforge.hardware.phoenix.TalonFXMotorGroup;
import org.team11785.starforge.mechanism.config.MechanismUnits;
import org.team11785.starforge.mechanism.elevator.ElevatorConfig;

/**
 * Talon FX elevator. The sensor-to-mechanism ratio makes one Talon "rotation" one meter of travel,
 * so gains and Motion Magic limits are in meters.
 */
public class ElevatorIOTalonFX implements ElevatorIO {
  private final MechanismUnits units;
  private final TalonFXMotorGroup motors;

  public ElevatorIOTalonFX(ElevatorConfig config, PhoenixContext phoenix) {
    units = MechanismUnits.linear(config.motors().gearbox(), config.drumRadiusMeters());
    motors =
        new TalonFXMotorGroup(
            config.motors(),
            TalonFXConfigFactory.profiledPosition(
                config.motors(),
                units,
                config.gains(),
                GravityTypeValue.Elevator_Static,
                config.motion(),
                config.travel()),
            config.motion().shape(),
            phoenix);
    resetHeight(config.travel().minimum());
  }

  @Override
  public void updateInputs(ElevatorIOInputs inputs) {
    inputs.connected = motors.leaderConnected();
    inputs.followerConnected = motors.followerConnected();
    inputs.positionMeters = units.toUnits(motors.positionRotations());
    inputs.velocityMetersPerSecond = units.toUnits(motors.velocityRotationsPerSecond());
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
  public void runToHeight(double heightMeters) {
    motors.runMotionMagic(units.toMechanismRotations(heightMeters));
  }

  @Override
  public void stop() {
    motors.stop();
  }

  @Override
  public void resetHeight(double heightMeters) {
    motors.resetPosition(units.toMechanismRotations(heightMeters));
  }
}
