package org.team11785.starforge.mechanism.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.team11785.starforge.mechanism.ConfigVariants;
import org.team11785.starforge.mechanism.MantaLikeConfigs;
import org.team11785.starforge.mechanism.config.MechanismGains;
import org.team11785.starforge.mechanism.config.ProfileShape;
import org.team11785.starforge.mechanism.elevator.ElevatorConfig;
import org.team11785.starforge.mechanism.elevator.io.ElevatorIOInputs;
import org.team11785.starforge.mechanism.elevator.io.ElevatorIOSim;

/**
 * With friction and a plant that differs from the model, only real feedback gains pass a step: the
 * ideal plant lets a feedforward-only controller pass, the realistic one does not.
 */
class RealisticPlantStepTest {
  private static final double GOAL_METERS = 1.2;
  private static final int LOOPS = 150;
  private static final double COULOMB_VOLTS = 0.3;
  private static final double VISCOUS_VOLTS_PER_METER_PER_SECOND = 0.1;
  private static final double HEAVIER = 1.2;
  private static final double HIGHER_KV = 1.1;
  private static final double NO_FEEDBACK = 0.0;

  private static final SimPlantOptions REALISTIC =
      SimPlantOptions.withFriction(
              new SimFriction(COULOMB_VOLTS, VISCOUS_VOLTS_PER_METER_PER_SECOND))
          .withMismatch(new PlantMismatch(HEAVIER, HIGHER_KV));

  private final ElevatorConfig tuned = MantaLikeConfigs.elevator(ProfileShape.TRAPEZOID);
  private final ElevatorConfig feedforwardOnly = withoutFeedback(tuned);

  @Test
  void idealPlantLetsFeedforwardAlonePass() {
    assertEquals(GOAL_METERS, finalHeight(feedforwardOnly, SimPlantOptions.IDEAL), tolerance());
  }

  @Test
  void realisticPlantFailsWithoutFeedback() {
    assertTrue(Math.abs(finalHeight(feedforwardOnly, REALISTIC) - GOAL_METERS) > tolerance());
  }

  @Test
  void realisticPlantPassesWithTheTunedGains() {
    assertEquals(GOAL_METERS, finalHeight(tuned, REALISTIC), tolerance());
  }

  @Test
  void realisticOptionsAreDeterministic() {
    assertEquals(finalHeight(tuned, REALISTIC), finalHeight(tuned, REALISTIC));
  }

  private double tolerance() {
    return tuned.toleranceMeters();
  }

  private static double finalHeight(ElevatorConfig config, SimPlantOptions options) {
    ElevatorIOSim io = new ElevatorIOSim(config, SimEnvironment.nominal(), options);
    ElevatorIOInputs inputs = new ElevatorIOInputs();
    io.runToHeight(GOAL_METERS);
    for (int loop = 0; loop < LOOPS; loop++) {
      io.updateInputs(inputs);
    }
    return inputs.positionMeters;
  }

  private static ElevatorConfig withoutFeedback(ElevatorConfig config) {
    MechanismGains gains = config.gains();
    return ConfigVariants.elevatorWithGains(
        new MechanismGains(
            NO_FEEDBACK, NO_FEEDBACK, gains.kS(), gains.kG(), gains.kV(), gains.kA()));
  }
}
