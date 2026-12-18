package org.team11785.starforge.swerve.sim;

import static edu.wpi.first.units.Units.Radians;
import static edu.wpi.first.units.Units.RadiansPerSecond;
import static edu.wpi.first.units.Units.Seconds;
import static edu.wpi.first.units.Units.Volts;

import edu.wpi.first.math.MathUtil;
import edu.wpi.first.math.system.plant.DCMotor;
import edu.wpi.first.units.measure.Angle;
import edu.wpi.first.units.measure.AngularVelocity;
import edu.wpi.first.units.measure.Current;
import edu.wpi.first.units.measure.Voltage;
import org.ironmaple.simulation.SimulatedArena;
import org.ironmaple.simulation.motorsims.SimulatedMotorController;
import org.ironmaple.simulation.motorsims.SimulatedMotorController.GenericMotorController;
import org.team11785.starforge.swerve.steer.SteerExpoLimits;
import org.team11785.starforge.swerve.steer.SteerGains;

/**
 * A steer motor controller that runs Phoenix's Motion Magic Expo position loop on every physics
 * sub-tick, like the Kraken's 1 kHz closed loop, instead of holding one voltage for a whole 20 ms
 * robot loop.
 *
 * <p>Each sub-tick the Expo profile advances one step toward the target by the shortest way around,
 * then the Slot0 law runs: {@code volts = kP·posErr + kD·velErr + kV·setpointVel +
 * kA·setpointAccel}, plus kS pushed along the sign of that closed-loop output, like Phoenix's
 * {@code UseClosedLoopSign}.
 */
public class SubTickSteerController implements SimulatedMotorController {
  private static final double NOMINAL_BATTERY_VOLTS = 12.0;

  private final GenericMotorController motor;
  private final SteerGains gains;
  private final WrappedExponentialSetpoint setpoint;
  private final double subTickSeconds = SimulatedArena.getSimulationDt().in(Seconds);
  private final LoopVoltageAverage appliedVolts = new LoopVoltageAverage();
  private double targetRadians = 0.0;
  private boolean closedLoop = false;
  private boolean setpointSeeded = false;

  public SubTickSteerController(
      DCMotor model, Current currentLimit, SteerGains gains, SteerExpoLimits expoLimits) {
    motor = new GenericMotorController(model).withCurrentLimit(currentLimit);
    this.gains = gains;
    setpoint = new WrappedExponentialSetpoint(expoLimits, NOMINAL_BATTERY_VOLTS);
  }

  public void holdPosition(double targetRadians) {
    closedLoop = true;
    this.targetRadians = targetRadians;
  }

  public void applyOpenLoop(double volts) {
    closedLoop = false;
    setpointSeeded = false;
    motor.requestVoltage(Volts.of(volts));
  }

  /**
   * The applied voltage averaged over the sub-ticks since the last call. The closed loop changes
   * the output on every sub-tick, so the last sub-tick's voltage alone cannot explain the motion
   * the loop logs.
   */
  public double takeLoopAverageVolts() {
    return appliedVolts.takeLoopAverage();
  }

  @Override
  public Voltage updateControlSignal(
      Angle mechanismAngle,
      AngularVelocity mechanismVelocity,
      Angle encoderAngle,
      AngularVelocity encoderVelocity) {
    if (closedLoop) {
      double volts =
          closedLoopVolts(mechanismAngle.in(Radians), mechanismVelocity.in(RadiansPerSecond));
      motor.requestVoltage(Volts.of(volts));
    }
    Voltage applied =
        motor.updateControlSignal(mechanismAngle, mechanismVelocity, encoderAngle, encoderVelocity);
    appliedVolts.add(applied.in(Volts), subTickSeconds);
    return applied;
  }

  private double closedLoopVolts(double angleRadians, double velocityRadPerSec) {
    seedSetpointOnce(angleRadians, velocityRadPerSec);
    setpoint.advance(targetRadians, subTickSeconds);
    double volts = feedbackVolts(angleRadians, velocityRadPerSec) + feedforwardVolts();
    return volts + gains.ksVolts() * Math.signum(volts);
  }

  private void seedSetpointOnce(double angleRadians, double velocityRadPerSec) {
    if (!setpointSeeded) {
      setpoint.reset(angleRadians, velocityRadPerSec);
      setpointSeeded = true;
    }
  }

  private double feedbackVolts(double angleRadians, double velocityRadPerSec) {
    double positionError = MathUtil.angleModulus(setpoint.positionRadians() - angleRadians);
    double velocityError = setpoint.velocityRadPerSec() - velocityRadPerSec;
    return gains.kpVoltsPerRadian() * positionError
        + gains.kdVoltSecondsPerRadian() * velocityError;
  }

  private double feedforwardVolts() {
    return gains.kvVoltSecondsPerRadian() * setpoint.velocityRadPerSec()
        + gains.kaVoltSecondsSquaredPerRadian() * setpoint.accelerationRadPerSecSq();
  }
}
