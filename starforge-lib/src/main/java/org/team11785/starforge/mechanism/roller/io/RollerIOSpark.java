package org.team11785.starforge.mechanism.roller.io;

import org.team11785.starforge.hardware.rev.SparkBaseConfigTarget;
import org.team11785.starforge.hardware.rev.SparkConfigFactory;
import org.team11785.starforge.hardware.rev.SparkDevices;
import org.team11785.starforge.hardware.rev.SparkFeedforwardPlacement;
import org.team11785.starforge.hardware.rev.SparkGravityType;
import org.team11785.starforge.hardware.rev.SparkGroupSpec;
import org.team11785.starforge.hardware.rev.SparkHardware;
import org.team11785.starforge.hardware.rev.SparkLiveConfig;
import org.team11785.starforge.hardware.rev.SparkMotorGroup;
import org.team11785.starforge.hardware.rev.SparkSettings;
import org.team11785.starforge.hardware.rev.SparkUnits;
import org.team11785.starforge.mechanism.config.MechanismGains;
import org.team11785.starforge.mechanism.config.MechanismUnits;
import org.team11785.starforge.mechanism.roller.RollerConfig;

/**
 * SPARK MAX or SPARK Flex roller in output radians per second, with an optional piece sensor.
 * Velocity control runs on the Spark with its own kS and kV.
 */
public class RollerIOSpark implements RollerIO {
  private static final int ONLY_SLOT = 0;

  private final SparkMotorGroup motors;
  private final SparkLiveConfig liveConfig;
  private final PieceSensorIO pieceSensor;
  private final PieceSensorIOInputs pieceInputs = new PieceSensorIOInputs();

  public RollerIOSpark(RollerConfig config, SparkHardware hardware, SparkSettings settings) {
    this(config, hardware, settings, new PieceSensorIONone());
  }

  public RollerIOSpark(
      RollerConfig config,
      SparkHardware hardware,
      SparkSettings settings,
      PieceSensorIO pieceSensor) {
    SparkUnits units =
        new SparkUnits(MechanismUnits.rotary(config.motors().gearbox()), settings.nominalVolts());
    SparkBaseConfigTarget target =
        new SparkBaseConfigTarget(SparkDevices.newConfig(hardware.controller()));
    SparkConfigFactory.base(target, config.motors(), hardware.motor(), units, settings);
    SparkConfigFactory.slots(
        target,
        units,
        new MechanismGains[] {config.gains()},
        SparkGravityType.CONSTANT,
        SparkFeedforwardPlacement.ON_SPARK);
    motors =
        new SparkMotorGroup(
            SparkGroupSpec.spinning(config.name(), config.motors(), hardware),
            target.config(),
            settings);
    liveConfig =
        new SparkLiveConfig(
            motors,
            hardware.controller(),
            units,
            SparkGravityType.CONSTANT,
            SparkFeedforwardPlacement.ON_SPARK);
    this.pieceSensor = pieceSensor;
  }

  @Override
  public void updateInputs(RollerIOInputs inputs) {
    motors.sample();
    inputs.connected = motors.leaderConnected();
    inputs.followerConnected = motors.followerConnected();
    inputs.positionRadians = motors.position();
    inputs.velocityRadiansPerSecond = motors.velocity();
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
    motors.runVelocity(radiansPerSecond);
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
