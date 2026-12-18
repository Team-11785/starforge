package org.team11785.starforge.mechanism.pivot.io;

import org.team11785.starforge.mechanism.config.Gearbox;
import org.team11785.starforge.mechanism.config.LiveGains;
import org.team11785.starforge.mechanism.config.MechanismGains;
import org.team11785.starforge.mechanism.config.MotionConstraints;
import org.team11785.starforge.mechanism.config.MotorGroupConfig;
import org.team11785.starforge.mechanism.model.CosineGravity;
import org.team11785.starforge.mechanism.model.MechanismFeedforward;
import org.team11785.starforge.mechanism.pivot.PivotConfig;
import org.team11785.starforge.mechanism.sim.ArmFrameMotion;
import org.team11785.starforge.mechanism.sim.ArmGravityLoad;
import org.team11785.starforge.mechanism.sim.ArmPlant;
import org.team11785.starforge.mechanism.sim.MountMotion;
import org.team11785.starforge.mechanism.sim.PlantMismatch;
import org.team11785.starforge.mechanism.sim.PlantTruth;
import org.team11785.starforge.mechanism.sim.ProfiledPositionControl;
import org.team11785.starforge.mechanism.sim.SetpointProfile;
import org.team11785.starforge.mechanism.sim.SetpointProfiles;
import org.team11785.starforge.mechanism.sim.SimControl;
import org.team11785.starforge.mechanism.sim.SimEnvironment;
import org.team11785.starforge.mechanism.sim.SimHardLimits;
import org.team11785.starforge.mechanism.sim.SimMotorDriver;
import org.team11785.starforge.mechanism.sim.SimOutputs;
import org.team11785.starforge.mechanism.sim.SimPlantOptions;
import org.team11785.starforge.mechanism.sim.StationaryMount;
import org.team11785.starforge.mechanism.sim.VoltageControl;
import org.team11785.starforge.sensor.MechanismTruth;

/**
 * Simulated pivot: a DC motor arm plant with gravity against world horizontal, driven by the
 * Talon's Motion Magic math. Mounted on a simulated carriage or arm ({@link MountMotion}), it feels
 * that mount's tilt and acceleration. A rotor sensor reads the configured starting angle at boot
 * wherever the arm really is; a CANcoder reads the true angle.
 */
public class PivotIOSim implements PivotIO {
  private final ArmPlant plant;
  private final SimMotorDriver driver;
  private final LiveGains gains;
  private final SetpointProfile profile;
  private final ProfiledPositionControl positionControl;
  private final SimControl closedLoop;
  private final VoltageControl voltageControl = new VoltageControl();
  private final MechanismTruth truth;
  private final MountMotion armFrame;

  public PivotIOSim(PivotConfig config, SimEnvironment environment) {
    this(config, environment, SimPlantOptions.IDEAL, new StationaryMount());
  }

  public PivotIOSim(
      PivotConfig config, SimEnvironment environment, SimPlantOptions options, MountMotion mount) {
    MotorGroupConfig motors = config.motors();
    gains = new LiveGains(config.gains());
    profile = SetpointProfiles.matching(config.motion(), gains, environment.battery().volts());
    positionControl =
        new ProfiledPositionControl(
            profile, gains, new MechanismFeedforward(gains, new CosineGravity()));
    plant = createPlant(config, options, mount);
    closedLoop =
        SimOutputs.forOutput(
            motors.output(), positionControl, plant, motors.gearbox().motorCount());
    driver =
        new SimMotorDriver(
            plant,
            environment,
            motors,
            config.travel(),
            new SimHardLimits(config.hardwareLimits(), config.travel(), options.limitSwitches()));
    truth = new PlantTruth(plant);
    driver.resetPosition(bootReading(config, plant));
    armFrame = new ArmFrameMotion(plant, mount);
  }

  /** The frame at the end of this arm, for a simulated wrist mounted on it. */
  public MountMotion armFrame() {
    return armFrame;
  }

  /** Where the mechanism really is, for sim sensors (absolute encoders, switches, distance). */
  public MechanismTruth truth() {
    return truth;
  }

  @Override
  public void updateInputs(PivotIOInputs inputs) {
    driver.advanceOneLoop();
    inputs.connected = true;
    inputs.followerConnected = true;
    inputs.positionRadians = driver.position();
    inputs.velocityRadiansPerSecond = driver.velocity();
    inputs.appliedVolts = driver.appliedVolts();
    inputs.supplyCurrentAmps = driver.supplyCurrentAmpsPerMotor();
    inputs.statorCurrentAmps = driver.statorCurrentAmpsPerMotor();
    inputs.followerStatorCurrentAmps = driver.followerStatorCurrentAmps();
    inputs.forwardLimit = driver.forwardLimitAsserted();
    inputs.reverseLimit = driver.reverseLimitAsserted();
  }

  @Override
  public void runVoltage(double volts) {
    driver.setSoftLimitsEnabled(true);
    voltageControl.setVolts(volts);
    driver.use(voltageControl);
  }

  @Override
  public void runHomingVoltage(double volts) {
    runVoltage(volts);
    driver.setSoftLimitsEnabled(false);
  }

  @Override
  public void runToAngle(double angleRadians) {
    driver.setSoftLimitsEnabled(true);
    positionControl.setGoal(angleRadians);
    driver.use(closedLoop);
  }

  @Override
  public void stop() {
    driver.setSoftLimitsEnabled(true);
    driver.stop();
  }

  @Override
  public void resetAngle(double angleRadians) {
    driver.resetPosition(angleRadians);
  }

  @Override
  public void useMotion(MotionConstraints constraints) {
    profile.useConstraints(constraints);
  }

  @Override
  public void useGains(MechanismGains newGains) {
    gains.use(newGains);
  }

  private static ArmPlant createPlant(
      PivotConfig config, SimPlantOptions options, MountMotion mount) {
    PlantMismatch mismatch = options.mismatch();
    Gearbox gearbox = mismatch.applyTo(config.motors().gearbox());
    return new ArmPlant(
        gearbox,
        mismatch.scaleInertia(config.momentOfInertiaKgMetersSquared()),
        new ArmGravityLoad(
            mismatch.scaleInertia(config.massKg()), config.centerOfMassRadiusMeters(), mount),
        config.travel(),
        options.friction(),
        config.startingAngleRadians() + options.bootPositionOffset());
  }

  private static double bootReading(PivotConfig config, ArmPlant plant) {
    return config.encoder().type().readsAbsoluteAngle()
        ? plant.position()
        : config.startingAngleRadians();
  }
}
