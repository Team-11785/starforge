package org.team11785.starforge.mechanism.pivot.io;

import org.team11785.starforge.mechanism.config.Gearbox;
import org.team11785.starforge.mechanism.config.MechanismUnits;
import org.team11785.starforge.mechanism.model.CosineGravity;
import org.team11785.starforge.mechanism.model.MechanismFeedforward;
import org.team11785.starforge.mechanism.pivot.PivotConfig;
import org.team11785.starforge.mechanism.sim.ArmPlant;
import org.team11785.starforge.mechanism.sim.NeutralControl;
import org.team11785.starforge.mechanism.sim.ProfiledPositionControl;
import org.team11785.starforge.mechanism.sim.SetpointProfiles;
import org.team11785.starforge.mechanism.sim.SimEnvironment;
import org.team11785.starforge.mechanism.sim.SimMotorDriver;
import org.team11785.starforge.mechanism.sim.VoltageControl;

/** Simulated pivot: WPILib's SingleJointedArmSim driven by the Talon's Motion Magic math. */
public class PivotIOSim implements PivotIO {
  private final SimMotorDriver driver;
  private final ProfiledPositionControl positionControl;
  private final VoltageControl voltageControl = new VoltageControl();
  private final NeutralControl neutralControl = new NeutralControl();

  public PivotIOSim(PivotConfig config, SimEnvironment environment) {
    Gearbox gearbox = config.motors().gearbox();
    positionControl =
        new ProfiledPositionControl(
            SetpointProfiles.matching(
                config.motion(), config.gains(), environment.battery().volts()),
            config.gains(),
            new MechanismFeedforward(config.gains(), new CosineGravity()));
    driver =
        new SimMotorDriver(
            new ArmPlant(
                gearbox,
                config.momentOfInertiaKgMetersSquared(),
                config.massKg(),
                config.centerOfMassRadiusMeters(),
                config.travel(),
                config.startingAngleRadians()),
            environment,
            config.motors(),
            MechanismUnits.rotary(gearbox),
            config.travel());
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
  }

  @Override
  public void runVoltage(double volts) {
    voltageControl.setVolts(volts);
    driver.use(voltageControl);
  }

  @Override
  public void runToAngle(double angleRadians) {
    positionControl.setGoal(angleRadians);
    driver.use(positionControl);
  }

  @Override
  public void stop() {
    driver.use(neutralControl);
  }

  @Override
  public void resetAngle(double angleRadians) {
    driver.resetPosition(angleRadians);
  }
}
