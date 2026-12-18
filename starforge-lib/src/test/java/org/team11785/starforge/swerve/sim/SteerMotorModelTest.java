package org.team11785.starforge.swerve.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;

import edu.wpi.first.math.system.plant.DCMotor;
import org.junit.jupiter.api.Test;

class SteerMotorModelTest {
  private static final double EPSILON = 1e-9;

  /** R = 12 V / 120 A = 0.1 Ω, kT = 2.4 N·m / 120 A = 0.02 N·m/A, Kv = 100 / 12 rad/s/V. */
  private static final DCMotor ROUND_NUMBERS_MOTOR = new DCMotor(12.0, 2.4, 120.0, 0.0, 100.0, 1);

  private static final double ROUND_NUMBERS_RATIO = 10.0;
  private static final double KRAKEN_STEER_RATIO = 15.42857142857143;
  private static final double TUNER_X_STEER_KV = 1.91;
  private static final double KV_SANITY_TOLERANCE = 0.1;
  private static final double UNMEASURED_INERTIA = 0.03;

  private final SteerMotorModel model =
      new SteerMotorModel(ROUND_NUMBERS_MOTOR, ROUND_NUMBERS_RATIO);

  @Test
  void inertiaIsKaTimesKtTimesRatioOverResistanceTimesTwoPi() {
    assertEquals(1.0, model.inertiaFromKa(Math.PI), EPSILON);
  }

  @Test
  void inertiaGrowsLinearlyWithKa() {
    assertEquals(2.0 * model.inertiaFromKa(0.05), model.inertiaFromKa(0.1), EPSILON);
  }

  @Test
  void unmeasuredKaKeepsTheGivenInertia() {
    assertEquals(UNMEASURED_INERTIA, model.inertiaFromKaOr(0.0, UNMEASURED_INERTIA), EPSILON);
  }

  @Test
  void measuredKaReplacesTheGivenInertia() {
    assertEquals(1.0, model.inertiaFromKaOr(Math.PI, UNMEASURED_INERTIA), EPSILON);
  }

  @Test
  void expectedKvIsRatioTimesTwoPiOverMotorKv() {
    assertEquals(2.4 * Math.PI, model.expectedKvVoltsPerRotPerSec(), EPSILON);
  }

  @Test
  void krakenSteerKvIsNearTheTunerXValue() {
    SteerMotorModel kraken = new SteerMotorModel(DCMotor.getKrakenX60(1), KRAKEN_STEER_RATIO);
    assertEquals(TUNER_X_STEER_KV, kraken.expectedKvVoltsPerRotPerSec(), KV_SANITY_TOLERANCE);
  }
}
