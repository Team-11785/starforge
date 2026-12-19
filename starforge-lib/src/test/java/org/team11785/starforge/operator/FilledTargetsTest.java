package org.team11785.starforge.operator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class FilledTargetsTest {
  private final FilledTargets filled = new FilledTargets(TestGrids.twoTargets());

  @Test
  void countsOnlyRealChanges() {
    filled.markFilled(TestGrids.HIGH);
    filled.markFilled(TestGrids.HIGH);

    assertTrue(filled.isFilled(1));
    assertFalse(filled.isFilled(0));
    assertEquals(1, filled.changeCount());
  }

  @Test
  void clearsEverything() {
    filled.markFilled(0);
    filled.clear();

    assertFalse(filled.isFilled(0));
  }

  @Test
  void refusesAnUnknownTarget() {
    assertThrows(IllegalArgumentException.class, () -> filled.markFilled("Moon"));
  }
}
