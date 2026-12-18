package org.team11785.starforge.mechanism.elevator.io;

import org.team11785.starforge.mechanism.config.Gearbox;
import org.team11785.starforge.mechanism.config.MechanismUnits;
import org.team11785.starforge.mechanism.elevator.ElevatorConfig;
import org.team11785.starforge.mechanism.model.ConstantGravity;
import org.team11785.starforge.mechanism.model.MechanismFeedforward;
import org.team11785.starforge.mechanism.sim.ElevatorPlant;
import org.team11785.starforge.mechanism.sim.NeutralControl;
import org.team11785.starforge.mechanism.sim.ProfiledPositionControl;
import org.team11785.starforge.mechanism.sim.SetpointProfiles;
import org.team11785.starforge.mechanism.sim.SimEnvironment;
import org.team11785.starforge.mechanism.sim.SimMotorDriver;
import org.team11785.starforge.mechanism.sim.VoltageControl;

/** Simulated elevator: WPILib's ElevatorSim driven by the same Motion Magic math as the Talon. */
public class ElevatorIOSim implements ElevatorIO {
  private final SimMotorDriver driver;
  private final ProfiledPositionControl positionControl;
  private final VoltageControl voltageControl = new VoltageControl();
  private final NeutralControl neutralControl = new NeutralControl();

  public ElevatorIOSim(ElevatorConfig config, SimEnvironment environment) {
    Gearbox gearbox = config.motors().gearbox();
    positionControl =
        new ProfiledPositionControl(
            SetpointProfiles.matching(
                config.motion(), config.gains(), environment.battery().volts()),
            config.gains(),
            new MechanismFeedforward(config.gains(), new ConstantGravity()));
    driver =
        new SimMotorDriver(
            new ElevatorPlant(
                gearbox,
                config.drumRadiusMeters(),
                config.movingMassKg(),
                config.mastAngleRadians(),
                config.travel()),
            environment,
            config.motors(),
            MechanismUnits.linear(gearbox, config.drumRadiusMeters()),
            config.travel());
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
  }

  @Override
  public void runVoltage(double volts) {
    voltageControl.setVolts(volts);
    driver.use(voltageControl);
  }

  @Override
  public void runToHeight(double heightMeters) {
    positionControl.setGoal(heightMeters);
    driver.use(positionControl);
  }

  @Override
  public void stop() {
    driver.use(neutralControl);
  }

  @Override
  public void resetHeight(double heightMeters) {
    driver.resetPosition(heightMeters);
  }
}
