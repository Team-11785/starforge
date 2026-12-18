package org.team11785.starforge.mechanism.sim;

import edu.wpi.first.math.system.plant.DCMotor;
import org.team11785.starforge.mechanism.config.Gearbox;
import org.team11785.starforge.mechanism.config.MechanismUnits;
import org.team11785.starforge.mechanism.config.SoftLimits;

/**
 * One degree of freedom driven by DC motors, in mechanism units: the motor model, an inertia that
 * may change with position, an outside load such as gravity, Coulomb and viscous friction, and hard
 * stops. Integrated with fourth-order Runge-Kutta in plain Java, so it runs in JUnit without
 * WPILib's native libraries.
 */
public class MotorPlant implements SimPlant {
  private static final double STOPPED = 0.0;
  private static final double STILL_SPEED = 1e-9;
  private static final double HALF = 0.5;
  private static final double SIXTH = 1.0 / 6.0;
  private static final double DOUBLE = 2.0;

  private final double windingResistanceOhms;
  private final double effortPerAmp;
  private final double backEmfVoltsPerUnitPerSecond;
  private final double coulombEffort;
  private final double viscousEffortPerUnitPerSecond;
  private final InertiaSource inertia;
  private final PlantLoad load;
  private final SoftLimits hardStops;
  private double position;
  private double velocity = STOPPED;
  private double acceleration = STOPPED;
  private double inputVolts = 0.0;
  private double coulombThisStep = 0.0;

  public MotorPlant(
      Gearbox gearbox,
      MechanismUnits units,
      InertiaSource inertia,
      PlantLoad load,
      SimFriction friction,
      SoftLimits hardStops,
      double startingPosition) {
    DCMotor motors = gearbox.combinedMotors();
    double motorRadiansPerUnit = units.motorRadiansPerUnit();
    windingResistanceOhms = motors.rOhms;
    effortPerAmp = motors.KtNMPerAmp * motorRadiansPerUnit;
    backEmfVoltsPerUnitPerSecond = motorRadiansPerUnit / motors.KvRadPerSecPerVolt;
    double effortPerVolt = effortPerAmp / windingResistanceOhms;
    coulombEffort = friction.coulombVolts() * effortPerVolt;
    viscousEffortPerUnitPerSecond = friction.viscousVoltsPerUnitPerSecond() * effortPerVolt;
    this.inertia = inertia;
    this.load = load;
    this.hardStops = hardStops;
    position = startingPosition;
  }

  @Override
  public void setInputVolts(double volts) {
    inputVolts = volts;
  }

  @Override
  public void step(double dtSeconds) {
    double startVelocity = velocity;
    if (isHeldByStiction()) {
      velocity = STOPPED;
      acceleration = STOPPED;
      return;
    }
    coulombThisStep = coulombEffort * directionOfMotion();
    integrate(dtSeconds);
    stopWhereFrictionWouldReverse(startVelocity);
    applyHardStops();
    acceleration = (velocity - startVelocity) / dtSeconds;
  }

  @Override
  public double position() {
    return position;
  }

  @Override
  public double velocity() {
    return velocity;
  }

  @Override
  public double acceleration() {
    return acceleration;
  }

  @Override
  public double statorCurrentAmps() {
    return (inputVolts - backEmfVolts()) / windingResistanceOhms;
  }

  @Override
  public double backEmfVolts() {
    return velocity * backEmfVoltsPerUnitPerSecond;
  }

  @Override
  public double windingResistanceOhms() {
    return windingResistanceOhms;
  }

  @Override
  public void reset(double newPosition, double newVelocity) {
    position = newPosition;
    velocity = newVelocity;
    acceleration = STOPPED;
  }

  private boolean isHeldByStiction() {
    return Math.abs(velocity) <= STILL_SPEED
        && Math.abs(driveEffortAtRest()) <= coulombEffort
        && coulombEffort > STOPPED;
  }

  private double driveEffortAtRest() {
    return effortPerAmp * inputVolts / windingResistanceOhms - load.opposingEffort(position);
  }

  private double directionOfMotion() {
    if (Math.abs(velocity) > STILL_SPEED) {
      return Math.signum(velocity);
    }
    return Math.signum(driveEffortAtRest());
  }

  private void integrate(double dt) {
    double k1x = velocity;
    double k1v = accelerationAt(position, velocity);
    double k2x = velocity + HALF * dt * k1v;
    double k2v = accelerationAt(position + HALF * dt * k1x, k2x);
    double k3x = velocity + HALF * dt * k2v;
    double k3v = accelerationAt(position + HALF * dt * k2x, k3x);
    double k4x = velocity + dt * k3v;
    double k4v = accelerationAt(position + dt * k3x, k4x);
    position += SIXTH * dt * (k1x + DOUBLE * k2x + DOUBLE * k3x + k4x);
    velocity += SIXTH * dt * (k1v + DOUBLE * k2v + DOUBLE * k3v + k4v);
  }

  private double accelerationAt(double atPosition, double atVelocity) {
    double motorEffort =
        effortPerAmp
            * (inputVolts - atVelocity * backEmfVoltsPerUnitPerSecond)
            / windingResistanceOhms;
    double resistingEffort =
        load.opposingEffort(atPosition)
            + viscousEffortPerUnitPerSecond * atVelocity
            + coulombThisStep;
    return (motorEffort - resistingEffort) / inertia.inertiaAt(atPosition);
  }

  private void stopWhereFrictionWouldReverse(double startVelocity) {
    boolean reversed = Math.signum(velocity) != Math.signum(startVelocity);
    if (coulombEffort > STOPPED && Math.abs(startVelocity) > STILL_SPEED && reversed) {
      velocity = STOPPED;
    }
  }

  private void applyHardStops() {
    if (position < hardStops.minimum()) {
      position = hardStops.minimum();
      velocity = Math.max(velocity, STOPPED);
    }
    if (position > hardStops.maximum()) {
      position = hardStops.maximum();
      velocity = Math.min(velocity, STOPPED);
    }
  }
}
