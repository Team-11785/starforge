package org.team11785.starforge.mechanism.riocontrol;

import org.team11785.starforge.mechanism.config.LiveGains;
import org.team11785.starforge.mechanism.config.MechanismGains;
import org.team11785.starforge.mechanism.config.MotionConstraints;
import org.team11785.starforge.mechanism.elevator.ElevatorConfig;
import org.team11785.starforge.mechanism.elevator.io.ElevatorIO;
import org.team11785.starforge.mechanism.elevator.io.ElevatorIOInputs;
import org.team11785.starforge.mechanism.seed.ExternalPositionSource;

/**
 * An elevator whose position loop runs on the Systemcore from a Systemcore-wired sensor (a string
 * pot, a geared-down absolute encoder), driving any elevator IO in voltage mode at the loop rate.
 * Uses the staged feedforward. See {@link PivotIORioControl}.
 */
public class ElevatorIORioControl implements ElevatorIO {
  private final ElevatorIO motor;
  private final RioControlLoop loop;

  public ElevatorIORioControl(
      ElevatorConfig config,
      ElevatorIO motor,
      ExternalPositionSource sensor,
      double loopPeriodSeconds) {
    this.motor = motor;
    LiveGains gains = new LiveGains(config.gains());
    loop =
        new RioControlLoop(
            new RioProfiledPositionControl(
                gains, config.motion(), config.stages().feedforward(gains), loopPeriodSeconds),
            sensor);
  }

  @Override
  public void updateInputs(ElevatorIOInputs inputs) {
    motor.updateInputs(inputs);
    inputs.positionMeters = loop.measure(inputs.positionMeters, inputs.velocityMetersPerSecond);
    driveIfRunning();
  }

  @Override
  public void runVoltage(double volts) {
    loop.halt();
    motor.runVoltage(volts);
  }

  @Override
  public void runHomingVoltage(double volts) {
    loop.halt();
    motor.runHomingVoltage(volts);
  }

  @Override
  public void runToHeight(double heightMeters) {
    loop.start(heightMeters);
  }

  @Override
  public void stop() {
    loop.halt();
    motor.stop();
  }

  @Override
  public void resetHeight(double heightMeters) {
    motor.resetHeight(heightMeters);
  }

  @Override
  public void useMotion(MotionConstraints constraints) {
    loop.control().useMotion(constraints);
  }

  @Override
  public void useGains(MechanismGains gains) {
    loop.control().useGains(gains);
  }

  private void driveIfRunning() {
    if (!loop.running()) {
      return;
    }
    if (loop.sensorAvailable()) {
      motor.runVoltage(loop.volts());
    } else {
      motor.stop();
    }
  }
}
