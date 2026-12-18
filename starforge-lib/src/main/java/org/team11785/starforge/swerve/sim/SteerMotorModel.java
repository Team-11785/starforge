package org.team11785.starforge.swerve.sim;

import edu.wpi.first.math.system.plant.DCMotor;

/**
 * One steer motor driving its module through the steer gearbox, described from the module
 * (mechanism) side in the units SysId and Phoenix use: volts, mechanism rotations, seconds.
 */
public class SteerMotorModel {
  private static final double RADIANS_PER_ROTATION = 2.0 * Math.PI;

  private final DCMotor motor;
  private final double gearRatio;

  /**
   * @param motor a single motor, e.g. {@code DCMotor.getKrakenX60(1)}
   * @param gearRatio motor rotations per module rotation
   */
  public SteerMotorModel(DCMotor motor, double gearRatio) {
    this.motor = motor;
    this.gearRatio = gearRatio;
  }

  /**
   * The module inertia that needs the measured kA. Accelerating inertia J at α rad/s² takes motor
   * torque J·α/G, so current J·α/(G·kT), so volts R·J·α/(G·kT). SysId's kA is volts per rot/s² and
   * α rad/s² is α/2π rot/s², so kA/2π = R·J/(G·kT), which gives J = kA·kT·G / (R·2π).
   *
   * @param kaVoltsPerRotPerSecSq measured steer kA, volts per mechanism rot/s²
   * @return inertia in kg·m² about the steering axis, the rotor's share included
   */
  public double inertiaFromKa(double kaVoltsPerRotPerSecSq) {
    return kaVoltsPerRotPerSecSq
        * motor.KtNMPerAmp
        * gearRatio
        / (motor.rOhms * RADIANS_PER_ROTATION);
  }

  /**
   * {@link #inertiaFromKa} when kA has been measured, otherwise {@code unmeasuredInertia}.
   *
   * @param kaVoltsPerRotPerSecSq measured steer kA; zero or less means not measured yet
   */
  public double inertiaFromKaOr(double kaVoltsPerRotPerSecSq, double unmeasuredInertia) {
    return kaVoltsPerRotPerSecSq > 0.0 ? inertiaFromKa(kaVoltsPerRotPerSecSq) : unmeasuredInertia;
  }

  /**
   * The kV the motor's back-EMF predicts: turning the module at 1 rot/s spins the motor at G·2π
   * rad/s, which takes G·2π/Kv volts.
   *
   * @return volts per mechanism rot/s
   */
  public double expectedKvVoltsPerRotPerSec() {
    return gearRatio * RADIANS_PER_ROTATION / motor.KvRadPerSecPerVolt;
  }
}
