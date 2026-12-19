package org.team11785.starforge.mechanism.turret;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.team11785.starforge.mechanism.sim.SimEnvironment;
import org.team11785.starforge.mechanism.turret.io.TurretIOInputs;
import org.team11785.starforge.mechanism.turret.io.TurretIOSim;
import org.team11785.starforge.tuning.LinearError;
import org.team11785.starforge.tuning.StepResponse;
import org.team11785.starforge.tuning.StepResponseTracker;

/**
 * The turret's step test on the plain-Java sim, graded the way {@code MechanismStepTest} grades a
 * robot run, plus tracking a field direction while the robot spins.
 */
class TurretIOSimTest {
  private static final double LOOP_SECONDS = 0.02;
  private static final double STEP_RADIANS = Math.toRadians(90.0);
  private static final double START_RADIANS = 0.0;
  private static final double MAX_SETTLE_SECONDS = 0.6;
  private static final double MAX_OVERSHOOT_RADIANS = Math.toRadians(2.0);
  private static final int STEP_LOOPS = 50;
  private static final int SETTLE_LOOPS = 50;
  private static final int SPIN_LOOPS = 100;
  private static final double ROBOT_SPIN_RAD_PER_SEC = 2.0;
  private static final double FIELD_DIRECTION = Math.toRadians(45.0);
  private static final double NO_RATE = 0.0;
  private static final double MAX_TRACKING_ERROR_RADIANS = Math.toRadians(1.5);
  private static final double OVERRUN_RADIANS = Math.toRadians(1.0);
  private static final double FULL_VOLTS = 12.0;

  private final TurretConfig config = TurretTestConfigs.turret();
  private final TurretIOSim io = new TurretIOSim(config, SimEnvironment.nominal());
  private final TurretIOInputs inputs = new TurretIOInputs();
  private final TurretFrame frame = new TurretFrame(config.mountYawRadians());

  @Test
  void ninetyDegreeStepPassesTheStepTest() {
    StepResponseTracker tracker =
        new StepResponseTracker(
            START_RADIANS, STEP_RADIANS, TurretTestConfigs.TOLERANCE_RADIANS, new LinearError());
    io.runToAngle(STEP_RADIANS);
    for (int loop = 1; loop <= STEP_LOOPS; loop++) {
      io.updateInputs(inputs);
      tracker.addSample(loop * LOOP_SECONDS, inputs.positionRadians);
    }

    StepResponse response = tracker.response();
    assertTrue(
        response.passes(MAX_SETTLE_SECONDS, MAX_OVERSHOOT_RADIANS), "step: " + response.toString());
  }

  @Test
  void holdsAFieldDirectionWhileTheRobotSpins() {
    double maxError = trackSpinningRobot(true);

    assertTrue(maxError < MAX_TRACKING_ERROR_RADIANS, "max error " + Math.toDegrees(maxError));
  }

  @Test
  void theSpinFeedforwardCutsTheTrackingError() {
    double withFeedforward = trackSpinningRobot(true);
    double withoutFeedforward = trackSpinningRobot(false);

    assertTrue(withFeedforward < withoutFeedforward / 2.0);
  }

  @Test
  void theCableWrapStopsFullVoltage() {
    io.runVoltage(FULL_VOLTS);
    run(SPIN_LOOPS);

    assertTrue(inputs.positionRadians <= config.cableWrap().maximum() + OVERRUN_RADIANS);
  }

  /**
   * Starts on target, then spins the robot at a steady rate and tracks the field direction.
   *
   * @return the largest field-angle error once settled, in radians
   */
  private double trackSpinningRobot(boolean feedForwardTheSpin) {
    TurretIOSim tracked = new TurretIOSim(config, SimEnvironment.nominal());
    TurretIOInputs state = new TurretIOInputs();
    TurretGoalSelector selector = new TurretGoalSelector(config.cableWrap());
    double heading = 0.0;
    tracked.runToAngle(FIELD_DIRECTION);
    for (int loop = 0; loop < SETTLE_LOOPS; loop++) {
      tracked.updateInputs(state);
    }
    double maxError = 0.0;
    for (int loop = 0; loop < SPIN_LOOPS; loop++) {
      heading += ROBOT_SPIN_RAD_PER_SEC * LOOP_SECONDS;
      double goal =
          selector.select(frame.turretAngleFor(FIELD_DIRECTION, heading), state.positionRadians);
      double rate =
          feedForwardTheSpin ? frame.turretRateFor(NO_RATE, ROBOT_SPIN_RAD_PER_SEC) : NO_RATE;
      tracked.trackAngle(goal, rate);
      tracked.updateInputs(state);
      double error = Math.abs(frame.fieldAngleOf(state.positionRadians, heading) - FIELD_DIRECTION);
      maxError = loop >= SETTLE_LOOPS / 2 ? Math.max(maxError, error) : maxError;
    }
    return maxError;
  }

  private void run(int loops) {
    for (int loop = 0; loop < loops; loop++) {
      io.updateInputs(inputs);
    }
  }

  @Test
  void bootsAtTheStartingAngle() {
    run(1);

    assertEquals(config.startingAngleRadians(), inputs.positionRadians, OVERRUN_RADIANS);
  }
}
