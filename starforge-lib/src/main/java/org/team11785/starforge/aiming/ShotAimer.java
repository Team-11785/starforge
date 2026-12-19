package org.team11785.starforge.aiming;

import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.math.kinematics.ChassisSpeeds;
import org.team11785.starforge.aiming.ready.AimOnTarget;
import org.team11785.starforge.aiming.ready.ReadyGateSettings;
import org.team11785.starforge.aiming.ready.ReadyToShootGate;
import org.team11785.starforge.aiming.ready.RobotAcceleration;
import org.team11785.starforge.aiming.ready.ShotBlocker;
import org.team11785.starforge.aiming.ready.ShotConditions;
import org.team11785.starforge.aiming.ready.StandardReadyChecks;

/**
 * The facade a robot calls once per loop while it may shoot: solves the moving shot, fills the
 * ready conditions from the mechanisms, updates the gate and logs everything under {@code Aiming/}.
 * The robot then sends {@link #solution()} to its turret or drive, flywheel and hood, and feeds a
 * piece only while {@link #ready()}.
 */
public class ShotAimer {
  private final ShootOnTheMove solver;
  private final ReadyToShootGate gate;
  private final AimOnTarget aimCheck;
  private final ShotMeasurements measurements;
  private final AimingRecorder recorder;
  private final RobotAcceleration acceleration = new RobotAcceleration();
  private final ShotConditions conditions = new ShotConditions();

  /**
   * @param aimCheck the same aim check the gate uses, read again only to log its tolerance
   */
  public ShotAimer(
      ShootOnTheMove solver,
      ReadyToShootGate gate,
      AimOnTarget aimCheck,
      ShotMeasurements measurements,
      AimingRecorder recorder) {
    this.solver = solver;
    this.gate = gate;
    this.aimCheck = aimCheck;
    this.measurements = measurements;
    this.recorder = recorder;
  }

  /**
   * An aimer with {@link StandardReadyChecks} over the solver's own map and target, logged with
   * AdvantageKit.
   */
  public static ShotAimer standard(
      ShootOnTheMove solver, ReadyGateSettings settings, ShotMeasurements measurements) {
    return standard(solver, settings, measurements, new AdvantageKitAimingRecorder());
  }

  public static ShotAimer standard(
      ShootOnTheMove solver,
      ReadyGateSettings settings,
      ShotMeasurements measurements,
      AimingRecorder recorder) {
    AimOnTarget aim = StandardReadyChecks.aimCheck(settings, solver.target());
    ReadyToShootGate gate =
        new ReadyToShootGate(
            StandardReadyChecks.create(settings, solver.map(), aim), settings.debounceSeconds());
    return new ShotAimer(solver, gate, aim, measurements, recorder);
  }

  public void update(Pose2d robot, ChassisSpeeds fieldSpeeds, double dtSeconds) {
    MovingShotSolution solution = solver.solve(robot, fieldSpeeds);
    fillConditions(solution, robot, fieldSpeeds, dtSeconds);
    gate.update(conditions, dtSeconds);
    recorder.record(
        solution,
        gate,
        conditions,
        AimOnTarget.aimErrorRadians(conditions),
        aimCheck.toleranceRadians(conditions.distanceMeters));
  }

  /** Call when aiming starts, so an old all-clear does not carry over. */
  public void reset() {
    gate.reset();
  }

  public MovingShotSolution solution() {
    return solver.solution();
  }

  public boolean ready() {
    return gate.ready();
  }

  public ShotBlocker blockedBy() {
    return gate.blockedBy();
  }

  public ShotConditions conditions() {
    return conditions;
  }

  private void fillConditions(
      MovingShotSolution solution, Pose2d robot, ChassisSpeeds fieldSpeeds, double dtSeconds) {
    conditions.distanceMeters = solution.distanceMeters();
    conditions.flywheelGoalRadiansPerSecond = solution.flywheelRadiansPerSecond();
    conditions.flywheelRadiansPerSecond = measurements.flywheelRadiansPerSecond();
    conditions.hoodGoalRadians = solution.hoodRadians();
    conditions.hoodRadians = measurements.hoodRadians();
    conditions.aimGoalRadians = solution.fieldHeadingRadians();
    conditions.aimRadians = measurements.aimFieldRadians(robot);
    conditions.robotSpeedMetersPerSec =
        Math.hypot(fieldSpeeds.vxMetersPerSecond, fieldSpeeds.vyMetersPerSecond);
    conditions.robotAccelerationMetersPerSecSquared =
        acceleration.update(
            fieldSpeeds.vxMetersPerSecond, fieldSpeeds.vyMetersPerSecond, dtSeconds);
  }
}
