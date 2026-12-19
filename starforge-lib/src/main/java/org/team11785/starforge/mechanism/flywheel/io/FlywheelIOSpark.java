package org.team11785.starforge.mechanism.flywheel.io;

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
import org.team11785.starforge.mechanism.flywheel.FlywheelConfig;

/**
 * SPARK MAX or SPARK Flex flywheel using the Spark's velocity control with its own kS and kV, in
 * output radians per second. There is no torque-current mode: {@code ControlOutput} is ignored and
 * the gains are always volts.
 */
public class FlywheelIOSpark implements FlywheelIO {
  private static final int ONLY_SLOT = 0;

  private final SparkMotorGroup motors;
  private final SparkLiveConfig liveConfig;

  public FlywheelIOSpark(FlywheelConfig config, SparkHardware hardware, SparkSettings settings) {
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
  }

  @Override
  public void updateInputs(FlywheelIOInputs inputs) {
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
