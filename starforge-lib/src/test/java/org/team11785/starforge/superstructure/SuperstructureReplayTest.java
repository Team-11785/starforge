package org.team11785.starforge.superstructure;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.team11785.starforge.diagnostics.SteppedClock;
import org.team11785.starforge.superstructure.constraint.KeepOutWhileMoving;
import org.team11785.starforge.superstructure.constraint.ZoneRange;

/**
 * Log, then replay: the robot run records the joints' positions and the superstructure's outputs;
 * the replay feeds the same positions and requests back on a computer whose wall clock runs ten
 * times faster. On the logged loop time every output matches; on wall time it does not, which is
 * the bug Manta's replay found.
 */
class SuperstructureReplayTest {
  private static final int LOOPS = 300;
  private static final String AT_L1 = "L1|L1||L1||IDLE|";
  private static final String AT_STOW = "Stow|Stow||Stow||IDLE|";
  private static final int REQUEST_L1_LOOP = 0;
  private static final int REQUEST_L4_LOOP = 90;
  private static final int REQUEST_STOW_LOOP = 200;
  private static final long LOG_START_MICROSECONDS = 12_000_000;
  private static final long LOOP_MICROSECONDS = 20_000;
  private static final long LOOP_JITTER_MICROSECONDS = 1_500;
  private static final long REPLAY_WALL_START_MICROSECONDS = 3_600_000_000L;
  private static final long REPLAY_WALL_LOOP_MICROSECONDS = 2_000;
  private static final long NO_JITTER = 0;
  private static final double ELEVATOR_SPEED = 0.04;
  private static final double DISPENSER_SPEED = Math.toRadians(4.0);
  private static final double ELEVATOR_TOLERANCE = 0.01;
  private static final double DISPENSER_TOLERANCE = Math.toRadians(1.0);
  private static final double SETTLE_SECONDS = 0.04;
  private static final double EDGE_TIMEOUT_SECONDS = 3.0;

  private static final SuperstructureState STOW =
      new SuperstructureState("Stow", 0.025, Math.toRadians(10.5));
  private static final SuperstructureState L1_LIFT =
      new SuperstructureState("L1Lift", 0.48, Math.toRadians(-12.0));
  private static final SuperstructureState L1 = new SuperstructureState("L1", 0.48, 0.0);
  private static final SuperstructureState L4 =
      new SuperstructureState("L4", 1.62, Math.toRadians(-48.0));

  @Test
  void replayOnTheLoggedLoopTimeReproducesEveryOutput() {
    RecordedRun robot = recordOnTheRobot(loggedTime());
    assertTrue(robot.outputs().get(REQUEST_L4_LOOP - 1).startsWith(AT_L1));
    assertTrue(robot.outputs().get(LOOPS - 1).startsWith(AT_STOW));

    List<String> replayed = replay(robot, loggedTime());
    assertEquals(robot.outputs(), replayed);
  }

  @Test
  void replayOnWallTimeDiffers() {
    RecordedRun robot = recordOnTheRobot(loggedTime());
    List<String> replayed = replay(robot, replayWallTime());
    assertNotEquals(robot.outputs(), replayed);
  }

  private static RecordedRun recordOnTheRobot(SteppedClock clock) {
    FakeJoint elevator =
        new FakeJoint("Elevator", STOW.goal(0), ELEVATOR_SPEED, ELEVATOR_TOLERANCE);
    FakeJoint dispenser =
        new FakeJoint("Dispenser", STOW.goal(1), DISPENSER_SPEED, DISPENSER_TOLERANCE);
    SnapshotRecorder recorder = new SnapshotRecorder();
    SuperstructureCycle cycle =
        new SuperstructureCycle(follower(elevator, dispenser), clock, recorder);
    double[] elevatorPositions = new double[LOOPS];
    double[] dispenserPositions = new double[LOOPS];
    for (int loop = 0; loop < LOOPS; loop++) {
      elevator.step();
      dispenser.step();
      elevatorPositions[loop] = elevator.position();
      dispenserPositions[loop] = dispenser.position();
      runLoop(cycle, clock, loop);
    }
    return new RecordedRun(recorder.loops(), elevatorPositions, dispenserPositions);
  }

  private static List<String> replay(RecordedRun robot, SteppedClock clock) {
    TapedJoint elevator = new TapedJoint("Elevator", ELEVATOR_TOLERANCE, robot.elevatorPositions());
    TapedJoint dispenser =
        new TapedJoint("Dispenser", DISPENSER_TOLERANCE, robot.dispenserPositions());
    SnapshotRecorder recorder = new SnapshotRecorder();
    SuperstructureCycle cycle =
        new SuperstructureCycle(follower(elevator, dispenser), clock, recorder);
    for (int loop = 0; loop < LOOPS; loop++) {
      elevator.seek(loop);
      dispenser.seek(loop);
      runLoop(cycle, clock, loop);
    }
    return recorder.loops();
  }

  private static void runLoop(SuperstructureCycle cycle, SteppedClock clock, int loop) {
    requestOnSchedule(cycle.follower(), loop);
    cycle.run();
    clock.nextLoop();
  }

  private static void requestOnSchedule(GraphFollower follower, int loop) {
    if (loop == REQUEST_L1_LOOP) {
      follower.request(L1);
    } else if (loop == REQUEST_L4_LOOP) {
      follower.request(L4);
    } else if (loop == REQUEST_STOW_LOOP) {
      follower.request(STOW);
    }
  }

  private static GraphFollower follower(
      SuperstructureJoint elevator, SuperstructureJoint dispenser) {
    RecordingAlarms alarms = new RecordingAlarms();
    StateGraph graph =
        new StateGraphBuilder(elevator, dispenser)
            .state(STOW)
            .state(L1_LIFT)
            .state(L1)
            .state(L4)
            .twoWay(STOW, L1_LIFT, EdgePlan.first(dispenser).then(elevator))
            .twoWay(L1_LIFT, L1, EdgePlan.parallel())
            .twoWay(STOW, L4, EdgePlan.first(dispenser).then(elevator))
            .build();
    return new GraphFollower(
        graph,
        STOW,
        new SafetyConstraint[] {crossMember(elevator, dispenser)},
        new TransitionTiming(SETTLE_SECONDS, EDGE_TIMEOUT_SECONDS),
        HomingSequence.none(alarms),
        new FakeEnableState(),
        alarms);
  }

  private static SafetyConstraint crossMember(
      SuperstructureJoint elevator, SuperstructureJoint dispenser) {
    return new KeepOutWhileMoving(
        CrossMemberSuperstructure.RULE,
        elevator,
        new ZoneRange(CrossMemberSuperstructure.DANGER_ABOVE_METERS, L4.goal(0)),
        dispenser,
        new ZoneRange(CrossMemberSuperstructure.MAX_DISPENSER_RADIANS, Math.PI));
  }

  private static SteppedClock loggedTime() {
    return new SteppedClock(LOG_START_MICROSECONDS, LOOP_MICROSECONDS, LOOP_JITTER_MICROSECONDS);
  }

  private static SteppedClock replayWallTime() {
    return new SteppedClock(
        REPLAY_WALL_START_MICROSECONDS, REPLAY_WALL_LOOP_MICROSECONDS, NO_JITTER);
  }
}
