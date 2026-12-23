package org.team11785.starforge.mechanism;

import org.team11785.starforge.mechanism.config.CanMotorIds;
import org.team11785.starforge.mechanism.config.CurrentLimits;
import org.team11785.starforge.mechanism.config.Gearbox;
import org.team11785.starforge.mechanism.config.MotionConstraints;
import org.team11785.starforge.mechanism.config.MotorGroupConfig;
import org.team11785.starforge.mechanism.config.ProfileShape;
import org.team11785.starforge.mechanism.config.SoftLimits;
import org.team11785.starforge.mechanism.elevator.ElevatorConfig;
import org.team11785.starforge.mechanism.flywheel.FlywheelConfig;
import org.team11785.starforge.mechanism.model.FeedforwardFromModel;
import org.team11785.starforge.mechanism.pivot.PivotConfig;
import org.team11785.starforge.mechanism.roller.RollerConfig;
import org.wpilib.math.system.DCMotor;
import org.wpilib.math.util.UnitConversions;

/** Mechanism configs with 6328 Manta's constants, shared by the sim tests. */
public final class MantaLikeConfigs {
  private static final String BUS = "can_s0";
  private static final double STATOR_AMPS = 80.0;
  private static final double SUPPLY_AMPS = 60.0;
  private static final int ELEVATOR_LEADER_ID = 17;
  private static final int ELEVATOR_FOLLOWER_ID = 9;
  private static final int PIVOT_ID = 5;
  private static final int TUNNEL_ID = 6;
  private static final int FLYWHEEL_LEADER_ID = 20;
  private static final int FLYWHEEL_FOLLOWER_ID = 21;
  private static final int ONE_MOTOR = 1;
  private static final int TWO_MOTORS = 2;
  private static final double DIRECT_DRIVE = 1.0;

  private static final double ELEVATOR_REDUCTION = 4.0 * (1.72 / 1.8);
  private static final double ELEVATOR_DRUM_RADIUS_METERS = UnitConversions.inchesToMeters(1.0);
  private static final double ELEVATOR_MASS_KG = UnitConversions.lbsToKilograms(18.0);
  private static final double ELEVATOR_MAST_RADIANS = UnitConversions.degreesToRadians(82.0);
  private static final double ELEVATOR_MAX_METERS = 1.83;
  private static final double ELEVATOR_TOLERANCE_METERS = 0.01;
  private static final double ELEVATOR_KP = 60.0;
  private static final double ELEVATOR_KD = 1.0;
  private static final double ELEVATOR_CRUISE = 2.0;
  private static final double ELEVATOR_ACCELERATION = 4.0;

  private static final double PIVOT_REDUCTION = (80.0 / 10.0) * (82.0 / 20.0);
  private static final double PIVOT_MASS_KG = UnitConversions.lbsToKilograms(6.0);
  private static final double PIVOT_LENGTH_METERS = UnitConversions.inchesToMeters(7.2);
  private static final double HALF = 0.5;

  /** A uniform arm, matching the mL²/3 inertia: center of mass halfway out, inside the arm. */
  private static final double PIVOT_CENTER_OF_MASS_METERS = HALF * PIVOT_LENGTH_METERS;

  private static final double ONE_THIRD = 1.0 / 3.0;
  private static final double PIVOT_MIN_RADIANS = UnitConversions.degreesToRadians(-87.0);
  private static final double PIVOT_MAX_RADIANS = UnitConversions.degreesToRadians(10.8);
  private static final double PIVOT_TOLERANCE_RADIANS = UnitConversions.degreesToRadians(1.0);
  private static final double PIVOT_KP = 40.0;
  private static final double PIVOT_KD = 0.5;
  private static final double PIVOT_CRUISE = 6.0;
  private static final double PIVOT_ACCELERATION = 30.0;

  private static final double FLYWHEEL_MOI = 0.004;
  private static final double FLYWHEEL_TOLERANCE = 5.0;
  private static final double FLYWHEEL_KP = 0.05;

  private static final double ROLLER_REDUCTION = 3.0;
  private static final double ROLLER_MOI = 0.01;
  private static final double ROLLER_KP = 0.1;

