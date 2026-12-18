package org.team11785.starforge.sensor.encoder;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class AbsoluteAngleConversionTest {
  private static final int CHANNEL = 0;
  private static final double OFFSET_ROTATIONS = 0.25;
  private static final double ON_THE_SHAFT = 1.0;
  private static final double GEARED_HALF = 0.5;
  private static final double LOWEST_RADIANS = Math.toRadians(-135.0);
  private static final double EPSILON = 1e-9;

  private static AbsoluteEncoderConfig config(double ratio, boolean inverted, AngleWrap wrap) {
    return new AbsoluteEncoderConfig(CHANNEL, OFFSET_ROTATIONS, ratio, inverted, wrap);
  }

  @Test
  void rawReadingAtTheOffsetIsZero() {
    AbsoluteAngleConversion conversion =
        new AbsoluteAngleConversion(
            config(ON_THE_SHAFT, false, new WrapFromLowest(LOWEST_RADIANS)));

    assertEquals(0.0, conversion.toMechanismRadians(OFFSET_ROTATIONS), EPSILON);
    assertEquals(Math.PI / 2.0, conversion.toMechanismRadians(OFFSET_ROTATIONS + 0.25), EPSILON);
  }

  @Test
  void inversionFlipsTheSign() {
    AbsoluteAngleConversion conversion =
        new AbsoluteAngleConversion(config(ON_THE_SHAFT, true, new WrapFromLowest(LOWEST_RADIANS)));

    assertEquals(-Math.PI / 2.0, conversion.toMechanismRadians(OFFSET_ROTATIONS + 0.25), EPSILON);
  }

  @Test
  void angleWrapsAwayFromTheTravel() {
    AbsoluteAngleConversion conversion =
        new AbsoluteAngleConversion(
            config(ON_THE_SHAFT, false, new WrapFromLowest(LOWEST_RADIANS)));

    double nearlyAFullTurnBelow = conversion.toMechanismRadians(OFFSET_ROTATIONS - 0.3);
    assertEquals(Math.toRadians(-108.0), nearlyAFullTurnBelow, EPSILON);
    double pastTheSeam = conversion.toMechanismRadians(OFFSET_ROTATIONS - 0.4);
    assertEquals(Math.toRadians(216.0), pastTheSeam, EPSILON);
  }

  @Test
  void gearedDownSensorCoversMoreThanOneTurnOfTravel() {
    AbsoluteAngleConversion conversion =
        new AbsoluteAngleConversion(config(GEARED_HALF, false, new WrapFromLowest(0.0)));

    assertEquals(Math.PI, conversion.toMechanismRadians(OFFSET_ROTATIONS + 0.25), EPSILON);
    assertEquals(3.0 * Math.PI, conversion.toMechanismRadians(OFFSET_ROTATIONS + 0.75), EPSILON);
  }

  @Test
  void rawRotationsRoundTrip() {
    AbsoluteAngleConversion conversion =
        new AbsoluteAngleConversion(config(ON_THE_SHAFT, true, new WrapFromLowest(LOWEST_RADIANS)));
    double angle = Math.toRadians(37.0);

    assertEquals(angle, conversion.toMechanismRadians(conversion.toRawRotations(angle)), EPSILON);
  }

  @Test
  void potentiometerNeverWraps() {
    AbsoluteAngleConversion conversion =
        new AbsoluteAngleConversion(config(ON_THE_SHAFT, false, new NoWrap()));

    assertEquals(
        2.0 * Math.PI * (3.0 - OFFSET_ROTATIONS), conversion.toMechanismRadians(3.0), EPSILON);
  }
}
