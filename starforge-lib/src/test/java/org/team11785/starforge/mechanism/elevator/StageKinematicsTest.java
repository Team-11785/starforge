package org.team11785.starforge.mechanism.elevator;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

import org.junit.jupiter.api.Test;
import org.wpilib.math.util.UnitConversions;

class StageKinematicsTest {
  private static final double EPSILON = 1e-12;
  private static final int TWO_STAGES = 2;
  private static final double CARRIAGE_TRAVEL = 1.2;
  private static final double FIRST_STAGE_HEIGHT = UnitConversions.inchesToMeters(34.96875);
  private static final double STAGE_HEIGHT = UnitConversions.inchesToMeters(34.0);
  private static final double STAGE_THICKNESS = UnitConversions.inchesToMeters(1.0);
  private static final double DISPENSER_TO_TOP = UnitConversions.inchesToMeters(5.512529);
  private static final double DISPENSER_TO_BOTTOM = UnitConversions.inchesToMeters(7.25);
  private static final double STAGE_TO_STAGE = UnitConversions.inchesToMeters(8.0);
  private static final double TWICE = 2.0;
  private static final double LOW_TRAVEL = 0.1;
  private static final double HIGH_TRAVEL = 1.8;

  @Test
  void cascadeStagesMoveAtFixedFractions() {
    double[] travels = new double[TWO_STAGES];
    new CascadeStages(TWO_STAGES).fillStageTravels(CARRIAGE_TRAVEL, travels);

    assertArrayEquals(new double[] {0.8, 0.4}, travels, EPSILON);
  }

  @Test
  void continuousStagesMatchMantasVisualizer() {
    ContinuousStages stages = mantaStages();
    for (double carriage : new double[] {0.0, LOW_TRAVEL, CARRIAGE_TRAVEL, HIGH_TRAVEL}) {
      double[] travels = new double[TWO_STAGES];
      stages.fillStageTravels(carriage, travels);

      assertArrayEquals(mantaFormula(carriage), travels, EPSILON);
    }
  }

  /** 6328's SuperstructureVisualizer, written out as they wrote it. */
  private static double[] mantaFormula(double elevatorHeight) {
    double heightFromBottom =
        elevatorHeight + DISPENSER_TO_BOTTOM + DISPENSER_TO_TOP + STAGE_THICKNESS * TWICE;
    double firstStage =
        Math.max(heightFromBottom - FIRST_STAGE_HEIGHT - STAGE_THICKNESS, STAGE_THICKNESS);
    double secondStage = Math.max(firstStage - STAGE_HEIGHT + STAGE_TO_STAGE, 0.0);
    return new double[] {firstStage, secondStage};
  }

  private static ContinuousStages mantaStages() {
    double carriageLength = DISPENSER_TO_BOTTOM + DISPENSER_TO_TOP + STAGE_THICKNESS * TWICE;
    return new ContinuousStages(
        new StagePickup(carriageLength - FIRST_STAGE_HEIGHT - STAGE_THICKNESS, STAGE_THICKNESS),
        new StagePickup(STAGE_TO_STAGE - STAGE_HEIGHT, 0.0));
  }
}