  private static final double NO_FEEDBACK = 0.0;
  private static final double NO_FRICTION = 0.0;
  private static final double NO_JERK = 0.0;

  private MantaLikeConfigs() {}

  public static ElevatorConfig elevator(ProfileShape shape) {
    Gearbox gearbox =
        new Gearbox(DCMotor.getKrakenX60Foc(ONE_MOTOR), TWO_MOTORS, ELEVATOR_REDUCTION);
    return new ElevatorConfig(
        "Elevator",
        motors(new CanMotorIds(BUS, ELEVATOR_LEADER_ID, ELEVATOR_FOLLOWER_ID, true), gearbox),
        ELEVATOR_DRUM_RADIUS_METERS,
        ELEVATOR_MASS_KG,
        ELEVATOR_MAST_RADIANS,
        new SoftLimits(0.0, ELEVATOR_MAX_METERS),
        ELEVATOR_TOLERANCE_METERS,
        FeedforwardFromModel.elevator(
                gearbox, ELEVATOR_DRUM_RADIUS_METERS, ELEVATOR_MASS_KG, ELEVATOR_MAST_RADIANS)
            .withFeedback(ELEVATOR_KP, ELEVATOR_KD, NO_FRICTION),
        new MotionConstraints(ELEVATOR_CRUISE, ELEVATOR_ACCELERATION, NO_JERK, shape));
  }

  public static PivotConfig pivot(ProfileShape shape) {
    Gearbox gearbox = new Gearbox(DCMotor.getKrakenX60Foc(ONE_MOTOR), ONE_MOTOR, PIVOT_REDUCTION);
    double momentOfInertia = ONE_THIRD * PIVOT_MASS_KG * PIVOT_LENGTH_METERS * PIVOT_LENGTH_METERS;
    return new PivotConfig(
        "Pivot",
        motors(CanMotorIds.single(BUS, PIVOT_ID), gearbox),
        momentOfInertia,
        PIVOT_MASS_KG,
        PIVOT_CENTER_OF_MASS_METERS,
        new SoftLimits(PIVOT_MIN_RADIANS, PIVOT_MAX_RADIANS),
        PIVOT_MIN_RADIANS,
        PIVOT_TOLERANCE_RADIANS,
        FeedforwardFromModel.arm(
                gearbox, momentOfInertia, PIVOT_MASS_KG, PIVOT_CENTER_OF_MASS_METERS)
            .withFeedback(PIVOT_KP, PIVOT_KD, NO_FRICTION),
        new MotionConstraints(PIVOT_CRUISE, PIVOT_ACCELERATION, NO_JERK, shape));
  }

  public static FlywheelConfig flywheel() {
    Gearbox gearbox = new Gearbox(DCMotor.getKrakenX60Foc(ONE_MOTOR), TWO_MOTORS, DIRECT_DRIVE);
    return new FlywheelConfig(
        "Flywheel",
        motors(new CanMotorIds(BUS, FLYWHEEL_LEADER_ID, FLYWHEEL_FOLLOWER_ID, true), gearbox),
        FLYWHEEL_MOI,
        FLYWHEEL_TOLERANCE,
        FeedforwardFromModel.flywheel(gearbox, FLYWHEEL_MOI)
            .withFeedback(FLYWHEEL_KP, NO_FEEDBACK, NO_FRICTION));
  }

  public static RollerConfig roller() {
    Gearbox gearbox = new Gearbox(DCMotor.getKrakenX60Foc(ONE_MOTOR), ONE_MOTOR, ROLLER_REDUCTION);
    return new RollerConfig(
        "Tunnel",
        motors(CanMotorIds.single(BUS, TUNNEL_ID), gearbox),
        ROLLER_MOI,
        FeedforwardFromModel.flywheel(gearbox, ROLLER_MOI)
            .withFeedback(ROLLER_KP, NO_FEEDBACK, NO_FRICTION));
  }

  private static MotorGroupConfig motors(CanMotorIds ids, Gearbox gearbox) {
    return new MotorGroupConfig(
        ids, gearbox, false, true, new CurrentLimits(STATOR_AMPS, SUPPLY_AMPS));
  }
}
