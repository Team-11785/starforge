package org.team11785.starforge.mechanism.riocontrol;

import org.team11785.starforge.mechanism.config.LiveGains;
import org.team11785.starforge.mechanism.config.MechanismGains;
import org.team11785.starforge.mechanism.config.MotionConstraints;
import org.team11785.starforge.mechanism.model.CosineGravity;
import org.team11785.starforge.mechanism.model.MechanismFeedforward;
import org.team11785.starforge.mechanism.pivot.PivotConfig;
import org.team11785.starforge.mechanism.pivot.io.PivotIO;
import org.team11785.starforge.mechanism.pivot.io.PivotIOInputs;
import org.team11785.starforge.mechanism.seed.ExternalPositionSource;

/**
 * A pivot whose position loop runs on the Systemcore from a Systemcore-wired sensor, driving any
 * pivot IO (Talon FX or sim) in voltage mode. It runs at the loop rate (50 Hz), so expect softer
 * gains and slower settling than Motion Magic. Reported position is the external sensor's; velocity
 * is the motor's. Pair it with seed and check so the Talon's own soft limits stay right.
 */
public class PivotIORioControl implements PivotIO {
  private final PivotIO motor;
  private final RioControlLoop loop;

  public PivotIORioControl(
      PivotConfig config, PivotIO motor, ExternalPositionSource sensor, double loopPeriodSeconds) {
    this.motor = motor;
    LiveGains gains = new LiveGains(config.gains());
    loop =
        new RioControlLoop(
            new RioProfiledPositionControl(
                gains,
                config.motion(),
                new MechanismFeedforward(gains, new CosineGravity()),
                loopPeriodSeconds),
            sensor);
  }

  @Override
  public void updateInputs(PivotIOInputs inputs) {
    motor.updateInputs(inputs);
    inputs.positionRadians = loop.measure(inputs.positionRadians, inputs.velocityRadiansPerSecond);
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
  public void runToAngle(double angleRadians) {
    loop.start(angleRadians);
  }

  @Override
  public void stop() {
    loop.halt();
    motor.stop();
  }

  @Override
  public void resetAngle(double angleRadians) {
    motor.resetAngle(angleRadians);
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
