package org.team11785.starforge.swerve.align;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.wpi.first.math.trajectory.TrapezoidProfile;
import org.junit.jupiter.api.Test;

class DistanceProfileTest {
  private static final double DT_SECONDS = 0.02;
  private static final double START_DISTANCE_METERS = 3.0;
  private static final double EPSILON = 1e-6;

  private final AlignConstraints limits = AlignConstraints.fast();
  private final DistanceProfile profile = new DistanceProfile();

  @Test
  void startsFromTheRobotsSpeedTowardTheGoal() {
    profile.reset(START_DISTANCE_METERS, 1.5, limits);

    assertEquals(-1.5, profile.setpoint().velocity, EPSILON);
  }

  @Test
  void capsAStartingSpeedAboveTheLimit() {
    profile.reset(START_DISTANCE_METERS, 10.0, limits);

    assertEquals(-limits.maxLinearVelocityMetersPerSec(), profile.setpoint().velocity, EPSILON);
  }

  @Test
  void endsAtTheGoalAtRestWithinTheTrapezoidTime() {
    profile.reset(START_DISTANCE_METERS, 0.0, limits);
    double expectedSeconds = trapezoidSeconds(START_DISTANCE_METERS);
    double seconds = 0.0;
    TrapezoidProfile.State state = profile.setpoint();
    while (seconds < expectedSeconds + DT_SECONDS) {
      state = profile.step(DT_SECONDS, limits);
      seconds += DT_SECONDS;
    }
    assertEquals(0.0, state.position, EPSILON);
    assertEquals(0.0, state.velocity, EPSILON);
  }

  @Test
  void neverExceedsTheLimits() {
    profile.reset(START_DISTANCE_METERS, 0.0, limits);
    double lastVelocity = 0.0;
    for (int i = 0; i < 200; i++) {
      TrapezoidProfile.State state = profile.step(DT_SECONDS, limits);
      assertTrue(-state.velocity <= limits.maxLinearVelocityMetersPerSec() + EPSILON);
      double acceleration = Math.abs(state.velocity - lastVelocity) / DT_SECONDS;
      assertTrue(acceleration <= limits.maxLinearAccelerationMetersPerSecSq() + EPSILON);
      lastVelocity = state.velocity;
    }
  }

  @Test
  void switchingToSlowLimitsTakesEffect() {
    profile.reset(START_DISTANCE_METERS, 0.0, limits);
    AlignConstraints slow = AlignConstraints.slow();
    TrapezoidProfile.State state = profile.setpoint();
    for (int i = 0; i < 100; i++) {
      state = profile.step(DT_SECONDS, slow);
    }
    assertTrue(-state.velocity <= slow.maxLinearVelocityMetersPerSec() + EPSILON);
  }

  private double trapezoidSeconds(double distanceMeters) {
    double v = limits.maxLinearVelocityMetersPerSec();
    double a = limits.maxLinearAccelerationMetersPerSecSq();
    double rampDistance = v * v / a;
    if (distanceMeters < rampDistance) {
      return 2.0 * Math.sqrt(distanceMeters / a);
    }
    return 2.0 * v / a + (distanceMeters - rampDistance) / v;
  }
}
