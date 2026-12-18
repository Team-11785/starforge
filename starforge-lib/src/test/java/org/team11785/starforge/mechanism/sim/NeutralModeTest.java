package org.team11785.starforge.mechanism.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.team11785.starforge.mechanism.ConfigVariants;
import org.team11785.starforge.mechanism.MantaLikeConfigs;
import org.team11785.starforge.mechanism.config.ProfileShape;
import org.team11785.starforge.mechanism.elevator.ElevatorConfig;
import org.team11785.starforge.mechanism.elevator.io.ElevatorIOInputs;
import org.team11785.starforge.mechanism.elevator.io.ElevatorIOSim;
import org.team11785.starforge.mechanism.flywheel.io.FlywheelIOInputs;
import org.team11785.starforge.mechanism.flywheel.io.FlywheelIOSim;

class NeutralModeTest {
  private static final double SPIN_RADIANS_PER_SECOND = 400.0;
  private static final double LIFT_METERS = 1.0;
  private static final int LOOPS_PER_SECOND = 50;
  private static final int MOVE_LOOPS = 2 * LOOPS_PER_SECOND;
  private static final int IDLE_LOOPS = LOOPS_PER_SECOND;
  private static final double FRICTION_OVER_GRAVITY = 1.5;
  private static final double HOLD_TOLERANCE_METERS = 1e-6;
  private static final double SLIDE_METERS = 0.01;
  private static final double NO_CURRENT_AMPS = 1e-6;

  @Test
  void coastingFlywheelKeepsSpinningLongerThanABrakedOne() {
    FlywheelIOInputs braked = spinThenStop(true);
    FlywheelIOInputs coasting = spinThenStop(false);

    assertTrue(coasting.velocityRadiansPerSecond > braked.velocityRadiansPerSecond);
    assertEquals(0.0, coasting.statorCurrentAmps, NO_CURRENT_AMPS);
  }

  @Test
  void brakedElevatorWithFrictionHoldsWhereItStopped() {
    ElevatorConfig config = MantaLikeConfigs.elevator(ProfileShape.TRAPEZOID);
    SimFriction friction = new SimFriction(config.gains().kG() * FRICTION_OVER_GRAVITY, 0.0);
    ElevatorIOInputs inputs = new ElevatorIOInputs();
    ElevatorIOSim io =
        new ElevatorIOSim(config, SimEnvironment.nominal(), SimPlantOptions.withFriction(friction));
    io.runToHeight(LIFT_METERS);
    run(io, inputs, MOVE_LOOPS);
    double stoppedAt = inputs.positionMeters;
    io.stop();
    run(io, inputs, IDLE_LOOPS);

    assertEquals(stoppedAt, inputs.positionMeters, HOLD_TOLERANCE_METERS);
  }

  @Test
  void brakedElevatorWithoutFrictionSlidesDown() {
    ElevatorConfig config = MantaLikeConfigs.elevator(ProfileShape.TRAPEZOID);
    ElevatorIOInputs inputs = new ElevatorIOInputs();
    ElevatorIOSim io = new ElevatorIOSim(config, SimEnvironment.nominal());
    io.runToHeight(LIFT_METERS);
    run(io, inputs, MOVE_LOOPS);
    io.stop();
    run(io, inputs, IDLE_LOOPS);

    assertTrue(inputs.positionMeters < LIFT_METERS - SLIDE_METERS);
  }

  private static FlywheelIOInputs spinThenStop(boolean brakeWhenIdle) {
    FlywheelIOSim io =
        new FlywheelIOSim(ConfigVariants.flywheelBraked(brakeWhenIdle), SimEnvironment.nominal());
    FlywheelIOInputs inputs = new FlywheelIOInputs();
    io.runVelocity(SPIN_RADIANS_PER_SECOND);
    for (int loop = 0; loop < MOVE_LOOPS; loop++) {
      io.updateInputs(inputs);
    }
    io.stop();
    for (int loop = 0; loop < IDLE_LOOPS; loop++) {
      io.updateInputs(inputs);
    }
    return inputs;
  }

  private static void run(ElevatorIOSim io, ElevatorIOInputs inputs, int loops) {
    for (int loop = 0; loop < loops; loop++) {
      io.updateInputs(inputs);
    }
  }
}
