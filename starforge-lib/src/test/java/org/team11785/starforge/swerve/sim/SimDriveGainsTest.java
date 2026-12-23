package org.team11785.starforge.swerve.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.wpilib.math.system.DCMotor;

class SimDriveGainsTest {
  private static final double MANTA_RATIO = 6.12;
  private static final double WHEEL_RADIUS_METERS = 0.0508;
  private static final double ROBOT_MASS_KG = 50.0;
  private static final int MODULES = 4;
  private static final double WHEEL_INERTIA = 0.01;
  private static final double KP = 0.05;
  private static final double KD = 0.0;
  private static final double KA = 0.09;
  private static final double EPSILON = 1e-12;

  @Test
  void kvComesFromTheMotorAtThisGearRatio() {
    DCMotor kraken = DCMotor.getKrakenX60Foc(1);
    DriveMotorModel model =
        DriveMotorModel.forRobot(
            kraken, MANTA_RATIO, WHEEL_RADIUS_METERS, ROBOT_MASS_KG, MODULES, WHEEL_INERTIA);

    SimDriveGains gains = SimDriveGains.fromMotorModel(model, KP, KD, KA);

    double expected = MANTA_RATIO * 2.0 * Math.PI / kraken.Kv;
    assertEquals(expected, gains.kvVoltSecondsPerRotation(), EPSILON);
    assertEquals(0.76, gains.kvVoltSecondsPerRotation(), 0.02);
    assertEquals(KP, gains.kp(), EPSILON);
    assertEquals(KA / (2.0 * Math.PI), gains.kaVoltSecondsSqPerRadian(), EPSILON);
  }
}
