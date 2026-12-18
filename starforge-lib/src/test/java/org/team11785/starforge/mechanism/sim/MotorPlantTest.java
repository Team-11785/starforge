package org.team11785.starforge.mechanism.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.wpi.first.math.system.plant.DCMotor;
import org.junit.jupiter.api.Test;
import org.team11785.starforge.mechanism.config.Gearbox;
import org.team11785.starforge.mechanism.config.MechanismUnits;
import org.team11785.starforge.mechanism.config.SoftLimits;

class MotorPlantTest {
  private static final double DT = 0.001;
  private static final int ONE_SECOND_OF_STEPS = 1000;
  private static final double REDUCTION = 3.0;
  private static final double INERTIA = 0.01;
  private static final double COULOMB_VOLTS = 1.0;
  private static final double BELOW_COULOMB_VOLTS = 0.5;
  private static final double ABOVE_COULOMB_VOLTS = 3.0;
  private static final double VISCOUS_VOLTS_PER_RADIAN_PER_SECOND = 0.02;
  private static final double DRIVE_VOLTS = 6.0;
  private static final double STALL_VOLTS = 2.0;
  private static final double EPSILON = 1e-9;
  private static final double SPEED_TOLERANCE = 0.02;
  private static final double KV_SCALE = 1.25;
  private static final double SAME_INERTIA = 1.0;
  private static final double MISMATCH_TOLERANCE = 0.005;

  private final Gearbox gearbox = new Gearbox(DCMotor.getKrakenX60Foc(1), 1, REDUCTION);

  @Test
  void stictionHoldsUnderTheCoulombVoltage() {
    SpinningPlant plant = new SpinningPlant(gearbox, INERTIA, new SimFriction(COULOMB_VOLTS, 0.0));
    run(plant, BELOW_COULOMB_VOLTS);
    assertEquals(0.0, plant.velocity(), EPSILON);
    assertEquals(0.0, plant.position(), EPSILON);

    run(plant, ABOVE_COULOMB_VOLTS);
    assertTrue(plant.velocity() > 0.0);
  }

  @Test
  void coulombFrictionCostsItsVoltageAtSteadySpeed() {
    SpinningPlant ideal = new SpinningPlant(gearbox, INERTIA, SimFriction.NONE);
    SpinningPlant rubbing =
        new SpinningPlant(gearbox, INERTIA, new SimFriction(COULOMB_VOLTS, 0.0));
    run(ideal, DRIVE_VOLTS - COULOMB_VOLTS);
    run(rubbing, DRIVE_VOLTS);

    assertEquals(ideal.velocity(), rubbing.velocity(), ideal.velocity() * SPEED_TOLERANCE);
  }

  @Test
  void viscousFrictionLowersTheSteadySpeed() {
    SpinningPlant ideal = new SpinningPlant(gearbox, INERTIA, SimFriction.NONE);
    SpinningPlant viscous =
        new SpinningPlant(
            gearbox, INERTIA, new SimFriction(0.0, VISCOUS_VOLTS_PER_RADIAN_PER_SECOND));
    run(ideal, DRIVE_VOLTS);
    run(viscous, DRIVE_VOLTS);

    assertTrue(viscous.velocity() < ideal.velocity());
  }

  @Test
  void frictionStopsACoastingRollerInsteadOfReversingIt() {
    SpinningPlant plant = new SpinningPlant(gearbox, INERTIA, new SimFriction(COULOMB_VOLTS, 0.0));
    run(plant, DRIVE_VOLTS);
    run(plant, 0.0);

    assertEquals(0.0, plant.velocity(), EPSILON);
  }

  @Test
  void currentAtAHardStopIsVoltsOverResistance() {
    MotorPlant plant =
        new MotorPlant(
            gearbox,
            MechanismUnits.rotary(gearbox),
            new ConstantInertia(INERTIA),
            new NoLoad(),
            SimFriction.NONE,
            new SoftLimits(0.0, 1.0),
            0.0);
    run(plant, -STALL_VOLTS);

    assertEquals(0.0, plant.position(), EPSILON);
    assertEquals(-STALL_VOLTS / plant.windingResistanceOhms(), plant.statorCurrentAmps(), EPSILON);
  }

  @Test
  void kVMismatchScalesTheSteadySpeed() {
    double kVScale = KV_SCALE;
    SpinningPlant ideal = new SpinningPlant(gearbox, INERTIA, SimFriction.NONE);
    SpinningPlant slower =
        new SpinningPlant(
            new PlantMismatch(SAME_INERTIA, kVScale).applyTo(gearbox), INERTIA, SimFriction.NONE);
    run(ideal, DRIVE_VOLTS);
    run(slower, DRIVE_VOLTS);

    assertEquals(
        ideal.velocity() / kVScale, slower.velocity(), ideal.velocity() * MISMATCH_TOLERANCE);
  }

  private static void run(SimPlant plant, double volts) {
    for (int step = 0; step < ONE_SECOND_OF_STEPS; step++) {
      plant.setInputVolts(volts);
      plant.step(DT);
    }
  }
}
