package org.team11785.starforge.sensor.limit;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.team11785.starforge.sensor.FixedTruth;

class LimitSwitchTest {
  private static final boolean NORMALLY_CLOSED = true;
  private static final boolean NORMALLY_OPEN = false;
  private static final boolean DIO_HIGH = true;
  private static final boolean DIO_LOW = false;
  private static final double TRIGGER = 0.0;
  private static final double HYSTERESIS = 0.01;
  private static final int DEBOUNCE_LOOPS = 3;

  @Test
  void normallyOpenIsPressedWhenPulledLow() {
    assertTrue(LimitSwitchWiring.pressed(DIO_LOW, NORMALLY_OPEN));
    assertFalse(LimitSwitchWiring.pressed(DIO_HIGH, NORMALLY_OPEN));
  }

  @Test
  void normallyClosedIsPressedWhenTheLineFloatsHigh() {
    assertTrue(LimitSwitchWiring.pressed(DIO_HIGH, NORMALLY_CLOSED));
    assertFalse(LimitSwitchWiring.pressed(DIO_LOW, NORMALLY_CLOSED));
  }

  @Test
  void cutWireFailsSafeOnlyWhenNormallyClosed() {
    assertTrue(readWithWireCut(NORMALLY_CLOSED));
    assertFalse(readWithWireCut(NORMALLY_OPEN));
  }

  @Test
  void simSwitchHasHysteresis() {
    SimSwitchTrigger bottom =
        new SimSwitchTrigger(new SimSwitchPlacement(TRIGGER, HYSTERESIS, SwitchSide.BELOW));

    assertFalse(bottom.update(TRIGGER + HYSTERESIS / 2.0));
    assertTrue(bottom.update(TRIGGER));
    assertTrue(bottom.update(TRIGGER + HYSTERESIS / 2.0));
    assertFalse(bottom.update(TRIGGER + 2.0 * HYSTERESIS));
  }

  @Test
  void digitalReadingIsDebounced() {
    LimitSwitchReading reading =
        new LimitSwitchReading(new LimitSwitchConfig(0, NORMALLY_OPEN, DEBOUNCE_LOOPS));
    LimitSwitchIOInputs inputs = new LimitSwitchIOInputs();

    for (int loop = 1; loop < DEBOUNCE_LOOPS; loop++) {
      reading.fill(inputs, DIO_LOW);
      assertFalse(inputs.pressed);
    }
    reading.fill(inputs, DIO_LOW);
    assertTrue(inputs.pressed);
  }

  private static boolean readWithWireCut(boolean normallyClosed) {
    LimitSwitchIOSim io =
        new LimitSwitchIOSim(
            new FixedTruth(1.0),
            new SimSwitchPlacement(TRIGGER, HYSTERESIS, SwitchSide.BELOW),
            normallyClosed);
    io.setWireCut(true);
    LimitSwitchIOInputs inputs = new LimitSwitchIOInputs();
    io.updateInputs(inputs);
    return inputs.pressed;
  }
}
