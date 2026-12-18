package org.team11785.starforge.mechanism.sim;

import edu.wpi.first.math.MathUtil;
import org.team11785.starforge.mechanism.config.MechanismUnits;
import org.team11785.starforge.mechanism.config.MotorGroupConfig;
import org.team11785.starforge.mechanism.config.SoftLimits;

/**
 * A simulated motor controller driving one plant: each robot loop it runs the active control mode
 * several times, applying soft limits, the stator current limit and the battery voltage, exactly in
 * the order a Talon FX would.
 */
public class SimMotorDriver {
  private final SimPlant plant;
  private final BatteryVoltage battery;
  private final SimStepping stepping;
  private final StatorCurrentClamp currentClamp;
  private final SoftLimits softLimits;
  private final int motorCount;
  private SimControl activeControl = new NeutralControl();
  private double appliedVolts = 0.0;

  public SimMotorDriver(
      SimPlant plant,
      SimEnvironment environment,
      MotorGroupConfig motors,
      MechanismUnits units,
      SoftLimits softLimits) {
    this.plant = plant;
    this.battery = environment.battery();
    this.stepping = environment.stepping();
    this.softLimits = softLimits;
    motorCount = motors.gearbox().motorCount();
    currentClamp =
        new StatorCurrentClamp(
            motors.gearbox().combinedMotors(),
            units.motorRadiansPerUnit(),
            motors.currentLimits().statorAmpsPerMotor() * motorCount);
  }

  /** Switches to a control mode. Re-selecting the active mode keeps its state, like retargeting. */
  public void use(SimControl control) {
    if (control != activeControl) {
      control.start(plant.position(), plant.velocity());
      activeControl = control;
    }
  }

  public void advanceOneLoop() {
    double stepSeconds = stepping.stepSeconds();
    for (int step = 0; step < stepping.stepsPerLoop(); step++) {
      appliedVolts = limitedVolts(stepSeconds);
      plant.setInputVolts(appliedVolts);
      plant.step(stepSeconds);
    }
  }

  public void resetPosition(double position) {
    plant.reset(position, 0.0);
    activeControl.start(position, 0.0);
  }

  public double position() {
    return plant.position();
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
    double position = plant.position();
    double velocity = plant.velocity();
    double requested = activeControl.volts(position, velocity, stepSeconds);
    double withinLimits = softLimits.limitVolts(requested, position);
    double withinCurrent = currentClamp.clamp(withinLimits, velocity);
    double batteryVolts = battery.volts();
    return MathUtil.clamp(withinCurrent, -batteryVolts, batteryVolts);
  }
}
