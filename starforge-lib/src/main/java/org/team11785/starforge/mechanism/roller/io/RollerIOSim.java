package org.team11785.starforge.mechanism.roller.io;

import org.team11785.starforge.mechanism.config.MechanismUnits;
import org.team11785.starforge.mechanism.config.SoftLimits;
import org.team11785.starforge.mechanism.roller.RollerConfig;
import org.team11785.starforge.mechanism.sim.NeutralControl;
import org.team11785.starforge.mechanism.sim.RollerPlant;
import org.team11785.starforge.mechanism.sim.SimEnvironment;
import org.team11785.starforge.mechanism.sim.SimMotorDriver;
import org.team11785.starforge.mechanism.sim.VelocityControl;
import org.team11785.starforge.mechanism.sim.VoltageControl;

/**
 * Simulated roller: WPILib's DC motor physics. A game-piece simulation (maple-sim, or a test) tells
 * it when its sensor would see a piece.
 */
public class RollerIOSim implements RollerIO {
  private final SimMotorDriver driver;
  private final VelocityControl velocityControl;
  private final VoltageControl voltageControl = new VoltageControl();
  private final NeutralControl neutralControl = new NeutralControl();
  private boolean pieceSensorTripped = false;

  public RollerIOSim(RollerConfig config, SimEnvironment environment) {
    velocityControl = new VelocityControl(config.gains());
    driver =
        new SimMotorDriver(
            new RollerPlant(config.motors().gearbox(), config.momentOfInertiaKgMetersSquared()),
            environment,
            config.motors(),
            MechanismUnits.rotary(config.motors().gearbox()),
            SoftLimits.UNLIMITED);
  }

  public void setPieceSensorTripped(boolean tripped) {
    pieceSensorTripped = tripped;
  }

  @Override
  public void updateInputs(RollerIOInputs inputs) {
    driver.advanceOneLoop();
    inputs.connected = true;
    inputs.followerConnected = true;
    inputs.positionRadians = driver.position();
    inputs.velocityRadiansPerSecond = driver.velocity();
    inputs.appliedVolts = driver.appliedVolts();
    inputs.supplyCurrentAmps = driver.supplyCurrentAmpsPerMotor();
    inputs.statorCurrentAmps = driver.statorCurrentAmpsPerMotor();
    inputs.followerStatorCurrentAmps = driver.followerStatorCurrentAmps();
    inputs.pieceSensorTripped = pieceSensorTripped;
  }

  @Override
  public void runVoltage(double volts) {
    voltageControl.setVolts(volts);
    driver.use(voltageControl);
  }

  @Override
  public void runVelocity(double radiansPerSecond) {
    velocityControl.setTargetVelocity(radiansPerSecond);
    driver.use(velocityControl);
  }

  @Override
  public void stop() {
    driver.use(neutralControl);
  }
}
