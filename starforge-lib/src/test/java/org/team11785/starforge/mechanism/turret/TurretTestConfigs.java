package org.team11785.starforge.mechanism.turret;

import edu.wpi.first.math.system.plant.DCMotor;
import org.team11785.starforge.mechanism.config.CanMotorIds;
import org.team11785.starforge.mechanism.config.CurrentLimits;
import org.team11785.starforge.mechanism.config.Gearbox;
import org.team11785.starforge.mechanism.config.MotionConstraints;
import org.team11785.starforge.mechanism.config.MotorGroupConfig;
import org.team11785.starforge.mechanism.config.ProfileShape;
import org.team11785.starforge.mechanism.config.SoftLimits;
import org.team11785.starforge.mechanism.model.FeedforwardFromModel;

/**
 * A turret like a 2022-style shooter turret: one Kraken X60 at 40:1, ±270° of cable wrap. The
 * numbers are made up for the tests, not measured on a robot.
 */
public final class TurretTestConfigs {
  public static final double WRAP_RADIANS = Math.toRadians(270.0);
  public static final double TOLERANCE_RADIANS = Math.toRadians(1.0);

  private static final String BUS = "rio";
  private static final int TURRET_ID = 30;
  private static final int ONE_MOTOR = 1;
  private static final double REDUCTION = 40.0;
  private static final double MOMENT_OF_INERTIA = 0.15;
  private static final double STATOR_AMPS = 60.0;
  private static final double SUPPLY_AMPS = 40.0;
  private static final double STARTING_ANGLE = 0.0;
  private static final double TRACKING_WINDOW_RADIANS = Math.toRadians(20.0);
  private static final double FACING_FORWARD = 0.0;
  private static final double KP = 60.0;
  private static final double KD = 2.0;
  private static final double NO_FRICTION = 0.0;
  private static final double CRUISE_RADIANS_PER_SECOND = 10.0;
  private static final double ACCELERATION = 60.0;
  private static final double NO_JERK = 0.0;

  private TurretTestConfigs() {}

  public static TurretConfig turret() {
    Gearbox gearbox = new Gearbox(DCMotor.getKrakenX60Foc(ONE_MOTOR), ONE_MOTOR, REDUCTION);
    return new TurretConfig(
        "Turret",
        new MotorGroupConfig(
            CanMotorIds.single(BUS, TURRET_ID),
            gearbox,
            false,
            true,
            new CurrentLimits(STATOR_AMPS, SUPPLY_AMPS)),
        MOMENT_OF_INERTIA,
        new SoftLimits(-WRAP_RADIANS, WRAP_RADIANS),
        STARTING_ANGLE,
        TOLERANCE_RADIANS,
        TRACKING_WINDOW_RADIANS,
        FACING_FORWARD,
        FeedforwardFromModel.flywheel(gearbox, MOMENT_OF_INERTIA).withFeedback(KP, KD, NO_FRICTION),
        new MotionConstraints(
            CRUISE_RADIANS_PER_SECOND, ACCELERATION, NO_JERK, ProfileShape.TRAPEZOID));
  }
}
