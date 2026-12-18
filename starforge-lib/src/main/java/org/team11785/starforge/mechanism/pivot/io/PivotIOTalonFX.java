package org.team11785.starforge.mechanism.pivot.io;

import com.ctre.phoenix6.signals.GravityTypeValue;
import org.team11785.starforge.hardware.phoenix.PhoenixContext;
import org.team11785.starforge.hardware.phoenix.TalonFXConfigFactory;
import org.team11785.starforge.hardware.phoenix.TalonFXMotorGroup;
import org.team11785.starforge.mechanism.config.MechanismUnits;
import org.team11785.starforge.mechanism.pivot.PivotConfig;

/**
 * Talon FX pivot using the rotor sensor, seeded with the starting angle at boot. Arm_Cosine gravity
 * works because 0 rotations is horizontal.
 */
public class PivotIOTalonFX implements PivotIO {
  private final MechanismUnits units;
  private final TalonFXMotorGroup motors;

  public PivotIOTalonFX(PivotConfig config, PhoenixContext phoenix) {
    units = MechanismUnits.rotary(config.motors().gearbox());
    motors =
        new TalonFXMotorGroup(
            config.motors(),
            TalonFXConfigFactory.profiledPosition(
                config.motors(),
                units,
                config.gains(),
                GravityTypeValue.Arm_Cosine,
                config.motion(),
                config.travel()),
            config.motion().shape(),
            phoenix);
    resetAngle(config.startingAngleRadians());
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
  public void stop() {
    motors.stop();
  }

  @Override
  public void resetAngle(double angleRadians) {
    motors.resetPosition(units.toMechanismRotations(angleRadians));
  }
}
