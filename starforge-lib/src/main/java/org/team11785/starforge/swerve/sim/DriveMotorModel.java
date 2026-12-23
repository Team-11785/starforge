package org.team11785.starforge.swerve.sim;

import org.wpilib.math.system.DCMotor;

/**
 * One drive motor pushing its share of the robot through the drive gearbox, described from the
 * wheel (mechanism) side in the units the library's drive Slot0 uses: volts, wheel rotations,
 * seconds.
 *
 * <p>The wheel does not only spin itself: it pushes the robot, so each wheel also carries its share
 * of the robot's mass at the tread, {@code m/N · r²}. Leaving that out makes kA several times too
 * small.
 */
public class DriveMotorModel {
  private static final double RADIANS_PER_ROTATION = 2.0 * Math.PI;

  private final DCMotor motor;
  private final double gearRatio;
  private final double wheelRadiusMeters;
  private final double massPerModuleKilograms;
  private final double wheelInertiaKgMetersSquared;

  /**
   * @param motor a single motor, e.g. {@code DCMotor.getKrakenX60(1)}
   * @param gearRatio motor rotations per wheel rotation
   * @param massPerModuleKilograms the robot mass divided by the number of driven modules
   * @param wheelInertiaKgMetersSquared the wheel, gears and rotor seen at the wheel
   */
  public DriveMotorModel(
      DCMotor motor,
      double gearRatio,
      double wheelRadiusMeters,
      double massPerModuleKilograms,
      double wheelInertiaKgMetersSquared) {
    this.motor = motor;
    this.gearRatio = gearRatio;
    this.wheelRadiusMeters = wheelRadiusMeters;
    this.massPerModuleKilograms = massPerModuleKilograms;
    this.wheelInertiaKgMetersSquared = wheelInertiaKgMetersSquared;
  }

  /** A model for a robot whose mass is shared evenly by {@code moduleCount} modules. */
  public static DriveMotorModel forRobot(
      DCMotor motor,
      double gearRatio,
      double wheelRadiusMeters,
      double robotMassKilograms,
      int moduleCount,
      double wheelInertiaKgMetersSquared) {
    return new DriveMotorModel(
        motor,
        gearRatio,
        wheelRadiusMeters,
        robotMassKilograms / moduleCount,
        wheelInertiaKgMetersSquared);
  }

  /** The wheel's own inertia plus its share of the robot's mass at the tread. */
  public double reflectedInertiaKgMetersSquared() {
    return wheelInertiaKgMetersSquared
        + massPerModuleKilograms * wheelRadiusMeters * wheelRadiusMeters;
  }

  public double gearRatio() {
    return gearRatio;
  }

  /**
   * The kV the motor's back-EMF predicts: turning the wheel at 1 rot/s spins the motor at G·2π
   * rad/s, which takes G·2π/Kv volts.
   *
   * @return volts per wheel rot/s
   */
  public double expectedKvVoltsPerRotPerSec() {
    return gearRatio * RADIANS_PER_ROTATION / motor.Kv;
  }

  /**
   * The kA the reflected inertia J needs: accelerating it at α rad/s² takes motor current
   * J·α/(G·kT), so volts R·J·α/(G·kT); per rot/s² that is 2π·R·J/(G·kT).
   *
   * @return volts per wheel rot/s²
   */
  public double expectedKaVoltsPerRotPerSecSq() {
    return RADIANS_PER_ROTATION
        * motor.R
        * reflectedInertiaKgMetersSquared()
        / (gearRatio * motor.Kt);
  }

  /** How long the robot at full voltage takes to close 63% of the gap to its top speed: kA / kV. */
  public double timeConstantSeconds() {
    return expectedKaVoltsPerRotPerSecSq() / expectedKvVoltsPerRotPerSec();
  }
}
