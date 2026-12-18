package org.team11785.starforge.mechanism.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.wpi.first.math.system.plant.DCMotor;
import org.junit.jupiter.api.Test;
import org.team11785.starforge.mechanism.config.CurrentLimits;
import org.team11785.starforge.mechanism.config.Gearbox;

/** 6328's supply limit: 80 A, dropping to 40 A once it has been limiting for 1.5 s. */
class SupplyCurrentClampTest {
  private static final double STATOR_AMPS = 120.0;
  private static final double SUPPLY_AMPS = 80.0;
  private static final double LOWER_AMPS = 40.0;
  private static final double LOWER_TIME_SECONDS = 1.5;
  private static final double BATTERY_VOLTS = 12.0;
  private static final double DT = 0.001;
  private static final int JUST_UNDER_LOWER_TIME_STEPS = 1490;
  private static final int PAST_LOWER_TIME_STEPS = 20;
  private static final int MOTORS = 2;
  private static final double REDUCTION = 5.0;
  private static final double INERTIA = 0.01;
  private static final double SPIN_VOLTS = 6.0;
  private static final int SPIN_UP_STEPS = 2000;
  private static final double AMPS_TOLERANCE = 1e-6;

  private final CurrentLimits limits =
      new CurrentLimits(STATOR_AMPS, SUPPLY_AMPS, LOWER_AMPS, LOWER_TIME_SECONDS);

  @Test
  void dropsToTheLowerLimitAfterTheLowerTime() {
    SpinningPlant plant = spinningPlant();
    SupplyCurrentClamp clamp = new SupplyCurrentClamp(plant, limits, MOTORS);
    clampFor(clamp, JUST_UNDER_LOWER_TIME_STEPS);
    assertEquals(SUPPLY_AMPS, clamp.activeLimitPerMotor());

    clampFor(clamp, PAST_LOWER_TIME_STEPS);
    assertEquals(LOWER_AMPS, clamp.activeLimitPerMotor());
  }

  @Test
  void clampedVoltageDrawsExactlyTheLimit() {
    SpinningPlant plant = spinningPlant();
    SupplyCurrentClamp clamp = new SupplyCurrentClamp(plant, limits, MOTORS);
    double volts = clamp.clamp(BATTERY_VOLTS, BATTERY_VOLTS, DT);
    double statorAmps = (volts - plant.backEmfVolts()) / plant.windingResistanceOhms();
    double supplyAmpsPerMotor = statorAmps * volts / BATTERY_VOLTS / MOTORS;

    assertTrue(volts < BATTERY_VOLTS);
    assertEquals(SUPPLY_AMPS, supplyAmpsPerMotor, AMPS_TOLERANCE);
  }

  @Test
  void twoArgumentLimitsHaveNoLowerLimit() {
    CurrentLimits plain = new CurrentLimits(STATOR_AMPS, SUPPLY_AMPS);
    SupplyCurrentClamp clamp = new SupplyCurrentClamp(spinningPlant(), plain, MOTORS);
    clampFor(clamp, JUST_UNDER_LOWER_TIME_STEPS + PAST_LOWER_TIME_STEPS);

    assertEquals(SUPPLY_AMPS, clamp.activeLimitPerMotor());
  }

  private static void clampFor(SupplyCurrentClamp clamp, int steps) {
    for (int step = 0; step < steps; step++) {
      clamp.clamp(BATTERY_VOLTS, BATTERY_VOLTS, DT);
    }
  }

  /** Two motors spinning at half speed, so full voltage would draw far more than the limit. */
  private static SpinningPlant spinningPlant() {
    SpinningPlant plant =
        new SpinningPlant(
            new Gearbox(DCMotor.getKrakenX60Foc(1), MOTORS, REDUCTION), INERTIA, SimFriction.NONE);
    for (int step = 0; step < SPIN_UP_STEPS; step++) {
      plant.setInputVolts(SPIN_VOLTS);
      plant.step(DT);
    }
    return plant;
  }
}
