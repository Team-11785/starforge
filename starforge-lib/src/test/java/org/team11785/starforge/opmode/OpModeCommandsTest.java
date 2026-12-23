package org.team11785.starforge.opmode;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.List;
import org.junit.jupiter.api.Test;

class OpModeCommandsTest {
  private static final long UNKNOWN_ID = 99L;

  private final NamedCommand stay = new NamedCommand();
  private final NamedCommand score = new NamedCommand();
  private final FakeOpModeRegistry registry = new FakeOpModeRegistry();
  private final OpModeCommands autos = new OpModeCommands(registry, "Stay", stay);

  @Test
  void runsTheDefaultUntilSomethingIsPicked() {
    autos.add("Score", score);

    assertSame(stay, autos.selected());
  }

  @Test
  void runsWhatTheDriveTeamPicked() {
    autos.add("Score", "Match", score);
    registry.select("Score");

    assertSame(score, autos.selected());
  }

  @Test
  void aPickFromAnotherModeFallsBackToTheDefault() {
    registry.selected = UNKNOWN_ID;

    assertSame(stay, autos.selected());
  }

  @Test
  void theDefaultIsListedToo() {
    autos.add("Score", score);

    assertEquals(List.of("Stay", "Score"), registry.names);
  }
}
