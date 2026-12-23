package org.team11785.starforge.mechanism.elevator.io;

import org.team11785.starforge.hardware.phoenix.HardLimitState;
import org.team11785.starforge.hardware.rev.SparkBaseConfigTarget;
import org.team11785.starforge.hardware.rev.SparkConfigFactory;
import org.team11785.starforge.hardware.rev.SparkDevices;
import org.team11785.starforge.hardware.rev.SparkFeedbackSensor;
import org.team11785.starforge.hardware.rev.SparkFeedforwardPlacement;
import org.team11785.starforge.hardware.rev.SparkGravityType;
import org.team11785.starforge.hardware.rev.SparkGroupSpec;
import org.team11785.starforge.hardware.rev.SparkHardware;
import org.team11785.starforge.hardware.rev.SparkLiveConfig;
import org.team11785.starforge.hardware.rev.SparkMotorGroup;
import org.team11785.starforge.hardware.rev.SparkPositionControl;
import org.team11785.starforge.hardware.rev.SparkPositionControls;
import org.team11785.starforge.hardware.rev.SparkSettings;
import org.team11785.starforge.hardware.rev.SparkUnits;
import org.team11785.starforge.mechanism.config.LiveGains;
import org.team11785.starforge.mechanism.config.MechanismGains;
import org.team11785.starforge.mechanism.config.MechanismUnits;
import org.team11785.starforge.mechanism.config.MotionConstraints;
import org.team11785.starforge.mechanism.elevator.ElevatorConfig;
import org.team11785.starforge.mechanism.elevator.ElevatorStages;

/**
 * SPARK MAX or SPARK Flex elevator. The encoder conversion factor makes the Spark count meters, so
 * setpoints, soft limits and kS/kV/kA/kG are in meters as configured. A trapezoid profile runs as
 * MAXMotion with each stage in its own gain slot, re-sent when the carriage changes stage; an
 * exponential profile (no Spark equivalent) runs on the Systemcore with the staged model
 * feedforward as the arbitrary feedforward. Jerk and the supply current limits have no Spark
 * equivalent.
 */
public class ElevatorIOSpark implements ElevatorIO {
  private final ElevatorStages stages;
  private final SparkMotorGroup motors;
  private final SparkLiveConfig liveConfig;
  private final SparkPositionControl control;
  private final HardLimitState hardLimits;
  private final LiveGains gains;

  public ElevatorIOSpark(ElevatorConfig config, SparkHardware hardware, SparkSettings settings) {
    SparkUnits units =
        new SparkUnits(
            MechanismUnits.linear(config.motors().gearbox(), config.drumRadiusMeters()),
            settings.nominalVolts());
    SparkFeedforwardPlacement placement =
        SparkFeedforwardPlacement.forShape(config.motion().shape());
    stages = config.stages();
    gains = new LiveGains(config.gains());
    SparkBaseConfigTarget target =
        new SparkBaseConfigTarget(SparkDevices.newConfig(hardware.controller()));
    configure(target, config, hardware, units, settings, placement);
    motors = new SparkMotorGroup(groupSpec(config, hardware), target.config(), settings);
    hardLimits = motors.hardLimitState(config.hardwareLimits());
    liveConfig =
        new SparkLiveConfig(
            motors, hardware.controller(), units, SparkGravityType.CONSTANT, placement);
    control =
        SparkPositionControls.forMotion(
            config.motion(), motors, gains, stages.feedforward(gains), settings);
    resetHeight(config.travel().minimum());
  }

  @Override
  public void updateInputs(ElevatorIOInputs inputs) {
    motors.sample();
    inputs.connected = motors.leaderConnected();
    inputs.followerConnected = motors.followerConnected();
    inputs.positionMeters = motors.position();
    inputs.velocityMetersPerSecond = motors.velocity();
    inputs.appliedVolts = motors.appliedVolts();
    inputs.supplyCurrentAmps = motors.supplyCurrentAmps();
    inputs.statorCurrentAmps = motors.statorCurrentAmps();
    inputs.followerStatorCurrentAmps = motors.followerStatorCurrentAmps();
    inputs.temperatureCelsius = motors.temperatureCelsius();
    inputs.followerTemperatureCelsius = motors.followerTemperatureCelsius();
    inputs.forwardLimit = hardLimits.forwardAsserted();
    inputs.reverseLimit = hardLimits.reverseAsserted();
    control.followLoop(inputs.positionMeters, stages.stageAt(inputs.positionMeters));
  }

  @Override
  public void runVoltage(double volts) {
    control.halt();
    motors.runVoltage(volts);
  }

  @Override
  public void runHomingVoltage(double volts) {
    control.halt();
    motors.runVoltageIgnoringSoftLimits(volts);
  }

  @Override
  public void runToHeight(double heightMeters) {
    double height = motors.position();
    control.moveTo(heightMeters, height, motors.velocity(), stages.stageAt(height));
  }

  @Override
  public void stop() {
    control.halt();
    motors.stop();
  }

  @Override
  public void resetHeight(double heightMeters) {
    motors.resetPosition(heightMeters);
  }

  @Override
  public void useMotion(MotionConstraints constraints) {
    liveConfig.useMotion(constraints, stages.count());
    control.useMotion(constraints);
  }

  @Override
  public void useGains(MechanismGains newGains) {
    gains.use(newGains);
    for (int slot = 0; slot < stages.count(); slot++) {
      liveConfig.useGains(slot, stages.gainsFor(slot, newGains));
    }
  }

  private static void configure(
      SparkBaseConfigTarget target,
      ElevatorConfig config,
      SparkHardware hardware,
      SparkUnits units,
      SparkSettings settings,
      SparkFeedforwardPlacement placement) {
    SparkConfigFactory.base(target, config.motors(), hardware.motor(), units, settings);
    MechanismGains[] slotGains = config.stages().slotGains(config.gains());
    SparkConfigFactory.slots(target, units, slotGains, SparkGravityType.CONSTANT, placement);
    SparkConfigFactory.maxMotion(target, config.motion(), slotGains.length);
    SparkConfigFactory.softLimits(target, config.travel());
    SparkConfigFactory.hardwareLimits(target, config.hardwareLimits());
  }

  private static SparkGroupSpec groupSpec(ElevatorConfig config, SparkHardware hardware) {
    return new SparkGroupSpec(
        config.name(),
        config.motors(),
        hardware,
        SparkFeedbackSensor.MOTOR_ENCODER,
        config.travel());
  }
}
