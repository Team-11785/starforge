package org.team11785.starforge.mechanism.pivot.io;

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
import org.team11785.starforge.mechanism.model.CosineGravity;
import org.team11785.starforge.mechanism.model.MechanismFeedforward;
import org.team11785.starforge.mechanism.pivot.PivotConfig;

/**
 * SPARK MAX or SPARK Flex pivot, in radians with 0 horizontal. On the motor encoder it is seeded
 * with the starting angle at boot; with {@code PivotEncoder.sparkAbsolute} the Spark closes its
 * loop on a through-bore on its data port, which reads (-π, π]. Gravity is the Spark's kCos with a
 * radians-to-rotations ratio. A trapezoid runs as MAXMotion; an exponential profile runs on the
 * Systemcore with the cosine model feedforward as the arbitrary feedforward.
 */
public class PivotIOSpark implements PivotIO {
  private static final int ONLY_SLOT = 0;
  private static final int SLOT_COUNT = 1;

  private final SparkMotorGroup motors;
  private final SparkLiveConfig liveConfig;
  private final SparkPositionControl control;
  private final HardLimitState hardLimits;
  private final LiveGains gains;

  public PivotIOSpark(PivotConfig config, SparkHardware hardware, SparkSettings settings) {
    SparkUnits units =
        new SparkUnits(MechanismUnits.rotary(config.motors().gearbox()), settings.nominalVolts());
    SparkFeedforwardPlacement placement =
        SparkFeedforwardPlacement.forShape(config.motion().shape());
    gains = new LiveGains(config.gains());
    SparkBaseConfigTarget target =
        new SparkBaseConfigTarget(SparkDevices.newConfig(hardware.controller()));
    SparkFeedbackSensor feedback = configure(target, config, hardware, units, settings, placement);
    motors =
        new SparkMotorGroup(
            new SparkGroupSpec(config.name(), config.motors(), hardware, feedback, config.travel()),
            target.config(),
            settings);
    hardLimits = motors.hardLimitState(config.hardwareLimits());
    liveConfig =
        new SparkLiveConfig(
            motors, hardware.controller(), units, SparkGravityType.COSINE, placement);
    control =
        SparkPositionControls.forMotion(
            config.motion(),
            motors,
            gains,
            new MechanismFeedforward(gains, new CosineGravity()),
            settings);
    if (!config.encoder().type().readsAbsoluteAngle()) {
      resetAngle(config.startingAngleRadians());
    }
  }

  @Override
  public void updateInputs(PivotIOInputs inputs) {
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
    inputs.forwardLimit = hardLimits.forwardAsserted();
    inputs.reverseLimit = hardLimits.reverseAsserted();
    control.followLoop(inputs.positionRadians, ONLY_SLOT);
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
  public void runToAngle(double angleRadians) {
    control.moveTo(angleRadians, motors.position(), motors.velocity(), ONLY_SLOT);
  }

  @Override
  public void stop() {
    control.halt();
    motors.stop();
  }

  @Override
  public void resetAngle(double angleRadians) {
    motors.resetPosition(angleRadians);
  }

  @Override
  public void useMotion(MotionConstraints constraints) {
    liveConfig.useMotion(constraints, SLOT_COUNT);
    control.useMotion(constraints);
  }

  @Override
  public void useGains(MechanismGains newGains) {
    gains.use(newGains);
    liveConfig.useGains(ONLY_SLOT, newGains);
  }

  private static SparkFeedbackSensor configure(
      SparkBaseConfigTarget target,
      PivotConfig config,
      SparkHardware hardware,
      SparkUnits units,
      SparkSettings settings,
      SparkFeedforwardPlacement placement) {
    SparkConfigFactory.base(target, config.motors(), hardware.motor(), units, settings);
    SparkConfigFactory.slots(
        target, units, new MechanismGains[] {config.gains()}, SparkGravityType.COSINE, placement);
    SparkConfigFactory.maxMotion(target, config.motion(), SLOT_COUNT);
    SparkConfigFactory.softLimits(target, config.travel());
    SparkConfigFactory.hardwareLimits(target, config.hardwareLimits());
    return PivotSparkFeedback.attach(target, config.encoder());
  }
}
