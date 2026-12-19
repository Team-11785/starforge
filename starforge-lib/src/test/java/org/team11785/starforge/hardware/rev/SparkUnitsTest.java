package org.team11785.starforge.hardware.rev;

import static org.junit.jupiter.api.Assertions.assertEquals;

import edu.wpi.first.math.system.plant.DCMotor;
import org.junit.jupiter.api.Test;
import org.team11785.starforge.mechanism.config.Gearbox;
import org.team11785.starforge.mechanism.config.MechanismUnits;

class SparkUnitsTest {
  private static final double EPSILON = 1e-12;
  private static final double TWELVE_VOLTS = 12.0;
  private static final double REDUCTION = 10.0;
  private static final double DRUM_RADIUS_METERS = 0.02;
  private static final Gearbox GEARBOX = new Gearbox(DCMotor.getNEO(1), 1, REDUCTION);

  private final SparkUnits rotary = new SparkUnits(MechanismUnits.rotary(GEARBOX), TWELVE_VOLTS);
  private final SparkUnits linear =
      new SparkUnits(MechanismUnits.linear(GEARBOX, DRUM_RADIUS_METERS), TWELVE_VOLTS);

  @Test
  void rotaryPositionFactorIsOutputRadiansPerMotorRotation() {
    assertEquals(2.0 * Math.PI / REDUCTION, rotary.positionFactor(), EPSILON);
  }

  @Test
  void linearPositionFactorIsDrumCircumferencePerMotorRotation() {
    assertEquals(2.0 * Math.PI * DRUM_RADIUS_METERS / REDUCTION, linear.positionFactor(), EPSILON);
  }

  @Test
  void velocityFactorTurnsMotorRpmIntoUnitsPerSecond() {
    double motorRpm = 600.0;
    double outputRadiansPerSecond = motorRpm / 60.0 / REDUCTION * 2.0 * Math.PI;

    assertEquals(outputRadiansPerSecond, motorRpm * rotary.velocityFactor(), EPSILON);
  }

  @Test
  void kpBecomesDutyCyclePerUnitAtTheCompensationVoltage() {
    double kpVoltsPerRadian = 24.0;

    assertEquals(2.0, rotary.proportionalGain(kpVoltsPerRadian), EPSILON);
  }

  @Test
  void kdBecomesDutyCycleMillisecondsPerUnit() {
    double kdVoltSecondsPerRadian = 0.12;
    double errorRateRadiansPerSecond = 3.0;
    double sparkDutyCycle =
        rotary.derivativeGain(kdVoltSecondsPerRadian) * errorRateRadiansPerSecond / 1000.0;

    assertEquals(
        kdVoltSecondsPerRadian * errorRateRadiansPerSecond / TWELVE_VOLTS, sparkDutyCycle, EPSILON);
  }

  @Test
  void cosineRatioTurnsRadiansIntoRotations() {
    assertEquals(0.5, Math.PI * SparkUnits.cosineRatioForRadians(), EPSILON);
  }

  @Test
  void addedOffsetBecomesTheRawReadingThatReportsZero() {
    assertEquals(0.75, SparkUnits.zeroOffsetFromAddedOffset(0.25), EPSILON);
    assertEquals(0.25, SparkUnits.zeroOffsetFromAddedOffset(-0.25), EPSILON);
    assertEquals(0.0, SparkUnits.zeroOffsetFromAddedOffset(0.0), EPSILON);
    assertEquals(0.6, SparkUnits.zeroOffsetFromAddedOffset(1.4), EPSILON);
  }
}
