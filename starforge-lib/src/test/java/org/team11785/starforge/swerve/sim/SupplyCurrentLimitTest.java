package org.team11785.starforge.swerve.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.wpilib.math.system.DCMotor;

class SupplyCurrentLimitTest {
  private static final DCMotor MOTOR = DCMotor.getKrakenX60(1);
  private static final double LIMIT_AMPS = 40.0;
  private static final double BATTERY_VOLTS = 10.0;
  private static final double SLOW_RAD_PER_SEC = 100.0;
  private static final double EPSILON = 1e-6;

  private final SupplyCurrentLimit limit = new SupplyCurrentLimit(MOTOR, LIMIT_AMPS);

  @Test
  void aHardLaunchDrawsExactlyTheLimit() {
    double volts = limit.limit(BATTERY_VOLTS, SLOW_RAD_PER_SEC, BATTERY_VOLTS);

    assertTrue(volts < BATTERY_VOLTS);
    assertEquals(LIMIT_AMPS, supplyAmps(volts, SLOW_RAD_PER_SEC), EPSILON);
  }

  @Test
  void drivingBackwardsIsLimitedTheSameWay() {
    assertEquals(
        -limit.limit(BATTERY_VOLTS, SLOW_RAD_PER_SEC, BATTERY_VOLTS),
        limit.limit(-BATTERY_VOLTS, -SLOW_RAD_PER_SEC, BATTERY_VOLTS),
        EPSILON);
  }

  @Test
  void aGentleRequestPassesUnchanged() {
    assertEquals(1.0, limit.limit(1.0, 0.0, BATTERY_VOLTS), EPSILON);
  }

  @Test
  void slowingDownPassesUnchangedBecauseItGivesCurrentBack() {
    assertEquals(3.0, limit.limit(3.0, 400.0, BATTERY_VOLTS), EPSILON);
  }

  @Test
  void aControllerWithoutALimitPassesEverything() {
    SupplyCurrentLimit none = new SupplyCurrentLimit(MOTOR, SwerveModuleSimSpec.NO_SUPPLY_LIMIT);

    assertEquals(BATTERY_VOLTS, none.limit(BATTERY_VOLTS, 0.0, BATTERY_VOLTS), EPSILON);
  }

  private static double supplyAmps(double volts, double rotorRadPerSec) {
    return MOTOR.getCurrent(rotorRadPerSec, volts) * volts / BATTERY_VOLTS;
  }
}
