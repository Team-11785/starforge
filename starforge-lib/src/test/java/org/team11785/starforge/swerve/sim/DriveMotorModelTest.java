package org.team11785.starforge.swerve.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;

import edu.wpi.first.math.system.plant.DCMotor;
import org.junit.jupiter.api.Test;

class DriveMotorModelTest {
  private static final double EPSILON = 1e-9;

  /** R = 12 V / 120 A = 0.1 Ω, kT = 2.4 N·m / 120 A = 0.02 N·m/A, Kv = 100 / 12 rad/s/V. */
  private static final DCMotor ROUND_NUMBERS_MOTOR = new DCMotor(12.0, 2.4, 120.0, 0.0, 100.0, 1);

  private static final double ROUND_NUMBERS_RATIO = 5.0;
  private static final double WHEEL_RADIUS_METERS = 0.1;
  private static final double ROBOT_MASS_KILOGRAMS = 40.0;
  private static final int MODULE_COUNT = 4;
  private static final double WHEEL_INERTIA = 0.02;

  private static final double ORION_RATIO = 7.363636363636365;
  private static final double ORION_WHEEL_RADIUS_METERS = 0.0550418;
  private static final double ORION_MASS_KILOGRAMS = 50.0;
  private static final double TWIN_WHEEL_ONLY_INERTIA = 0.025;
  private static final double TWIN_KA_SHORTFALL = 2.4;
  private static final double SHORTFALL_TOLERANCE = 0.2;

  private final DriveMotorModel model =
      DriveMotorModel.forRobot(
          ROUND_NUMBERS_MOTOR,
          ROUND_NUMBERS_RATIO,
          WHEEL_RADIUS_METERS,
          ROBOT_MASS_KILOGRAMS,
          MODULE_COUNT,
          WHEEL_INERTIA);

  @Test
  void reflectedInertiaAddsTheMassShareAtTheTread() {
    assertEquals(0.02 + 10.0 * 0.01, model.reflectedInertiaKgMetersSquared(), EPSILON);
  }

  @Test
  void expectedKvIsRatioTimesTwoPiOverMotorKv() {
    assertEquals(5.0 * 2.0 * Math.PI * 0.12, model.expectedKvVoltsPerRotPerSec(), EPSILON);
  }

  @Test
  void expectedKaIsTwoPiTimesResistanceTimesInertiaOverRatioTimesKt() {
    double expected = 2.0 * Math.PI * 0.1 * 0.12 / (5.0 * 0.02);
    assertEquals(expected, model.expectedKaVoltsPerRotPerSecSq(), EPSILON);
  }

  @Test
  void heavierRobotNeedsMoreKa() {
    DriveMotorModel heavier =
        DriveMotorModel.forRobot(
            ROUND_NUMBERS_MOTOR,
            ROUND_NUMBERS_RATIO,
            WHEEL_RADIUS_METERS,
            2.0 * ROBOT_MASS_KILOGRAMS,
            MODULE_COUNT,
            WHEEL_INERTIA);
    assertEquals(
        model.expectedKaVoltsPerRotPerSecSq() + 2.0 * Math.PI * 0.1 * (10.0 * 0.01) / (5.0 * 0.02),
        heavier.expectedKaVoltsPerRotPerSecSq(),
        EPSILON);
  }

  @Test
  void wheelOnlyKaIsAboutTheShortfallTheTwinFound() {
    DriveMotorModel withMass =
        DriveMotorModel.forRobot(
            DCMotor.getKrakenX60(1),
            ORION_RATIO,
            ORION_WHEEL_RADIUS_METERS,
            ORION_MASS_KILOGRAMS,
            MODULE_COUNT,
            TWIN_WHEEL_ONLY_INERTIA);
    DriveMotorModel wheelOnly =
        new DriveMotorModel(
            DCMotor.getKrakenX60(1),
            ORION_RATIO,
            ORION_WHEEL_RADIUS_METERS,
            0.0,
            TWIN_WHEEL_ONLY_INERTIA);
    double ratio =
        withMass.expectedKaVoltsPerRotPerSecSq() / wheelOnly.expectedKaVoltsPerRotPerSecSq();
    assertEquals(TWIN_KA_SHORTFALL, ratio, SHORTFALL_TOLERANCE);
  }
}
