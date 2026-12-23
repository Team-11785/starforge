package org.team11785.starforge.swerve.setpoint;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.math.geometry.Translation2d;
import org.wpilib.math.kinematics.ChassisVelocities;

class GripLimitedSetpointsTest {
  private static final double LOOP_SECONDS = 0.02;
  private static final double MAX_ACCELERATION = 10.0;
  private static final double MAX_STEP = MAX_ACCELERATION * LOOP_SECONDS;
  private static final double TOP_SPEED = 5.0;
  private static final double MOTOR_TIME_CONSTANT = 0.1;
  private static final double HALF_BASE_METERS = 0.3;
  private static final double EPSILON = 1e-9;
  private static final int ONE_SECOND_OF_LOOPS = 50;
  private static final ChassisVelocities STOPPED = new ChassisVelocities();

  private static final Translation2d[] MODULES = {
    new Translation2d(HALF_BASE_METERS, HALF_BASE_METERS),
    new Translation2d(HALF_BASE_METERS, -HALF_BASE_METERS),
    new Translation2d(-HALF_BASE_METERS, HALF_BASE_METERS),
    new Translation2d(-HALF_BASE_METERS, -HALF_BASE_METERS)
  };

  private final GripLimitedSetpoints planner =
      new GripLimitedSetpoints(
          MODULES, new WheelLimits(MAX_ACCELERATION, TOP_SPEED, MOTOR_TIME_CONSTANT));

  @Test
  void aSmallChangeIsReachedAtOnce() {
    ChassisVelocities wanted = new ChassisVelocities(0.1, 0.0, 0.0);
    assertEquals(wanted, planner.plan(STOPPED, wanted, LOOP_SECONDS).velocities());
  }

  @Test
  void aBigChangeTakesOneStepStraightTowardTheRequest() {
    DriveSetpoint setpoint =
        planner.plan(STOPPED, new ChassisVelocities(3.0, 4.0, 0.0), LOOP_SECONDS);
    assertEquals(MAX_STEP * 0.6, setpoint.velocities().vx, EPSILON);
    assertEquals(MAX_STEP * 0.8, setpoint.velocities().vy, EPSILON);
    assertEquals(MAX_ACCELERATION * 0.6, setpoint.accelerations().ax, EPSILON);
    assertEquals(MAX_ACCELERATION * 0.8, setpoint.accelerations().ay, EPSILON);
  }

  @Test
  void turningUsesTheSameGripAsDriving() {
    DriveSetpoint setpoint =
        planner.plan(STOPPED, new ChassisVelocities(4.0, 0.0, 10.0), LOOP_SECONDS);
    assertEquals(MAX_STEP, fastestWheel(setpoint.velocities()), EPSILON);
    assertEquals(2.5, setpoint.velocities().omega / setpoint.velocities().vx, EPSILON);
  }

  @Test
  void brakingIsLimitedToo() {
    ChassisVelocities driving = new ChassisVelocities(4.0, 0.0, 0.0);
    DriveSetpoint setpoint = planner.plan(driving, STOPPED, LOOP_SECONDS);
    assertEquals(4.0 - MAX_STEP, setpoint.velocities().vx, EPSILON);
    assertEquals(-MAX_ACCELERATION, setpoint.accelerations().ax, EPSILON);
  }

  @Test
  void nearTopSpeedTheMotorsSetThePace() {
    ChassisVelocities driving = new ChassisVelocities(4.5, 0.0, 0.0);
    DriveSetpoint setpoint =
        planner.plan(driving, new ChassisVelocities(5.0, 0.0, 0.0), LOOP_SECONDS);
    assertEquals(5.0, setpoint.accelerations().ax, EPSILON);
  }

  @Test
  void atTopSpeedTheRobotCanStillTurnAside() {
    ChassisVelocities driving = new ChassisVelocities(TOP_SPEED, 0.0, 0.0);
    DriveSetpoint setpoint =
        planner.plan(driving, new ChassisVelocities(0.0, TOP_SPEED, 0.0), LOOP_SECONDS);
    assertEquals(
        MAX_ACCELERATION,
        Math.hypot(setpoint.accelerations().ax, setpoint.accelerations().ay),
        EPSILON);
  }

  @Test
  void topSpeedWithASpinIsReachedInTheEnd() {
    ChassisVelocities velocity = new ChassisVelocities(TOP_SPEED, 0.0, 0.0);
    double omega = 4.0;
    double forward = TOP_SPEED - 2.0 * omega * HALF_BASE_METERS;
    for (int i = 0; i < ONE_SECOND_OF_LOOPS; i++) {
      Rotation2d heading = Rotation2d.fromRadians(velocity.omega * LOOP_SECONDS);
      ChassisVelocities wanted = new ChassisVelocities(forward, 0.0, omega);
      velocity = planner.plan(velocity, wanted.toRobotRelative(heading), LOOP_SECONDS).velocities();
      velocity = velocity.toFieldRelative(heading);
    }
    assertEquals(omega, velocity.omega, 0.01);
    assertEquals(forward, velocity.vx, 0.01);
  }

  /** The request turns in the robot's frame, but nothing pushes the robot across the field. */
  @Test
  void aSteadyFieldMotionWhileSpinningNeedsNoAcceleration() {
    double omega = 6.0;
    ChassisVelocities previous = new ChassisVelocities(4.0, 0.0, omega);
    ChassisVelocities wanted =
        previous.toRobotRelative(Rotation2d.fromRadians(omega * LOOP_SECONDS));
    DriveSetpoint setpoint = planner.plan(previous, wanted, LOOP_SECONDS);
    assertEquals(wanted.vy, setpoint.velocities().vy, EPSILON);
    assertEquals(0.0, setpoint.accelerations().ay, EPSILON);
    assertTrue(wanted.vy < -MAX_STEP);
  }

  @Test
  void immediateSetpointsChangeNothing() {
    ChassisVelocities wanted = new ChassisVelocities(4.0, 1.0, 3.0);
    DriveSetpoint setpoint = new ImmediateSetpoints().plan(STOPPED, wanted, LOOP_SECONDS);
    assertEquals(wanted, setpoint.velocities());
    assertEquals(0.0, setpoint.accelerations().ax, EPSILON);
  }

  private static double fastestWheel(ChassisVelocities velocities) {
    double fastest = 0.0;
    for (Translation2d module : MODULES) {
      double x = velocities.vx - velocities.omega * module.getY();
      double y = velocities.vy + velocities.omega * module.getX();
      fastest = Math.max(fastest, Math.hypot(x, y));
    }
    return fastest;
  }
}
