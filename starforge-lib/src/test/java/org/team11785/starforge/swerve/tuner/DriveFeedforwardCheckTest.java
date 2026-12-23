package org.team11785.starforge.swerve.tuner;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.team11785.starforge.swerve.sim.DriveMotorModel;
import org.wpilib.math.system.DCMotor;

class DriveFeedforwardCheckTest {
  private static final double SIM_FRICTION_VOLTS = 0.2;
  private static final double NO_FRICTION = 0.0;
  private static final double MEASURED_KS = 0.15;
  private static final double KV = 0.9;
  private static final double KA = 0.05;
  private static final DriveMotorModel MODEL =
      new DriveMotorModel(DCMotor.getKrakenX60(1), 6.75, 0.05, 12.5, 0.01);

  @Test
  void zeroKsWithSimFrictionIsFlagged() {
    assertTrue(check(0.0, SIM_FRICTION_VOLTS).isFrictionMissingFromGains());
  }

  @Test
  void measuredKsIsNotFlagged() {
    assertFalse(check(MEASURED_KS, SIM_FRICTION_VOLTS).isFrictionMissingFromGains());
  }

  @Test
  void zeroKsWithoutSimFrictionIsNotFlagged() {
    assertFalse(check(0.0, NO_FRICTION).isFrictionMissingFromGains());
  }

  @Test
  void kvPerMotorRotationIsFlagged() {
    double perMotorKv = MODEL.expectedKvVoltsPerRotPerSec() / MODEL.gearRatio();
    assertTrue(withKv(perMotorKv).isKvInMotorRotations());
  }

  @Test
  void kvPerWheelRotationIsNotFlagged() {
    assertFalse(withKv(MODEL.expectedKvVoltsPerRotPerSec()).isKvInMotorRotations());
  }

  @Test
  void onlyZeroKaIsFlagged() {
    double kv = MODEL.expectedKvVoltsPerRotPerSec();
    double ka = MODEL.expectedKaVoltsPerRotPerSecSq();
    assertTrue(withKvAndKa(kv, 0.0).isAccelerationMissingFromGains());
    assertFalse(withKvAndKa(kv, ka).isAccelerationMissingFromGains());
  }

  private static DriveFeedforwardCheck withKv(double kv) {
    return withKvAndKa(kv, KA);
  }

  private static DriveFeedforwardCheck withKvAndKa(double kv, double ka) {
    return new DriveFeedforwardCheck(MEASURED_KS, kv, ka, SIM_FRICTION_VOLTS, MODEL);
  }

  private static DriveFeedforwardCheck check(double ks, double simFriction) {
    return new DriveFeedforwardCheck(ks, KV, KA, simFriction, MODEL);
  }
}
