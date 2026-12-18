package org.team11785.starforge.mechanism.sim;

/**
 * Torque-current FOC: the wrapped control's output is stator amps per motor, and the Talon's
 * current loop makes exactly that current flow. Modelled as the voltage that drives the current at
 * the plant's present speed, so back-EMF does not slow the response the way it does under voltage
 * control.
 */
public class TorqueCurrentControl implements SimControl {
  private final SimControl ampsPerMotorControl;
  private final SimPlant plant;
  private final int motorCount;

  public TorqueCurrentControl(SimControl ampsPerMotorControl, SimPlant plant, int motorCount) {
    this.ampsPerMotorControl = ampsPerMotorControl;
    this.plant = plant;
    this.motorCount = motorCount;
  }

  @Override
  public void start(double position, double velocity) {
    ampsPerMotorControl.start(position, velocity);
  }

  @Override
  public double volts(double position, double velocity, double dtSeconds) {
    double ampsPerMotor = ampsPerMotorControl.volts(position, velocity, dtSeconds);
    return plant.voltsForStatorCurrent(ampsPerMotor * motorCount);
  }
}
