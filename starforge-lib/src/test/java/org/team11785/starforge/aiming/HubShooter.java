package org.team11785.starforge.aiming;

import edu.wpi.first.math.geometry.Translation2d;
import edu.wpi.first.math.system.plant.DCMotor;
import org.team11785.starforge.aiming.ballistic.BallisticShotModel;
import org.team11785.starforge.aiming.ballistic.DragModel;
import org.team11785.starforge.aiming.ballistic.LaunchGeometry;
import org.team11785.starforge.aiming.ballistic.LinearHoodSchedule;
import org.team11785.starforge.aiming.ballistic.ProjectileFlight;
import org.team11785.starforge.mechanism.config.CanMotorIds;
import org.team11785.starforge.mechanism.config.CurrentLimits;
import org.team11785.starforge.mechanism.config.Gearbox;
import org.team11785.starforge.mechanism.config.MotionConstraints;
import org.team11785.starforge.mechanism.config.MotorGroupConfig;
import org.team11785.starforge.mechanism.config.ProfileShape;
import org.team11785.starforge.mechanism.config.SoftLimits;
import org.team11785.starforge.mechanism.model.FeedforwardFromModel;
import org.team11785.starforge.mechanism.pivot.PivotConfig;

/**
 * A made-up shooter for a 2026-style hub: a 15 cm, 215 g ball out of a 2-inch flywheel that keeps
 * half its surface speed, a hood from 70° up close to 50° far, a 1.83 m high opening of 0.5 m
 * radius. Shared by the aiming tests; the numbers are not measured on a robot.
 */
public final class HubShooter {
  public static final double EXIT_HEIGHT_METERS = 0.5;
  public static final double TARGET_HEIGHT_METERS = 1.83;
  public static final double TARGET_RADIUS_METERS = 0.5;
  public static final double EXIT_SPEED_PER_FLYWHEEL_SPEED = 0.0254;
  public static final double BALL_DIAMETER_METERS = 0.15;
  public static final double BALL_MASS_KG = 0.215;
  public static final double BALL_DRAG_COEFFICIENT = 0.47;
  public static final double NEAREST_METERS = 1.5;
  public static final double FARTHEST_METERS = 6.0;
  public static final double MAP_STEP_METERS = 0.25;
  public static final Translation2d TARGET_CENTER = new Translation2d(4.6, 4.0);

  public static final double HOOD_STEEPEST_RADIANS = Math.toRadians(75.0);

  private static final double STEEP_RADIANS = Math.toRadians(70.0);
  private static final double FLAT_RADIANS = Math.toRadians(50.0);
  private static final double HOOD_FLATTEST_RADIANS = Math.toRadians(40.0);
  private static final String BUS = "rio";
  private static final int HOOD_ID = 31;
  private static final int ONE_MOTOR = 1;
  private static final double HOOD_REDUCTION = 50.0;
  private static final double HOOD_MASS_KG = 1.5;
  private static final double HOOD_CENTER_OF_MASS_METERS = 0.1;
  private static final double HOOD_INERTIA = 0.02;
  private static final double HOOD_TOLERANCE_RADIANS = Math.toRadians(0.5);
  private static final double HOOD_KP = 80.0;
  private static final double HOOD_KD = 1.0;
  private static final double NO_FRICTION = 0.0;
  private static final double HOOD_CRUISE = 4.0;
  private static final double HOOD_ACCELERATION = 30.0;
  private static final double NO_JERK = 0.0;
  private static final double STATOR_AMPS = 40.0;
  private static final double SUPPLY_AMPS = 30.0;

  private HubShooter() {}

  public static LaunchGeometry geometry() {
    return new LaunchGeometry(
        EXIT_HEIGHT_METERS, TARGET_HEIGHT_METERS, EXIT_SPEED_PER_FLYWHEEL_SPEED);
  }

  public static DragModel drag() {
    return DragModel.ball(BALL_DIAMETER_METERS, BALL_MASS_KG, BALL_DRAG_COEFFICIENT);
  }

  public static LinearHoodSchedule hoodSchedule() {
    return new LinearHoodSchedule(NEAREST_METERS, STEEP_RADIANS, FARTHEST_METERS, FLAT_RADIANS);
  }

  public static BallisticShotModel model(DragModel drag) {
    return new BallisticShotModel(geometry(), hoodSchedule(), new ProjectileFlight(drag));
  }

  public static InterpolatedShotMap map() {
    return model(drag()).generateMap(NEAREST_METERS, FARTHEST_METERS, MAP_STEP_METERS);
  }

  /** The hood as a pivot whose angle is the launch angle; it rests at its steepest stop. */
  public static PivotConfig hoodPivot() {
    Gearbox gearbox = new Gearbox(DCMotor.getKrakenX60Foc(ONE_MOTOR), ONE_MOTOR, HOOD_REDUCTION);
    return new PivotConfig(
        "Hood",
        new MotorGroupConfig(
            CanMotorIds.single(BUS, HOOD_ID),
            gearbox,
            false,
            true,
            new CurrentLimits(STATOR_AMPS, SUPPLY_AMPS)),
        HOOD_INERTIA,
        HOOD_MASS_KG,
        HOOD_CENTER_OF_MASS_METERS,
        new SoftLimits(HOOD_FLATTEST_RADIANS, HOOD_STEEPEST_RADIANS),
        HOOD_STEEPEST_RADIANS,
        HOOD_TOLERANCE_RADIANS,
        FeedforwardFromModel.arm(gearbox, HOOD_INERTIA, HOOD_MASS_KG, HOOD_CENTER_OF_MASS_METERS)
            .withFeedback(HOOD_KP, HOOD_KD, NO_FRICTION),
        new MotionConstraints(HOOD_CRUISE, HOOD_ACCELERATION, NO_JERK, ProfileShape.TRAPEZOID));
  }

  public static ShotTarget target() {
    return new ShotTarget(TARGET_CENTER, TARGET_RADIUS_METERS);
  }
}
