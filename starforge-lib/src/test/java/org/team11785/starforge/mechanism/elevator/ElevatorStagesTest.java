package org.team11785.starforge.mechanism.elevator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.team11785.starforge.mechanism.ConfigVariants;
import org.team11785.starforge.mechanism.config.LiveGains;
import org.team11785.starforge.mechanism.config.MechanismGains;
import org.team11785.starforge.mechanism.elevator.io.ElevatorIOInputs;
import org.team11785.starforge.mechanism.elevator.io.ElevatorIOSim;
import org.team11785.starforge.mechanism.model.PositionFeedforward;
import org.team11785.starforge.mechanism.sim.SimEnvironment;

class ElevatorStagesTest {
  private static final double EPSILON = 1e-9;
  private static final double LOW_METERS = 0.3;
  private static final double MIDDLE_METERS = 0.8;
  private static final double HIGH_METERS = 1.5;
  private static final int FIRST = 0;
  private static final int SECOND = 1;
  private static final int THIRD = 2;
  private static final int LOOPS = 150;
  private static final double HOLD_VOLTS_TOLERANCE = 0.05;
  private static final double STILL = 0.0;
  private static final double TOO_MANY_STAGE_HEIGHT = 1.6;

  private final ElevatorConfig config = ConfigVariants.stagedElevator();
  private final ElevatorStages stages = config.stages();

  @Test
  void switchesStageAt6328sHeights() {
    assertEquals(FIRST, stages.stageAt(LOW_METERS));
    assertEquals(SECOND, stages.stageAt(ConfigVariants.SECOND_STAGE_METERS));
    assertEquals(SECOND, stages.stageAt(MIDDLE_METERS));
    assertEquals(THIRD, stages.stageAt(ConfigVariants.THIRD_STAGE_METERS));
    assertEquals(THIRD, stages.stageAt(HIGH_METERS));
  }

  @Test
  void slotGainsTakeFeedbackFromTheBaseAndFeedforwardFromTheStage() {
    MechanismGains base = config.gains();
    MechanismGains third = stages.gainsFor(THIRD, base);

    assertEquals(base.kP(), third.kP(), EPSILON);
    assertEquals(base.kV(), third.kV(), EPSILON);
    assertEquals(stages.stage(THIRD).kG(), third.kG(), EPSILON);
    assertEquals(stages.stage(THIRD).kA(), third.kA(), EPSILON);
  }

  @Test
  void singleStageUsesThePlainGains() {
    MechanismGains base = config.gains();
    ElevatorStages single = ElevatorStages.single(0.0, ConfigVariants.FIRST_STAGE_MASS_KG, base);

    assertSame(base, single.gainsFor(FIRST, base));
  }

  @Test
  void feedforwardHoldsWithTheStagesGravity() {
    PositionFeedforward feedforward = stages.feedforward(new LiveGains(config.gains()));

    assertEquals(stages.stage(FIRST).kG(), feedforward.output(LOW_METERS, STILL, STILL), EPSILON);
    assertEquals(stages.stage(THIRD).kG(), feedforward.output(HIGH_METERS, STILL, STILL), EPSILON);
  }

  @Test
  void simulatedElevatorNeedsTheThirdStagesVoltageUpHigh() {
    assertEquals(stages.stage(FIRST).kG(), holdingVolts(LOW_METERS), HOLD_VOLTS_TOLERANCE);
    assertEquals(stages.stage(THIRD).kG(), holdingVolts(HIGH_METERS), HOLD_VOLTS_TOLERANCE);
  }

  @Test
  void moreStagesThanTalonSlotsAreRejected() {
    ElevatorStage stage = stages.stage(FIRST);
    ElevatorStage extra =
        new ElevatorStage(TOO_MANY_STAGE_HEIGHT, stage.movingMassKg(), STILL, STILL, STILL);
    assertThrows(
        IllegalArgumentException.class,
        () -> ElevatorStages.of(stage, stages.stage(SECOND), stages.stage(THIRD), extra));
  }

  private double holdingVolts(double heightMeters) {
    ElevatorIOSim io = new ElevatorIOSim(config, SimEnvironment.nominal());
    ElevatorIOInputs inputs = new ElevatorIOInputs();
    io.runToHeight(heightMeters);
    for (int loop = 0; loop < LOOPS; loop++) {
      io.updateInputs(inputs);
    }
    assertEquals(heightMeters, inputs.positionMeters, config.toleranceMeters());
    return inputs.appliedVolts;
  }
}
