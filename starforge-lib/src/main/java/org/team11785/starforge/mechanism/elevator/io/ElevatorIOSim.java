package org.team11785.starforge.mechanism.elevator.io;

import org.team11785.starforge.mechanism.config.Gearbox;
import org.team11785.starforge.mechanism.config.LiveGains;
import org.team11785.starforge.mechanism.config.MechanismGains;
import org.team11785.starforge.mechanism.config.MotionConstraints;
import org.team11785.starforge.mechanism.config.MotorGroupConfig;
import org.team11785.starforge.mechanism.elevator.ElevatorConfig;
import org.team11785.starforge.mechanism.sim.CarriageMotion;
import org.team11785.starforge.mechanism.sim.ElevatorPlant;
import org.team11785.starforge.mechanism.sim.MountMotion;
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
import org.team11785.starforge.mechanism.sim.VoltageControl;
import org.team11785.starforge.sensor.MechanismTruth;

/**
 * Simulated elevator: a DC motor plant with staged mass, gravity along the mast and optional
 * friction, driven by the same Motion Magic math as the Talon.
 */
public class ElevatorIOSim implements ElevatorIO {
  private final ElevatorPlant plant;
  private final SimMotorDriver driver;
  private final LiveGains gains;
  private final SetpointProfile profile;
  private final ProfiledPositionControl positionControl;
  private final SimControl closedLoop;
  private final VoltageControl voltageControl = new VoltageControl();
  private final MechanismTruth truth;
  private final MountMotion carriageMotion;

  public ElevatorIOSim(ElevatorConfig config, SimEnvironment environment) {
    this(config, environment, SimPlantOptions.IDEAL);
  }

  public ElevatorIOSim(ElevatorConfig config, SimEnvironment environment, SimPlantOptions options) {
    MotorGroupConfig motors = config.motors();
    gains = new LiveGains(config.gains());
    profile = SetpointProfiles.matching(config.motion(), gains, environment.battery().volts());
    positionControl =
        new ProfiledPositionControl(profile, gains, config.stages().feedforward(gains));
    plant = createPlant(config, options);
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
    driver.resetPosition(config.travel().minimum());
    carriageMotion = new CarriageMotion(plant, config.mastAngleRadians());
  }

  /** How the carriage moves, for a simulated pivot riding on it. */
  public MountMotion carriageMotion() {
    return carriageMotion;
  }

  /** Where the mechanism really is, for sim sensors (absolute encoders, switches, distance). */
  public MechanismTruth truth() {
    return truth;
  }

  @Override
  public void updateInputs(ElevatorIOInputs inputs) {
    driver.advanceOneLoop();
    inputs.connected = true;
    inputs.followerConnected = true;
    inputs.positionMeters = driver.position();
    inputs.velocityMetersPerSecond = driver.velocity();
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
  public void runToHeight(double heightMeters) {
    driver.setSoftLimitsEnabled(true);
    positionControl.setGoal(heightMeters);
    driver.use(closedLoop);
  }

  @Override
  public void stop() {
    driver.setSoftLimitsEnabled(true);
    driver.stop();
  }

  @Override
  public void resetHeight(double heightMeters) {
    driver.resetPosition(heightMeters);
  }

  @Override
  public void useMotion(MotionConstraints constraints) {
    profile.useConstraints(constraints);
  }

  @Override
  public void useGains(MechanismGains newGains) {
    gains.use(newGains);
  }

  private static ElevatorPlant createPlant(ElevatorConfig config, SimPlantOptions options) {
    Gearbox gearbox = options.mismatch().applyTo(config.motors().gearbox());
    return new ElevatorPlant(
        gearbox,
        config.drumRadiusMeters(),
        new StagedMass(config.stages(), options.mismatch()),
        config.mastAngleRadians(),
        config.travel(),
        options.friction(),
        config.travel().minimum() + options.bootPositionOffset());
  }
}
