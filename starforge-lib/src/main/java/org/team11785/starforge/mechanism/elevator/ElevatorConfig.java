package org.team11785.starforge.mechanism.elevator;

import org.team11785.starforge.mechanism.config.HardwareLimits;
import org.team11785.starforge.mechanism.config.MechanismGains;
import org.team11785.starforge.mechanism.config.MotionConstraints;
import org.team11785.starforge.mechanism.config.MotorGroupConfig;
import org.team11785.starforge.mechanism.config.SoftLimits;

/**
 * An elevator. Heights are carriage travel in meters along the mast; the elevator boots at the
 * bottom of its travel.
 *
 * @param name the log prefix, for example "Elevator"
 * @param drumRadiusMeters radius of the spool or sprocket the rigging wraps around
 * @param movingMassKg everything the motors lift in the lowest stage (carriage plus stages, as the
 *     motors feel it)
 * @param mastAngleRadians the mast's angle from horizontal (π/2 is vertical)
 * @param travel the soft limits; the minimum is also the boot height
 * @param toleranceMeters how close counts as at the goal
 * @param stages per-stage kS, kG, kA and moving mass (6328 switches at 0.57 m and 1.18 m)
 * @param hardwareLimits limit switches the Talon FX reads itself; a bottom switch with auto-set
 *     re-zeroes the elevator every time it is hit
 */
public record ElevatorConfig(
    String name,
    MotorGroupConfig motors,
    double drumRadiusMeters,
    double movingMassKg,
    double mastAngleRadians,
    SoftLimits travel,
    double toleranceMeters,
    MechanismGains gains,
    MotionConstraints motion,
    ElevatorStages stages,
    HardwareLimits hardwareLimits) {

  /** An elevator without hardware limit switches. */
  public ElevatorConfig(
      String name,
      MotorGroupConfig motors,
      double drumRadiusMeters,
      double movingMassKg,
      double mastAngleRadians,
      SoftLimits travel,
      double toleranceMeters,
      MechanismGains gains,
      MotionConstraints motion,
      ElevatorStages stages) {
    this(
        name,
        motors,
        drumRadiusMeters,
        movingMassKg,
        mastAngleRadians,
        travel,
        toleranceMeters,
        gains,
        motion,
        stages,
        HardwareLimits.NONE);
  }

  /** An elevator with one stage: the same gains and moving mass over the whole travel. */
  public ElevatorConfig(
      String name,
      MotorGroupConfig motors,
      double drumRadiusMeters,
      double movingMassKg,
      double mastAngleRadians,
      SoftLimits travel,
      double toleranceMeters,
      MechanismGains gains,
      MotionConstraints motion) {
    this(
        name,
        motors,
        drumRadiusMeters,
        movingMassKg,
        mastAngleRadians,
        travel,
        toleranceMeters,
        gains,
        motion,
        ElevatorStages.single(travel.minimum(), movingMassKg, gains));
  }

  public ElevatorConfig withHardwareLimits(HardwareLimits limits) {
    return new ElevatorConfig(
        name,
        motors,
        drumRadiusMeters,
        movingMassKg,
        mastAngleRadians,
        travel,
        toleranceMeters,
        gains,
        motion,
        stages,
        limits);
  }
}
