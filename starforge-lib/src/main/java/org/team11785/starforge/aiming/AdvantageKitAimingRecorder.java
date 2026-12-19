package org.team11785.starforge.aiming;

import org.littletonrobotics.junction.Logger;
import org.team11785.starforge.aiming.ready.ReadyToShootGate;
import org.team11785.starforge.aiming.ready.ShotConditions;

/**
 * Logs aiming under {@code Aiming/}: {@code Solution/*}, {@code VirtualTarget/*}, {@code Ready},
 * {@code BlockedBy} and {@code Conditions/*}. Plain numbers, so nothing is allocated per loop.
 */
public class AdvantageKitAimingRecorder implements AimingRecorder {
  private static final String DISTANCE = "Aiming/Solution/DistanceMeters";
  private static final String HEADING = "Aiming/Solution/FieldHeadingRadians";
  private static final String HEADING_RATE = "Aiming/Solution/HeadingRateRadPerSec";
  private static final String FLYWHEEL = "Aiming/Solution/FlywheelRadPerSec";
  private static final String HOOD = "Aiming/Solution/HoodRadians";
  private static final String FLIGHT_TIME = "Aiming/Solution/TimeOfFlightSeconds";
  private static final String ITERATIONS = "Aiming/Solution/Iterations";
  private static final String CONVERGED = "Aiming/Solution/Converged";
  private static final String VIRTUAL_X = "Aiming/VirtualTarget/XMeters";
  private static final String VIRTUAL_Y = "Aiming/VirtualTarget/YMeters";
  private static final String READY = "Aiming/Ready";
  private static final String BLOCKED_BY = "Aiming/BlockedBy";
  private static final String AIM_ERROR = "Aiming/Conditions/AimErrorRadians";
  private static final String AIM_TOLERANCE = "Aiming/Conditions/AimToleranceRadians";
  private static final String ROBOT_SPEED = "Aiming/Conditions/RobotSpeedMetersPerSec";
  private static final String ROBOT_ACCELERATION =
      "Aiming/Conditions/RobotAccelerationMetersPerSecSq";

  @Override
  public void record(
      MovingShotSolution solution,
      ReadyToShootGate gate,
      ShotConditions conditions,
      double aimErrorRadians,
      double aimToleranceRadians) {
    writeSolution(solution);
    writeReady(gate, conditions, aimErrorRadians, aimToleranceRadians);
  }

  private static void writeSolution(MovingShotSolution solution) {
    Logger.recordOutput(DISTANCE, solution.distanceMeters());
    Logger.recordOutput(HEADING, solution.fieldHeadingRadians());
    Logger.recordOutput(HEADING_RATE, solution.headingRateRadPerSec());
    Logger.recordOutput(FLYWHEEL, solution.flywheelRadiansPerSecond());
    Logger.recordOutput(HOOD, solution.hoodRadians());
    Logger.recordOutput(FLIGHT_TIME, solution.timeOfFlightSeconds());
    Logger.recordOutput(ITERATIONS, solution.iterations());
    Logger.recordOutput(CONVERGED, solution.converged());
    Logger.recordOutput(VIRTUAL_X, solution.virtualTargetX());
    Logger.recordOutput(VIRTUAL_Y, solution.virtualTargetY());
  }

  private static void writeReady(
      ReadyToShootGate gate,
      ShotConditions conditions,
      double aimErrorRadians,
      double aimToleranceRadians) {
    Logger.recordOutput(READY, gate.ready());
    Logger.recordOutput(BLOCKED_BY, gate.blockedBy().name());
    Logger.recordOutput(AIM_ERROR, aimErrorRadians);
    Logger.recordOutput(AIM_TOLERANCE, aimToleranceRadians);
    Logger.recordOutput(ROBOT_SPEED, conditions.robotSpeedMetersPerSec);
    Logger.recordOutput(ROBOT_ACCELERATION, conditions.robotAccelerationMetersPerSecSquared);
  }
}
