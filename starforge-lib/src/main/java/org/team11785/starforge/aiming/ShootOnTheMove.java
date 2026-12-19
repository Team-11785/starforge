package org.team11785.starforge.aiming;

import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.math.geometry.Translation2d;
import edu.wpi.first.math.kinematics.ChassisSpeeds;

/**
 * Aims a moving robot. A piece leaves with the launcher's own velocity, so in its time of flight t
 * it drifts by v·t. Aiming at the virtual target {@code target − v·t(d)}, where d is the distance
 * to that virtual target, cancels the drift; because t depends on d, the virtual target is refined
 * until it moves less than the convergence distance. The launcher's velocity includes ω × r when it
 * sits off the robot's center. Plain math, no robot needed.
 */
public class ShootOnTheMove {
  private static final double NO_TURN_RATE = 0.0;
  private static final double AT_THE_LAUNCHER = 0.0;
  private static final double SLOPE_STEP_METERS = 0.01;
  private static final double UNIT = 1.0;
  private static final double BOTH_SIDES = 2.0;

  private final ShotMap map;
  private final ShotTarget target;
  private final double launcherOnRobotX;
  private final double launcherOnRobotY;
  private final VirtualTargetSettings settings;
  private final MovingShotSolution solution = new MovingShotSolution();
  private double launcherVelocityX;
  private double launcherVelocityY;

  /**
   * @param launcherOnRobot the turret axis, or the shooter's exit for a fixed shooter, from the
   *     robot's center
   */
  public ShootOnTheMove(
      ShotMap map,
      ShotTarget target,
      Translation2d launcherOnRobot,
      VirtualTargetSettings settings) {
    this.map = map;
    this.target = target;
    launcherOnRobotX = launcherOnRobot.getX();
    launcherOnRobotY = launcherOnRobot.getY();
    this.settings = settings;
  }

  /**
   * @param robot the robot's field pose
   * @param fieldSpeeds the robot's field-relative velocity
   * @return the shot for this loop; the same object every call
   */
  public MovingShotSolution solve(Pose2d robot, ChassisSpeeds fieldSpeeds) {
    placeLauncher(robot, fieldSpeeds);
    findVirtualTarget();
    aimAtVirtualTarget();
    readShotMap();
    return solution;
  }

  public MovingShotSolution solution() {
    return solution;
  }

  public ShotMap map() {
    return map;
  }

  public ShotTarget target() {
    return target;
  }

  private void placeLauncher(Pose2d robot, ChassisSpeeds fieldSpeeds) {
    double cos = robot.getRotation().getCos();
    double sin = robot.getRotation().getSin();
    double offsetX = cos * launcherOnRobotX - sin * launcherOnRobotY;
    double offsetY = sin * launcherOnRobotX + cos * launcherOnRobotY;
    double omega = fieldSpeeds.omegaRadiansPerSecond;
    solution.setLauncher(robot.getX() + offsetX, robot.getY() + offsetY);
    launcherVelocityX = fieldSpeeds.vxMetersPerSecond - omega * offsetY;
    launcherVelocityY = fieldSpeeds.vyMetersPerSecond + omega * offsetX;
  }

  private void findVirtualTarget() {
    double targetX = target.center().getX();
    double targetY = target.center().getY();
    double virtualX = targetX;
    double virtualY = targetY;
    int iteration = 0;
    boolean converged = false;
    while (iteration < settings.maxIterations() && !converged) {
      double flightSeconds = map.timeOfFlightSeconds(distanceFromLauncher(virtualX, virtualY));
      double nextX = targetX - launcherVelocityX * flightSeconds;
      double nextY = targetY - launcherVelocityY * flightSeconds;
      converged = Math.hypot(nextX - virtualX, nextY - virtualY) <= settings.convergenceMeters();
      virtualX = nextX;
      virtualY = nextY;
      iteration++;
    }
    solution.setVirtualTarget(virtualX, virtualY, iteration, converged);
  }

  /**
   * The heading rate is d/dt atan2(dy, dx). The line of sight r = virtual − launcher changes at
   * −v·(1 + t′·ḋ): the launcher moves at v, and the virtual target moves too because the flight
   * time t changes with the distance d, which changes at ḋ = −(û·v) / (1 + t′·(û·v)). So the rate
   * is (dy·vx − dx·vy)·(1 + t′·ḋ) / d².
   */
  private void aimAtVirtualTarget() {
    double dx = solution.virtualTargetX() - solution.launcherX();
    double dy = solution.virtualTargetY() - solution.launcherY();
    double distance = Math.hypot(dx, dy);
    double headingRate = distance > AT_THE_LAUNCHER ? headingRate(dx, dy, distance) : NO_TURN_RATE;
    solution.setAim(distance, Math.atan2(dy, dx), headingRate);
  }

  private double headingRate(double dx, double dy, double distance) {
    double closingSpeed = (dx * launcherVelocityX + dy * launcherVelocityY) / distance;
    double flightTimeSlope = flightTimeSlope(distance);
    double distanceRate = -closingSpeed / (UNIT + flightTimeSlope * closingSpeed);
    double virtualTargetFactor = UNIT + flightTimeSlope * distanceRate;
    return (dy * launcherVelocityX - dx * launcherVelocityY)
        * virtualTargetFactor
        / (distance * distance);
  }

  /** dt/dd of the shot map by a central difference. */
  private double flightTimeSlope(double distance) {
    double later = map.timeOfFlightSeconds(distance + SLOPE_STEP_METERS);
    double earlier = map.timeOfFlightSeconds(distance - SLOPE_STEP_METERS);
    return (later - earlier) / (BOTH_SIDES * SLOPE_STEP_METERS);
  }

  private void readShotMap() {
    double distance = solution.distanceMeters();
    solution.setShot(
        map.flywheelRadiansPerSecond(distance),
        map.hoodRadians(distance),
        map.timeOfFlightSeconds(distance));
  }

  private double distanceFromLauncher(double x, double y) {
    return Math.hypot(x - solution.launcherX(), y - solution.launcherY());
  }
}
