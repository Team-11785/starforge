package org.team11785.starforge.mechanism.voltagetest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.team11785.starforge.mechanism.MantaLikeConfigs;
import org.team11785.starforge.mechanism.config.ProfileShape;
import org.team11785.starforge.mechanism.config.SoftLimits;
import org.team11785.starforge.mechanism.elevator.ElevatorConfig;
import org.team11785.starforge.mechanism.sim.SimFriction;
import org.team11785.starforge.mechanism.sim.SimPlantOptions;

class VoltagePassTest {
  private static final double DT_SECONDS = 0.02;
  private static final double END_MARGIN_METERS = 0.1;
  private static final double BRAKING_SECONDS = 0.1;
  private static final double MAX_PASS_SECONDS = 10.0;
  private static final int SETTLE_LOOPS = 150;
  private static final int COAST_LOOPS = 25;
  private static final double CROSSED_SHARE = 0.6;

  private final ElevatorConfig config = MantaLikeConfigs.elevator(ProfileShape.TRAPEZOID);
  private final SimulatedElevator elevator =
      new SimulatedElevator(config, SimPlantOptions.withFriction(new SimFriction(0.2, 0.05)));

  @ParameterizedTest
  @CsvSource({
    "FORWARD, 0.5, 0",
    "REVERSE, 0.5, 0",
    "FORWARD, 0, 3",
    "REVERSE, 0, 3",
    "FORWARD, 0, 6",
    "REVERSE, 0, 6"
  })
  void aPassCrossesTheTravelAndStopsBeforeTheEnd(
      TestDirection direction, double rampRate, double stepVolts) {
    VoltageShape shape = rampRate > 0 ? new VoltageRamp(rampRate) : new VoltageStep(stepVolts);
    double start = direction.startOf(config.travel(), END_MARGIN_METERS);
    elevator.moveTo(start, SETTLE_LOOPS);

    double farthest = run(new VoltagePass(elevator, shape, direction, settings()), direction);

    SoftLimits travel = config.travel();
    double length = travel.maximum() - travel.minimum();
    assertTrue(direction.signed(farthest - start) > CROSSED_SHARE * length, "went " + farthest);
    assertTrue(direction.roomLeft(travel, farthest) > 0.0, "hit the end at " + farthest);
  }

  @Test
  void aFreeSpinningMechanismRunsForTheWholePass() {
    VoltagePass pass =
        new VoltagePass(new FreeSpinner(), new VoltageStep(3.0), TestDirection.REVERSE, settings());

    assertTrue(!pass.isFinished(MAX_PASS_SECONDS - DT_SECONDS));
    assertTrue(pass.isFinished(MAX_PASS_SECONDS));
  }

  @Test
  void theNameSaysWhatIsRunning() {
    assertEquals(
        "RampReverse",
        new VoltagePass(elevator, new VoltageRamp(1.0), TestDirection.REVERSE, settings()).name());
  }

  /** Runs the pass, then lets it coast to a stop; returns the farthest it got. */
  private double run(VoltagePass pass, TestDirection direction) {
    double seconds = 0.0;
    while (!pass.isFinished(seconds)) {
      pass.push(seconds);
      elevator.step();
      seconds += DT_SECONDS;
    }
    assertTrue(seconds < MAX_PASS_SECONDS, "never got there");
    elevator.stop();
    double farthest = elevator.testPosition();
    for (int i = 0; i < COAST_LOOPS; i++) {
      elevator.step();
      farthest = farther(direction, farthest, elevator.testPosition());
    }
    return farthest;
  }

  private static double farther(TestDirection direction, double a, double b) {
    return direction.signed(b - a) > 0.0 ? b : a;
  }

  private static VoltageTestSettings settings() {
    return new VoltageTestSettings(0.5, 3.0, END_MARGIN_METERS, BRAKING_SECONDS, MAX_PASS_SECONDS);
  }
}
