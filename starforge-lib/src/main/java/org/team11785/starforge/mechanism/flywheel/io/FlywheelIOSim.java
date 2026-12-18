package org.team11785.starforge.mechanism.flywheel.io;

import org.team11785.starforge.mechanism.config.MechanismUnits;
import org.team11785.starforge.mechanism.config.SoftLimits;
import org.team11785.starforge.mechanism.flywheel.FlywheelConfig;
import org.team11785.starforge.mechanism.sim.FlywheelPlant;
import org.team11785.starforge.mechanism.sim.NeutralControl;
import org.team11785.starforge.mechanism.sim.SimEnvironment;
import org.team11785.starforge.mechanism.sim.SimMotorDriver;
import org.team11785.starforge.mechanism.sim.VelocityControl;
import org.team11785.starforge.mechanism.sim.VoltageControl;

/** Simulated flywheel: WPILib's flywheel physics driven by the Talon's VelocityVoltage math. */
public class FlywheelIOSim implements FlywheelIO {
  private final SimMotorDriver driver;
  private final VelocityControl velocityControl;
  private final VoltageControl voltageControl = new VoltageControl();
  private final NeutralControl neutralControl = new NeutralControl();

  public FlywheelIOSim(FlywheelConfig config, SimEnvironment environment) {
    velocityControl = new VelocityControl(config.gains());
    driver =
        new SimMotorDriver(
            new FlywheelPlant(config.motors().gearbox(), config.momentOfInertiaKgMetersSquared()),
            environment,
            config.motors(),
            MechanismUnits.rotary(config.motors().gearbox()),
            SoftLimits.UNLIMITED);
  }

  @Override
  public void updateInputs(FlywheelIOInputs inputs) {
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
  public void runVelocity(double radiansPerSecond) {
    velocityControl.setTargetVelocity(radiansPerSecond);
    driver.use(velocityControl);
  }

  @Override
  public void stop() {
    driver.use(neutralControl);
  }
}
