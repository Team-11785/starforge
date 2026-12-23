package org.team11785.starforge.mechanism.riocontrol;

import org.team11785.starforge.mechanism.seed.ExternalPositionSource;

/**
 * The state shared by the pivot and elevator Systemcore-control IOs: whether a profiled move is
 * running, the last measured position and speed, and the volts for this loop. With the external
 * sensor unavailable the move stops instead of driving blind.
 */
public class RioControlLoop {
  private final RioProfiledPositionControl control;
  private final ExternalPositionSource sensor;
  private boolean running = false;
  private double position = 0.0;
  private double velocity = 0.0;

  public RioControlLoop(RioProfiledPositionControl control, ExternalPositionSource sensor) {
    this.control = control;
    this.sensor = sensor;
  }

  /**
   * @param motorPosition the motor's own reading, used only while the sensor is unavailable
   * @return the position to report: the external sensor's when available
   */
  public double measure(double motorPosition, double motorVelocity) {
    position = sensor.available() ? sensor.position() : motorPosition;
    velocity = motorVelocity;
    return position;
  }

  public boolean running() {
    return running;
  }

  public boolean sensorAvailable() {
    return sensor.available();
  }

  public double volts() {
    return control.volts(position);
  }

  public void start(double goal) {
    if (!running) {
      control.reset(position, velocity);
      running = true;
    }
    control.setGoal(goal);
  }

  public void halt() {
    running = false;
  }

  public RioProfiledPositionControl control() {
    return control;
  }
}
