package org.team11785.starforge.mechanism.model;

import edu.wpi.first.math.system.plant.DCMotor;
import org.team11785.starforge.mechanism.config.Gearbox;

/**
 * Predicts kG, kV and kA from the DC motor model, the reduction and the moving mass or inertia, so
 * a new mechanism starts with physically sensible feedforward before any characterization. Ignores
 * friction and gearbox losses, so measured kV is usually a little higher.
 */
public final class FeedforwardFromModel {
  private static final double GRAVITY_METERS_PER_SECOND_SQUARED = 9.80665;

  private FeedforwardFromModel() {}

  /**
   * @param mastAngleRadians the travel direction from horizontal (π/2 for a vertical elevator)
   */
  public static ModelFeedforward elevator(
      Gearbox gearbox, double drumRadiusMeters, double movingMassKg, double mastAngleRadians) {
    double voltsPerNewton = voltsPerOutputTorque(gearbox) * drumRadiusMeters;
    double gravityNewtons =
        movingMassKg * GRAVITY_METERS_PER_SECOND_SQUARED * Math.sin(mastAngleRadians);
    return new ModelFeedforward(
        gravityNewtons * voltsPerNewton,
        backEmfVoltsPerOutputRadianPerSecond(gearbox) / drumRadiusMeters,
        movingMassKg * voltsPerNewton);
  }

  /**
   * @param centerOfMassRadiusMeters distance from the pivot axis to the arm's center of mass
   */
  public static ModelFeedforward arm(
      Gearbox gearbox,
      double momentOfInertiaKgMetersSquared,
      double massKg,
      double centerOfMassRadiusMeters) {
    double voltsPerNewtonMeter = voltsPerOutputTorque(gearbox);
    double gravityNewtonMeters =
        massKg * GRAVITY_METERS_PER_SECOND_SQUARED * centerOfMassRadiusMeters;
    return new ModelFeedforward(
        gravityNewtonMeters * voltsPerNewtonMeter,
        backEmfVoltsPerOutputRadianPerSecond(gearbox),
        momentOfInertiaKgMetersSquared * voltsPerNewtonMeter);
  }

  public static ModelFeedforward flywheel(Gearbox gearbox, double momentOfInertiaKgMetersSquared) {
    return arm(gearbox, momentOfInertiaKgMetersSquared, 0.0, 0.0);
  }

  /** Volts needed per newton-meter at the output with the output held still. */
  private static double voltsPerOutputTorque(Gearbox gearbox) {
    DCMotor motors = gearbox.combinedMotors();
    return motors.rOhms / (motors.KtNMPerAmp * gearbox.reduction());
  }

  private static double backEmfVoltsPerOutputRadianPerSecond(Gearbox gearbox) {
    return gearbox.reduction() / gearbox.motor().KvRadPerSecPerVolt;
  }
}
