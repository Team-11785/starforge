package org.team11785.starforge.mechanism.roller.io;

import org.team11785.starforge.mechanism.config.LiveGains;
import org.team11785.starforge.mechanism.config.MechanismGains;
import org.team11785.starforge.mechanism.config.MotorGroupConfig;
import org.team11785.starforge.mechanism.config.SoftLimits;
import org.team11785.starforge.mechanism.roller.RollerConfig;
import org.team11785.starforge.mechanism.sim.PlantMismatch;
import org.team11785.starforge.mechanism.sim.SimControl;
import org.team11785.starforge.mechanism.sim.SimEnvironment;
import org.team11785.starforge.mechanism.sim.SimMotorDriver;
import org.team11785.starforge.mechanism.sim.SimOutputs;
import org.team11785.starforge.mechanism.sim.SimPlantOptions;
import org.team11785.starforge.mechanism.sim.SpinningPlant;
import org.team11785.starforge.mechanism.sim.VelocityControl;
import org.team11785.starforge.mechanism.sim.VoltageControl;
import org.team11785.starforge.simulation.gamepiece.HeldPieceSensor;

/**
 * Simulated roller: a DC motor plant. A game-piece simulation (maple-sim, or a test) sets its
 * simulated piece sensor.
 */
public class RollerIOSim implements RollerIO {
  private final SimMotorDriver driver;
  private final LiveGains gains;
  private final SimControl velocityLoop;
  private final VelocityControl velocityControl;
  private final VoltageControl voltageControl = new VoltageControl();
  private final PieceSensorIOSim pieceSensor;
  private final PieceSensorIOInputs pieceInputs = new PieceSensorIOInputs();

  public RollerIOSim(RollerConfig config, SimEnvironment environment) {
    this(config, environment, SimPlantOptions.IDEAL, new PieceSensorIOSim());
  }

  public RollerIOSim(
      RollerConfig config,
      SimEnvironment environment,
      SimPlantOptions options,
      PieceSensorIOSim pieceSensor) {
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
    this.pieceSensor = pieceSensor;
  }

  /**
   * A simulated roller whose piece sensor reads the game-piece simulation directly (a {@code
   * PieceHolder}, or a {@code SimDistancePieceSight} over a simulated distance), so nothing has to
   * copy the state across each loop.
   */
  public RollerIOSim(
      RollerConfig config,
      SimEnvironment environment,
      SimPlantOptions options,
      HeldPieceSensor pieceSource) {
    this(config, environment, options, new PieceSensorIOSim(pieceSource));
  }

  /** Sets the sensor of a roller built without a piece source; ignored when it has one. */
  public void setPieceSensorTripped(boolean tripped) {
    pieceSensor.setTripped(tripped);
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
    pieceSensor.updateInputs(pieceInputs);
    inputs.pieceSensorTripped = pieceInputs.tripped;
    inputs.pieceSensorConnected = pieceInputs.connected;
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
