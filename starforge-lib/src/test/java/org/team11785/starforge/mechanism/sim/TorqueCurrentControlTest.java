package org.team11785.starforge.mechanism.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;

import edu.wpi.first.math.system.plant.DCMotor;
import org.junit.jupiter.api.Test;
import org.team11785.starforge.mechanism.ConfigVariants;
import org.team11785.starforge.mechanism.config.Gearbox;
import org.team11785.starforge.mechanism.elevator.ElevatorConfig;
import org.team11785.starforge.mechanism.elevator.io.ElevatorIOInputs;
import org.team11785.starforge.mechanism.elevator.io.ElevatorIOSim;

class TorqueCurrentControlTest {
  private static final double DT = 0.001;
  private static final int STEPS = 500;
  private static final int MOTORS = 2;
  private static final double REDUCTION = 4.0;
  private static final double INERTIA = 0.02;
  private static final double AMPS_PER_MOTOR = 20.0;
  private static final double AMPS_TOLERANCE = 1e-9;
  private static final double GOAL_METERS = 1.2;
  private static final int LOOPS = 150;

  @Test
  void statorCurrentFollowsTheRequestAtAnySpeed() {
    SpinningPlant plant =
        new SpinningPlant(
            new Gearbox(DCMotor.getKrakenX60Foc(1), MOTORS, REDUCTION), INERTIA, SimFriction.NONE);
    VoltageControl constantAmps = new VoltageControl();
    constantAmps.setVolts(AMPS_PER_MOTOR);
    TorqueCurrentControl control = new TorqueCurrentControl(constantAmps, plant, MOTORS);
    for (int step = 0; step < STEPS; step++) {
      plant.setInputVolts(control.volts(plant.position(), plant.velocity(), DT));
      assertEquals(AMPS_PER_MOTOR * MOTORS, plant.statorCurrentAmps(), AMPS_TOLERANCE);
      plant.step(DT);
    }
  }

  @Test
  void torqueCurrentElevatorReachesTheGoal() {
    ElevatorConfig config = ConfigVariants.torqueCurrentElevator();
    ElevatorIOSim io = new ElevatorIOSim(config, SimEnvironment.nominal());
    ElevatorIOInputs inputs = new ElevatorIOInputs();
    io.runToHeight(GOAL_METERS);
    for (int loop = 0; loop < LOOPS; loop++) {
      io.updateInputs(inputs);
    }

    assertEquals(GOAL_METERS, inputs.positionMeters, config.toleranceMeters());
  }
}
