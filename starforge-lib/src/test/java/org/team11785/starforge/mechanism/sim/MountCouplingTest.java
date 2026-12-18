package org.team11785.starforge.mechanism.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.team11785.starforge.mechanism.MantaLikeConfigs;
import org.team11785.starforge.mechanism.config.ProfileShape;
import org.team11785.starforge.mechanism.elevator.io.ElevatorIOInputs;
import org.team11785.starforge.mechanism.elevator.io.ElevatorIOSim;
import org.team11785.starforge.mechanism.pivot.PivotConfig;
import org.team11785.starforge.mechanism.pivot.io.PivotIOInputs;
import org.team11785.starforge.mechanism.pivot.io.PivotIOSim;

/** A pivot feels its mount: tilted by a parent arm, pushed by an accelerating carriage. */
class MountCouplingTest {
  private static final double MASS_KG = 2.0;
  private static final double RADIUS_METERS = 0.2;
  private static final double EPSILON = 1e-9;
  private static final double HORIZONTAL = 0.0;
  private static final double STRAIGHT_UP = Math.PI / 2.0;
  private static final double GOAL_METERS = 1.2;
  private static final double HOLD_RADIANS = 0.0;
  private static final int LOOPS = 100;
  private static final double TWICE = 2.0;

  @Test
  void armOnALevelStillMountFeelsFullGravityAtHorizontal() {
    ArmGravityLoad load = new ArmGravityLoad(MASS_KG, RADIUS_METERS, new StationaryMount());
    assertEquals(
        MASS_KG * RADIUS_METERS * SimGravity.METERS_PER_SECOND_SQUARED,
        load.opposingEffort(HORIZONTAL),
        EPSILON);
  }

  @Test
  void wristOnAnUprightArmFeelsNoGravityAtItsZero() {
    SimPlant uprightArm = new ConstantPositionPlant(STRAIGHT_UP);
    ArmGravityLoad wrist =
        new ArmGravityLoad(
            MASS_KG, RADIUS_METERS, new ArmFrameMotion(uprightArm, new StationaryMount()));
    assertEquals(0.0, wrist.opposingEffort(HORIZONTAL), EPSILON);
  }

  @Test
  void carriageAcceleratingUpAtOneGDoublesTheLoad() {
    MountMotion liftingAtOneG = new ConstantAccelerationMount(SimGravity.METERS_PER_SECOND_SQUARED);
    ArmGravityLoad load = new ArmGravityLoad(MASS_KG, RADIUS_METERS, liftingAtOneG);
    assertEquals(
        TWICE * MASS_KG * RADIUS_METERS * SimGravity.METERS_PER_SECOND_SQUARED,
        load.opposingEffort(HORIZONTAL),
        EPSILON);
  }

  @Test
  void pivotOnAMovingCarriageIsDisturbedButRecovers() {
    PivotConfig pivotConfig = MantaLikeConfigs.pivot(ProfileShape.TRAPEZOID);
    ElevatorIOSim elevator =
        new ElevatorIOSim(
            MantaLikeConfigs.elevator(ProfileShape.TRAPEZOID), SimEnvironment.nominal());
    PivotIOSim riding =
        new PivotIOSim(
            pivotConfig,
            SimEnvironment.nominal(),
            SimPlantOptions.IDEAL,
            elevator.carriageMotion());
    ElevatorIOInputs elevatorInputs = new ElevatorIOInputs();
    PivotIOInputs pivotInputs = new PivotIOInputs();
    riding.runToAngle(HOLD_RADIANS);
    for (int loop = 0; loop < LOOPS; loop++) {
      elevator.updateInputs(elevatorInputs);
      riding.updateInputs(pivotInputs);
    }
    elevator.runToHeight(GOAL_METERS);
    double worstError = 0.0;
    for (int loop = 0; loop < LOOPS; loop++) {
      elevator.updateInputs(elevatorInputs);
      riding.updateInputs(pivotInputs);
      worstError = Math.max(worstError, Math.abs(pivotInputs.positionRadians - HOLD_RADIANS));
    }

    assertTrue(worstError > 0.0);
    assertEquals(HOLD_RADIANS, pivotInputs.positionRadians, pivotConfig.toleranceRadians());
  }
}
