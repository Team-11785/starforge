package org.team11785.starforge.mechanism.roller.io;

import com.ctre.phoenix6.signals.GravityTypeValue;
import org.team11785.starforge.hardware.phoenix.PhoenixContext;
import org.team11785.starforge.hardware.phoenix.TalonFXConfigFactory;
import org.team11785.starforge.hardware.phoenix.TalonFXLiveConfig;
import org.team11785.starforge.hardware.phoenix.TalonFXMotorGroup;
import org.team11785.starforge.mechanism.config.MechanismGains;
import org.team11785.starforge.mechanism.config.MechanismUnits;
import org.team11785.starforge.mechanism.roller.RollerConfig;

/**
 * Talon FX roller with an optional piece sensor (CANrange, beam break, or a robot-side LaserCAN).
 * Without one, pair the roller with a current detector.
 */
public class RollerIOTalonFX implements RollerIO {
  private static final int ONLY_SLOT = 0;

  private final MechanismUnits units;
  private final TalonFXMotorGroup motors;
  private final TalonFXLiveConfig liveConfig;
  private final PieceSensorIO pieceSensor;
  private final PieceSensorIOInputs pieceInputs = new PieceSensorIOInputs();

  public RollerIOTalonFX(RollerConfig config, PhoenixContext phoenix) {
    this(config, phoenix, new PieceSensorIONone());
  }

  public RollerIOTalonFX(RollerConfig config, PhoenixContext phoenix, PieceSensorIO pieceSensor) {
    units = MechanismUnits.rotary(config.motors().gearbox());
    motors =
        new TalonFXMotorGroup(
            config.motors(),
            TalonFXConfigFactory.velocity(config.motors(), units, config.gains()),
            phoenix);
    liveConfig =
        new TalonFXLiveConfig(motors.configurator(), units, GravityTypeValue.Elevator_Static);
    this.pieceSensor = pieceSensor;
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
    pieceSensor.updateInputs(pieceInputs);
    inputs.pieceSensorTripped = pieceInputs.tripped;
    inputs.pieceSensorConnected = pieceInputs.connected;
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
