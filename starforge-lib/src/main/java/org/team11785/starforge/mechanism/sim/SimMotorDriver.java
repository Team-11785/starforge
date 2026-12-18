package org.team11785.starforge.mechanism.sim;

import org.team11785.starforge.mechanism.config.MotorGroupConfig;
import org.team11785.starforge.mechanism.config.SoftLimits;

/**
 * A simulated motor controller driving one plant: each robot loop it runs the active control mode
 * several times, applying soft limits, the stator and supply current limits and the battery
 * voltage, in the order a Talon FX would. Like a Talon, it reads an encoder that can be set
 * anywhere ({@link #resetPosition}) without moving the mechanism.
 */
public class SimMotorDriver {
  private final SimPlant plant;
  private final BatteryVoltage battery;
  private final SimStepping stepping;
  private final StatorCurrentClamp statorClamp;
  private final SupplyCurrentClamp supplyClamp;
  private final SoftLimits softLimits;
  private final int motorCount;
  private final SimControl neutralControl;
  private SimControl activeControl;
  private double appliedVolts = 0.0;
  private double sensorOffset = 0.0;
  private boolean softLimitsEnabled = true;

  public SimMotorDriver(
      SimPlant plant, SimEnvironment environment, MotorGroupConfig motors, SoftLimits softLimits) {
    this.plant = plant;
    this.battery = environment.battery();
    this.stepping = environment.stepping();
    this.softLimits = softLimits;
    motorCount = motors.gearbox().motorCount();
    statorClamp =
        new StatorCurrentClamp(plant, motors.currentLimits().statorAmpsPerMotor() * motorCount);
    supplyClamp = new SupplyCurrentClamp(plant, motors.currentLimits(), motorCount);
    neutralControl = SimOutputs.neutral(motors.brakeWhenIdle(), plant);
    activeControl = neutralControl;
  }

  /** Switches to a control mode. Re-selecting the active mode keeps its state, like retargeting. */
  public void use(SimControl control) {
    if (control != activeControl) {
      control.start(position(), plant.velocity());
      activeControl = control;
    }
  }

  /** Neutral output, braked or coasting as the motors are configured. */
  public void stop() {
    use(neutralControl);
  }

  public void advanceOneLoop() {
    double stepSeconds = stepping.stepSeconds();
    for (int step = 0; step < stepping.stepsPerLoop(); step++) {
      appliedVolts = limitedVolts(stepSeconds);
      plant.setInputVolts(appliedVolts);
      plant.step(stepSeconds);
    }
  }

  /** Sets what the encoder reads now; the mechanism does not move. */
  public void resetPosition(double position) {
    sensorOffset = position - plant.position();
    activeControl.start(position, plant.velocity());
  }

  public void setSoftLimitsEnabled(boolean enabled) {
    softLimitsEnabled = enabled;
  }

  public double position() {
    return plant.position() + sensorOffset;
  }

  public double velocity() {
    return plant.velocity();
  }

  public double appliedVolts() {
    return appliedVolts;
  }

  public double statorCurrentAmpsPerMotor() {
    return Math.abs(plant.statorCurrentAmps()) / motorCount;
  }

  public double followerStatorCurrentAmps() {
    return motorCount > 1 ? statorCurrentAmpsPerMotor() : 0.0;
  }

  /** Battery current of one motor: its stator current scaled by the duty cycle. */
  public double supplyCurrentAmpsPerMotor() {
    return statorCurrentAmpsPerMotor() * Math.abs(appliedVolts) / battery.volts();
  }

  private double limitedVolts(double stepSeconds) {
    double position = position();
    double requested = activeControl.volts(position, plant.velocity(), stepSeconds);
    double withinLimits =
        softLimitsEnabled ? softLimits.limitVolts(requested, position) : requested;
    double batteryVolts = battery.volts();
    double withinStator = statorClamp.clamp(withinLimits);
    double withinSupply = supplyClamp.clamp(withinStator, batteryVolts, stepSeconds);
    return Math.max(-batteryVolts, Math.min(batteryVolts, withinSupply));
  }
}
