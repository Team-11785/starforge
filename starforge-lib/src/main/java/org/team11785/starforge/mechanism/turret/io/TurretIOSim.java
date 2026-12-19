package org.team11785.starforge.mechanism.turret.io;

import org.team11785.starforge.mechanism.config.LiveGains;
import org.team11785.starforge.mechanism.config.MechanismGains;
import org.team11785.starforge.mechanism.config.MotionConstraints;
import org.team11785.starforge.mechanism.config.MotorGroupConfig;
import org.team11785.starforge.mechanism.model.MechanismFeedforward;
import org.team11785.starforge.mechanism.model.NoGravity;
import org.team11785.starforge.mechanism.sim.PlantMismatch;
import org.team11785.starforge.mechanism.sim.PlantTruth;
import org.team11785.starforge.mechanism.sim.ProfiledPositionControl;
import org.team11785.starforge.mechanism.sim.SetpointProfile;
import org.team11785.starforge.mechanism.sim.SetpointProfiles;
import org.team11785.starforge.mechanism.sim.SimControl;
import org.team11785.starforge.mechanism.sim.SimEnvironment;
import org.team11785.starforge.mechanism.sim.SimMotorDriver;
import org.team11785.starforge.mechanism.sim.SimOutputs;
import org.team11785.starforge.mechanism.sim.SimPlantOptions;
import org.team11785.starforge.mechanism.sim.TrackingPositionControl;
import org.team11785.starforge.mechanism.sim.TurretPlant;
import org.team11785.starforge.mechanism.sim.VoltageControl;
import org.team11785.starforge.mechanism.turret.TurretConfig;
import org.team11785.starforge.sensor.MechanismTruth;

/**
 * Simulated turret: a DC motor plant with no gravity, stopped at the cable-wrap ends, driven by the
 * Talon's Motion Magic math for moves and its position-plus-velocity loop for tracking. The rotor
 * sensor reads the configured starting angle at boot.
 */
public class TurretIOSim implements TurretIO {
  private final TurretPlant plant;
  private final SimMotorDriver driver;
  private final LiveGains gains;
  private final SetpointProfile profile;
  private final ProfiledPositionControl positionControl;
  private final TrackingPositionControl trackingControl;
  private final SimControl profiledLoop;
  private final SimControl trackingLoop;
  private final VoltageControl voltageControl = new VoltageControl();
  private final MechanismTruth truth;

  public TurretIOSim(TurretConfig config, SimEnvironment environment) {
    this(config, environment, SimPlantOptions.IDEAL);
  }

  public TurretIOSim(TurretConfig config, SimEnvironment environment, SimPlantOptions options) {
    MotorGroupConfig motors = config.motors();
    gains = new LiveGains(config.gains());
    MechanismFeedforward feedforward = new MechanismFeedforward(gains, new NoGravity());
    profile = SetpointProfiles.matching(config.motion(), gains, environment.battery().volts());
    positionControl = new ProfiledPositionControl(profile, gains, feedforward);
    trackingControl = new TrackingPositionControl(gains, feedforward);
    plant = createPlant(config, options);
    int motorCount = motors.gearbox().motorCount();
    profiledLoop = SimOutputs.forOutput(motors.output(), positionControl, plant, motorCount);
    trackingLoop = SimOutputs.forOutput(motors.output(), trackingControl, plant, motorCount);
    driver = new SimMotorDriver(plant, environment, motors, config.cableWrap());
    truth = new PlantTruth(plant);
    driver.resetPosition(config.startingAngleRadians());
  }

  /** Where the turret really is, for simulated absolute encoders. */
  public MechanismTruth truth() {
    return truth;
  }

  @Override
  public void updateInputs(TurretIOInputs inputs) {
    driver.advanceOneLoop();
    inputs.connected = true;
    inputs.followerConnected = true;
    inputs.positionRadians = driver.position();
    inputs.velocityRadiansPerSecond = driver.velocity();
    inputs.appliedVolts = driver.appliedVolts();
    inputs.supplyCurrentAmps = driver.supplyCurrentAmpsPerMotor();
    inputs.statorCurrentAmps = driver.statorCurrentAmpsPerMotor();
    inputs.followerStatorCurrentAmps = driver.followerStatorCurrentAmps();
  }

  @Override
  public void runVoltage(double volts) {
    voltageControl.setVolts(volts);
    driver.use(voltageControl);
  }

  @Override
  public void runToAngle(double angleRadians) {
    positionControl.setGoal(angleRadians);
    driver.use(profiledLoop);
  }

  @Override
  public void trackAngle(double angleRadians, double velocityRadiansPerSecond) {
    trackingControl.setTarget(angleRadians, velocityRadiansPerSecond);
    driver.use(trackingLoop);
  }

  @Override
  public void stop() {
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

  private static TurretPlant createPlant(TurretConfig config, SimPlantOptions options) {
    PlantMismatch mismatch = options.mismatch();
    return new TurretPlant(
        mismatch.applyTo(config.motors().gearbox()),
        mismatch.scaleInertia(config.momentOfInertiaKgMetersSquared()),
        config.cableWrap(),
        options.friction(),
        config.startingAngleRadians() + options.bootPositionOffset());
  }
}
