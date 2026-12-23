package org.team11785.starforge.mechanism.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.team11785.starforge.mechanism.MantaLikeConfigs;
import org.team11785.starforge.mechanism.config.ProfileShape;
import org.team11785.starforge.mechanism.elevator.io.ElevatorIOInputs;
import org.team11785.starforge.mechanism.elevator.io.ElevatorIOSim;

class MotorLoadTest {
  private static final double EPSILON = 1e-9;

  private final RecordingBattery battery = new RecordingBattery();
  private final ElevatorIOSim elevator =
      new ElevatorIOSim(
          MantaLikeConfigs.elevator(ProfileShape.TRAPEZOID),
          new SimEnvironment(battery, SimStepping.talonRate()));
  private final ElevatorIOInputs inputs = new ElevatorIOInputs();

  @Test
  void aRestingMechanismTakesNothing() {
    elevator.updateInputs(inputs);
    assertEquals(0.0, battery.load().supplyAmps(), EPSILON);
  }

  @Test
  void climbingTakesTheCurrentOfEveryMotor() {
    elevator.runVoltage(6.0);
    elevator.updateInputs(inputs);

    double motors =
        MantaLikeConfigs.elevator(ProfileShape.TRAPEZOID).motors().gearbox().motorCount();
    assertTrue(battery.load().supplyAmps() > 0.0);
    assertEquals(inputs.supplyCurrentAmps * motors, battery.load().supplyAmps(), EPSILON);
  }
}
