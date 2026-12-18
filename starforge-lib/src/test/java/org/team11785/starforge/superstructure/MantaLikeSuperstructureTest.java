package org.team11785.starforge.superstructure;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** The whole superstructure on the plain-Java elevator and pivot sims, Manta-like. */
class MantaLikeSuperstructureTest {
  private static final int LOOPS_PER_SECOND = 50;
  private static final int MAX_LOOPS = 6 * LOOPS_PER_SECOND;
  private static final int NOT_REACHED = -1;
  private static final double HALF_WAY_TO_L4_METERS = 0.8;
  private static final int TUNNEL = 2;

  private final MantaLikeSuperstructure manta = new MantaLikeSuperstructure();

  @Test
  void autoHomesTheElevatorThenGoesStraightToL4() {
    manta.follower.request(manta.l4);
    manta.loop();
    assertEquals(FollowerPhase.HOMING, manta.follower.phase());

    assertReaches(manta.l4);
    assertEquals(manta.l4.goal(0), manta.elevator.position(), tolerance(manta));
    assertEquals(0, manta.unsafeLoops());
    assertTrue(manta.follower.isHomed());
  }

  @Test
  void visitsEveryStateWithoutBreakingTheStowRule() {
    goTo(manta.l4, "L4");
    goTo(manta.intake, "L4>Stow>Intake");
    assertEquals(manta.intake.goal(TUNNEL), manta.tunnel.goal());
    goTo(manta.l2, "Intake>Stow>L2");
    goTo(manta.l3, "L2>L3");
    goTo(manta.algaeHigh, "L3>Stow>AlgaeLow>AlgaeHigh");
    goTo(manta.l1, "AlgaeHigh>AlgaeLow>Stow>L1");
    goTo(manta.stow, "L1>Stow");

    assertEquals(0, manta.unsafeLoops());
  }

  @Test
  void switchingFromL4ToIntakeHalfWayUpTurnsBackWithoutMovingTheDispenser() {
    goTo(manta.stow, "Stow");
    manta.follower.request(manta.l4);
    for (int i = 0; i < MAX_LOOPS && manta.elevator.position() < HALF_WAY_TO_L4_METERS; i++) {
      manta.loop();
    }
    manta.follower.request(manta.intake);
    manta.loop();

    assertEquals("L4->Stow", manta.follower.edgeName());
    double widest = 0.0;
    for (int i = 0; i < MAX_LOOPS && !manta.follower.isAt(manta.intake); i++) {
      manta.loop();
      widest = Math.max(widest, Math.abs(manta.dispenser.position() - manta.stow.goal(1)));
    }
    assertTrue(manta.follower.isAt(manta.intake));
    assertTrue(widest < MantaLikeSuperstructure.STOWED_TOLERANCE_RADIANS);
    assertEquals(0, manta.unsafeLoops());
  }

  private void goTo(SuperstructureState state, String expectedPath) {
    manta.follower.request(state);
    if (manta.follower.isHomed()) {
      manta.loop();
      assertEquals(expectedPath, manta.follower.pathText());
    }
    assertReaches(state);
  }

  private void assertReaches(SuperstructureState state) {
    assertTrue(manta.loopUntilAt(state, MAX_LOOPS) != NOT_REACHED, "never reached " + state);
  }

  private static double tolerance(MantaLikeSuperstructure manta) {
    return manta.elevatorConfig.toleranceMeters();
  }
}
