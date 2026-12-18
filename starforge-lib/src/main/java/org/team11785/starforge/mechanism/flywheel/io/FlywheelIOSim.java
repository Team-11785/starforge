package org.team11785.starforge.mechanism.flywheel.io;

import org.team11785.starforge.mechanism.config.LiveGains;
import org.team11785.starforge.mechanism.config.MechanismGains;
import org.team11785.starforge.mechanism.config.MotorGroupConfig;
import org.team11785.starforge.mechanism.config.SoftLimits;
import org.team11785.starforge.mechanism.flywheel.FlywheelConfig;
import org.team11785.starforge.mechanism.sim.PlantMismatch;
import org.team11785.starforge.mechanism.sim.SimControl;
import org.team11785.starforge.mechanism.sim.SimEnvironment;
import org.team11785.starforge.mechanism.sim.SimMotorDriver;
import org.team11785.starforge.mechanism.sim.SimOutputs;
import org.team11785.starforge.mechanism.sim.SimPlantOptions;
import org.team11785.starforge.mechanism.sim.SpinningPlant;
import org.team11785.starforge.mechanism.sim.VelocityControl;
import org.team11785.starforge.mechanism.sim.VoltageControl;

/** Simulated flywheel: a DC motor plant driven by the Talon's velocity closed-loop math. */
public class FlywheelIOSim implements FlywheelIO {
  private final SimMotorDriver driver;
  private final LiveGains gains;
  private final SimControl velocityLoop;
  private final VelocityControl velocityControl;
  private final VoltageControl voltageControl = new VoltageControl();

  public FlywheelIOSim(FlywheelConfig config, SimEnvironment environment) {
    this(config, environment, SimPlantOptions.IDEAL);
  }

  public FlywheelIOSim(FlywheelConfig config, SimEnvironment environment, SimPlantOptions options) {
    MotorGroupConfig motors = config.motors();
    PlantMismatch mismatch = options.mismatch();
    SpinningPlant plant =
        new SpinningPlant(
            mismatch.applyTo(motors.gearbox()),
            mismatch.scaleInertia(config.momentOfInertiaKgMetersSquared()),
            options.friction());
    gains = new LiveGains(config.gains());
    velocityControl = new VelocityControl(gains);
    velocityLoop =
        SimOutputs.forOutput(
            motors.output(), velocityControl, plant, motors.gearbox().motorCount());
    driver = new SimMotorDriver(plant, environment, motors, SoftLimits.UNLIMITED);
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
    driver.use(velocityLoop);
  }

  @Override
  public void stop() {
    driver.stop();
  }

  @Override
  public void useGains(MechanismGains newGains) {
    gains.use(newGains);
  }
}
