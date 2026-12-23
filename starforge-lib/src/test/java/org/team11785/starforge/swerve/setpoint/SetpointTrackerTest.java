package org.team11785.starforge.swerve.setpoint;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.team11785.starforge.swerve.DriveConfig;
import org.wpilib.math.geometry.Translation2d;
import org.wpilib.math.kinematics.ChassisVelocities;

class SetpointTrackerTest {
  private static final double LOOP_SECONDS = 0.02;
  private static final double TOP_SPEED = 4.5;
  private static final double GRIP = 10.0;
  private static final int ONE_SECOND_OF_LOOPS = 50;
  private static final ChassisVelocities STILL = new ChassisVelocities();
  private static final ChassisVelocities FORWARD = new ChassisVelocities(TOP_SPEED, 0.0, 0.0);
  private static final Translation2d[] MODULES = {
    new Translation2d(0.3, 0.3),
    new Translation2d(0.3, -0.3),
    new Translation2d(-0.3, 0.3),
    new Translation2d(-0.3, -0.3)
  };

  private final SetpointTracker tracker =
      new SetpointTracker(
          new GripLimitedSetpoints(MODULES, new WheelLimits(GRIP, TOP_SPEED, 0.1)),
          new DriveConfig(MODULES, 0.05, 6.0, 80.0, TOP_SPEED));

  @Test
  void stoppingTakesManyLoopsAndThenIsExactlyStill() {
    ChassisVelocities velocity = new ChassisVelocities(3.0, 0.0, 1.0);
    int loops = 0;
    while (!tracker.isStopped() && loops < ONE_SECOND_OF_LOOPS) {
      velocity = tracker.next(velocity, STILL, LOOP_SECONDS).velocities();
      loops++;
    }
    assertTrue(tracker.isStopped());
    assertTrue(loops > 10);
    assertEquals(0.0, tracker.next(STILL, STILL, LOOP_SECONDS).accelerations().ax);
  }

  @Test
  void aPinnedRobotBacksUpAsSoonAsAsked() {
    for (int i = 0; i < ONE_SECOND_OF_LOOPS; i++) {
      tracker.next(STILL, FORWARD, LOOP_SECONDS);
    }
    double seconds = 0.0;
    while (tracker.next(STILL, FORWARD.unaryMinus(), LOOP_SECONDS).velocities().vx > 0.0) {
      seconds += LOOP_SECONDS;
    }
    assertTrue(seconds < 0.2, "" + seconds);
  }

  @Test
  void aPinnedRobotStillPushes() {
    ChassisVelocities velocity = STILL;
    for (int i = 0; i < ONE_SECOND_OF_LOOPS; i++) {
      velocity = tracker.next(STILL, FORWARD, LOOP_SECONDS).velocities();
    }
    assertTrue(velocity.vx >= SetpointTracker.MOST_AHEAD_METERS_PER_SEC);
  }

  @Test
  void notANumberStopsTheRobotAndIsForgotten() {
    tracker.next(FORWARD, FORWARD, LOOP_SECONDS);
    ChassisVelocities broken = new ChassisVelocities(0.0, 0.0, Double.NaN);
    double braking = tracker.next(FORWARD, broken, LOOP_SECONDS).velocities().vx;
    assertTrue(braking < TOP_SPEED);
    assertTrue(tracker.next(FORWARD, FORWARD, LOOP_SECONDS).velocities().vx > 0.0);
  }

  @Test
  void afterAReleaseItStartsFromTheRealMotion() {
    tracker.next(STILL, STILL, LOOP_SECONDS);
    tracker.release();
    assertFalse(tracker.isStopped());
    assertEquals(TOP_SPEED, tracker.next(FORWARD, FORWARD, LOOP_SECONDS).velocities().vx, 1e-9);
  }

  @Test
  void requestsAreScaledToTheTopSpeed() {
    ChassisVelocities tooFast = new ChassisVelocities(9.0, 0.0, 0.0);
    assertEquals(TOP_SPEED, tracker.next(FORWARD, tooFast, LOOP_SECONDS).velocities().vx, 1e-9);
  }
}
