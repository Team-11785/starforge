package org.team11785.starforge.mechanism.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import edu.wpi.first.math.system.plant.DCMotor;
import org.junit.jupiter.api.Test;

class MechanismUnitsTest {
  private static final double REDUCTION = 4.0;
  private static final double DRUM_RADIUS_METERS = 0.0254;
  private static final double GAIN = 3.0;
  private static final double EPSILON = 1e-12;
  private static final double TWO_PI = 2.0 * Math.PI;

  private final Gearbox gearbox = new Gearbox(DCMotor.getKrakenX60(1), 1, REDUCTION);

  @Test
  void linearUnitsMakeOneMechanismRotationOneMeter() {
    MechanismUnits units = MechanismUnits.linear(gearbox, DRUM_RADIUS_METERS);

    assertEquals(
        REDUCTION / (TWO_PI * DRUM_RADIUS_METERS), units.sensorToMechanismRatio(), EPSILON);
    assertEquals(GAIN, units.gainPerMechanismRotation(GAIN), EPSILON);
    assertEquals(REDUCTION / DRUM_RADIUS_METERS, units.motorRadiansPerUnit(), EPSILON);
  }

  @Test
  void rotaryUnitsConvertRadiansToRotations() {
    MechanismUnits units = MechanismUnits.rotary(gearbox);

    assertEquals(REDUCTION, units.sensorToMechanismRatio(), EPSILON);
    assertEquals(0.5, units.toMechanismRotations(Math.PI), EPSILON);
    assertEquals(Math.PI, units.toUnits(0.5), EPSILON);
    assertEquals(GAIN * TWO_PI, units.gainPerMechanismRotation(GAIN), EPSILON);
    assertEquals(REDUCTION, units.motorRadiansPerUnit(), EPSILON);
  }
}
