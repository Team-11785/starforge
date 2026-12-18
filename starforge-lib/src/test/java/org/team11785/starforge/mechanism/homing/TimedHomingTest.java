package org.team11785.starforge.mechanism.homing;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.team11785.starforge.mechanism.MantaLikeConfigs;
import org.team11785.starforge.mechanism.config.ProfileShape;
import org.team11785.starforge.mechanism.elevator.ElevatorConfig;
import org.team11785.starforge.mechanism.elevator.io.ElevatorIOInputs;
import org.team11785.starforge.mechanism.elevator.io.ElevatorIOSim;
import org.team11785.starforge.mechanism.sim.SimEnvironment;
import org.team11785.starforge.mechanism.sim.SimPlantOptions;

class TimedHomingTest {
  private static final double BOOTED_ABOVE_STOP_METERS = 0.3;
  private static final double HOMING_VOLTS = -1.5;
  private static final double STALL_AMPS = 20.0;
  private static final double STALL_SPEED = 0.01;
  private static final int STALL_LOOPS = 5;
  private static final double LOOP_SECONDS = 0.02;
  private static final double SHORT_TIMEOUT_SECONDS = 0.2;
  private static final double LONG_TIMEOUT_SECONDS = 5.0;
  private static final int MAX_LOOPS = 300;
  private static final double STILL_METERS_PER_SECOND = 0.02;

  private final ElevatorConfig config = MantaLikeConfigs.elevator(ProfileShape.TRAPEZOID);
  private final ElevatorIOSim io =
      new ElevatorIOSim(
          config,
          SimEnvironment.nominal(),
          SimPlantOptions.IDEAL.withBootPositionOffset(BOOTED_ABOVE_STOP_METERS));
  private final ElevatorIOInputs inputs = new ElevatorIOInputs();

  @Test
  void reachesTheStopBeforeALongTimeout() {
    assertEquals(HomingProgress.AT_STOP, runUntilDone(timedHoming(LONG_TIMEOUT_SECONDS)));
  }

  @Test
  void givesUpAndStopsWhenTheTimeoutComesFirst() {
    TimedHoming homing = timedHoming(SHORT_TIMEOUT_SECONDS);
    assertEquals(HomingProgress.TIMED_OUT, runUntilDone(homing));
    homing.finish();
    io.updateInputs(inputs);
    assertEquals(0.0, inputs.appliedVolts, STILL_METERS_PER_SECOND);
  }

  private TimedHoming timedHoming(double timeoutSeconds) {
    return new TimedHoming(
        new SimHomingTarget(io, inputs),
        new HomingSettings(
            HOMING_VOLTS, STALL_AMPS, STALL_SPEED, STALL_LOOPS, config.travel().minimum()),
        timeoutSeconds);
  }

  private HomingProgress runUntilDone(TimedHoming homing) {
    double nowSeconds = 0.0;
    homing.start(nowSeconds);
    HomingProgress progress = HomingProgress.RUNNING;
    for (int loop = 0; loop < MAX_LOOPS && progress == HomingProgress.RUNNING; loop++) {
      io.updateInputs(inputs);
      nowSeconds += LOOP_SECONDS;
      progress = homing.update(nowSeconds);
    }
    return progress;
  }
}
