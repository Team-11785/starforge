# 24. Add a superstructure

A superstructure moves several mechanisms together, safely: an elevator, a pivot on its carriage
and a roller, going from "stowed" to "score on L4" without the pivot hitting the frame on the way.
This page wires Starforge's state graph into a robot. Library paths are relative to
`starforge-lib/src/main/java/org/team11785/starforge/`. Why the library owns a state graph instead
of waiting for WPILib Commands v3 is decision D18 on [page 12](12-decisions.md).

You need the mechanisms from [page 3](03-add-a-mechanism.md) and their homing settings
([page 17](17-appendix-config-records.md), `HomingSettings`).

## The idea in one picture

Each **state** is a named pose: one goal per mechanism (a height, an angle, a roller voltage).
Each **edge** is a transition the robot is allowed to make. A request for a state follows the
shortest path through the graph, one edge at a time. This is Manta's graph
(`starforge-manta`, `superstructure/MantaStates.java`), built from 6328's 2025 robot. Its one
hazard: while the carriage **travels** above 0.28 m the dispenser must point at or below -10°, or
it hits the elevator's cross members. Standing still, it may tilt up: L1 scores at 0° with the
elevator at 0.48 m.

```mermaid
flowchart LR
  Stow <--> Intake
  Stow <-->|dispenser, then elevator| L1Lift
  L1Lift <-->|tilt once settled| L1
  Stow <-->|dispenser, then elevator| L2
  Stow <-->|dispenser, then elevator| L3
  Stow <-->|dispenser, then elevator| L4
  L2 <--> L3
  L3 <--> L4
  Stow <-->|dispenser, then elevator| AlgaeStow
  AlgaeStow <--> AlgaeLow
  AlgaeLow <--> AlgaeHigh
```

Going from Stow to L4 points the dispenser down first, then raises the elevator; the way back
lowers the elevator first, then tilts the dispenser back to stow. L1 is only reached through
L1Lift (L1 height, dispenser still down), so going from L1 to L4 takes `L1>L1Lift>Stow>L4`: the
dispenser tilts down before the elevator moves at all. There is no edge from L1 to L4, so the robot
can never try it.

## What the library gives you

| Piece | Class | Where |
| --- | --- | --- |
| A named pose | `SuperstructureState` | `superstructure/SuperstructureState.java` |
| States and allowed edges | `StateGraphBuilder`, `StateGraph` | `superstructure/StateGraphBuilder.java:38` (`build`) |
| Joint order inside an edge | `EdgePlan` (`parallel()`, `first(...).then(...)`) | `superstructure/EdgePlan.java` |
| Safety rules | `SafetyConstraint`, `StowedBelowHeight`, `KeepOutZone`, `KeepOutWhileMoving` | `superstructure/constraint/` |
| The logic (plain Java, tested) | `GraphFollower` | `superstructure/GraphFollower.java:71` (`update`) |
| One edge: rules, settle, timeout | `EdgeRun` | `superstructure/EdgeRun.java:38` |
| Boot homing and re-home | `HomingSequence`, `MechanismHoming`, `OnHomingTimeout` | `superstructure/` |
| The subsystem | `Superstructure` (runs a `SuperstructureCycle`) | `superstructure/Superstructure.java:38`, `SuperstructureCycle.java:22` |
| Its log keys | `AdvantageKitSuperstructureRecorder` | `superstructure/AdvantageKitSuperstructureRecorder.java:39` |
| Mechanism adapters | `ElevatorJoint`, `PivotJoint`, `RollerVoltsJoint` | `superstructure/joint/` |
| Commands | `GoToState`, `GoThroughStates`, `ScoreAtState`, `RehomeSuperstructure` | `superstructure/command/` |
| Log viewer | `starforge graph LOG` | `tools/starforge_tools/cli/graph_command.py` |

## Step 1: wrap the mechanisms as joints

The superstructure talks to mechanisms through `SuperstructureJoint` (`GoalSettable` plus
`AtGoal`, a position, the last goal and `hold()`). The adapters are a few lines over the existing
subsystems:

```java
SuperstructureJoint elevator = new ElevatorJoint(mechanisms.elevator());   // meters
SuperstructureJoint dispenser = new PivotJoint(mechanisms.dispenser());   // radians
SuperstructureJoint tunnel = new RollerVoltsJoint(mechanisms.tunnel());   // volts, always at goal
```

The order you list joints in later is the order of the goals in every state.

## Step 2: define the states and the graph

States are your constants, not a library enum: a plain class of `static final` states is enough.

```java
public final class MantaStates {
  public static final SuperstructureState STOW =
      new SuperstructureState("Stow", 0.025, Math.toRadians(10.5));
  public static final SuperstructureState L1_LIFT =
      new SuperstructureState("L1Lift", 0.48, Math.toRadians(-12.0));
  public static final SuperstructureState L1 =
      new SuperstructureState("L1", 0.48, 0.0);
  public static final SuperstructureState L4 =
      new SuperstructureState("L4", 1.81, Math.toRadians(-48.0));
  ...
}

EdgePlan dispenserDownFirst = EdgePlan.first(dispenser).then(elevator);
StateGraph graph =
    new StateGraphBuilder(elevator, dispenser)
        .state(STOW).state(INTAKE).state(L1_LIFT).state(L1).state(L2).state(L3).state(L4)
        .state(ALGAE_STOW).state(ALGAE_LOW).state(ALGAE_HIGH)
        .twoWay(STOW, INTAKE, EdgePlan.parallel())
        .twoWay(STOW, L1_LIFT, dispenserDownFirst)
        .twoWay(L1_LIFT, L1, EdgePlan.parallel())
        .twoWay(STOW, L4, dispenserDownFirst)
        .twoWay(L3, L4, EdgePlan.parallel())
        ...
        .build();
```

Manta's tunnel roller runs from sensors, so it is not a joint; a roller whose voltage belongs to
the pose would be a third joint (`RollerVoltsJoint`) with a third goal in every state.

`build()` checks that every state has one goal per joint, that names are unique and that every
edge joins two added states (`StateGraphTest.rejects...`). It then runs a breadth-first search from
every state and stores the next hop and the path text for every pair
(`superstructure/ShortestPaths.java:35`), so following the graph allocates nothing. Ties between
equally short paths go to the state added first (`StateGraphTest.oneWayEdgesAreNotTakenBackwards`).

**Ordering inside one edge.** `EdgePlan.parallel()` moves every joint at once.
`EdgePlan.first(dispenser).then(elevator)` moves the dispenser, waits until it has settled, then
moves the elevator; any joint no step names moves in a last step. `twoWay(a, b, plan)` adds the
way back with the steps reversed, so "dispenser down, then elevator up" comes back as "elevator
down, then dispenser back" (`StateGraphTest.twoWayEdgeReversesTheStepsOnTheWayBack`). A joint
moves once per edge, so a pose that needs a joint to move twice (dispenser down, elevator up, then
dispenser up again, as L1 does) is split with an intermediate state such as L1Lift.

## Step 3: safety rules

A `SafetyConstraint` is checked before each joint is sent to its goal. While it blocks, the joint
is not commanded, and its name is logged as `Superstructure/BlockedBy`. Rules read the other
joints' positions **and** their last goals, so a joint already sent somewhere counts as being on
its way there. That is what stops two joints commanded in the same loop from passing each other's
check (`SafetyConstraintTest.pivotMayNotLeaveStowedWhileTheElevatorIsHeadingLow`).

| Rule | Blocks |
| --- | --- |
| `StowedBelowHeight(name, elevator, height, pivot, stowed, tolerance)` | the elevator going below `height` unless the pivot is (and stays) within `tolerance` of `stowed`; the pivot leaving stowed while the elevator is, or is heading, below `height` (`constraint/StowedBelowHeight.java:40`) |
| `KeepOutZone(name, first, ZoneRange, second, ZoneRange)` | a move whose swept range, together with the other joint's range, overlaps the box, moving or still; touching the edge is allowed (`constraint/KeepOutZone.java:38`) |
| `KeepOutWhileMoving(name, carrier, ZoneRange, guarded, ZoneRange)` | the box only while the carrier moves: the guarded joint entering its range while the carrier is in (or heading into) its range and not settled at its goal; the carrier starting a move through its range while the guarded joint is in (or heading into) its range. Re-sending a settled carrier its own goal is not a move (`constraint/KeepOutWhileMoving.java:41`) |

Manta's cross member rule (`starforge-manta`, `superstructure/CrossMember.java`):

```java
SafetyConstraint[] rules = {
  new KeepOutWhileMoving("CrossMember",
      elevator, new ZoneRange(0.28, ElevatorConstants.MAX_TRAVEL_METERS),
      dispenser, new ZoneRange(Math.toRadians(-10.0), DispenserConstants.CONFIG.travel().maximum()))
};
```

With it, the dispenser can tilt to 0° at L1 only after the elevator has settled there, and the
elevator cannot leave L1 until the dispenser is back below -10°. A `KeepOutZone` with the same box
would forbid L1 at 0° altogether; that is what Manta had to work around before this rule existed
(L1 at -11°). `StowedBelowHeight` is for the opposite kind of robot, whose pivot must be tucked in
low; the test fixture `MantaLikeSuperstructure` uses a made-up one (`DispenserStowedLow` below
0.40 m), not Manta's real hazard. `CrossMemberSuperstructureTest` checks the real one with 6328's
numbers: L1 at 0°, every pair of states visited with zero loops where the elevator moved above
0.28 m with the dispenser above -10°, and a plan that tilts before lifting blocked by the rule.

!!! warning "Rules are a second line of defence"
    A rule is checked when a joint is about to be commanded, not again while it moves. Put the
    safe order in the edge's `EdgePlan`; the rules catch a wrong plan or an unexpected position. A
    blocked edge that never unblocks ends in the edge timeout below.

## Step 4: completion, timeout and hold

A step is done when every joint in it has been `atGoal()` for `TransitionTiming.settleSeconds`
in a row (the debounce, `EdgeRun.java:109`). An edge that takes longer than
`TransitionTiming.timeoutSeconds` stops: each joint the step had commanded holds where it is, the
superstructure goes to `HOLDING`, `BlockedBy` reads `TimedOut` and an error `Alert` says
`Superstructure: Stow->L4 timed out; holding` (`GraphFollower.java:229`,
`GraphFollowerTest.timeoutHoldsWhereItIsAndRaisesTheAlarm`). It stays there until a new request;
a successful edge clears the alert.

**A new goal mid-edge never jumps.** The superstructure either finishes the edge it is on, or
turns back along the reverse edge when that edge exists and the start of the edge is closer to the
new goal; on a tie it finishes the edge (`GraphFollower.java:236`). Asking for Intake while half
way up to L4 turns back to Stow without the dispenser moving
(`MantaLikeSuperstructureTest.switchingFromL4ToIntakeHalfWayUpTurnsBackWithoutMovingTheDispenser`).

**Enable and disable** follow `HoldOnEnable` ([page 3](03-add-a-mechanism.md)): disabled mid-edge it
pauses in `HOLDING`; on an enable with no request this enable it forgets the old goal and stays put
(`GraphFollowerTest.disablingMidEdgeHoldsAndEnablingDoesNotResume`). A request made in
`autonomousStart` counts, so the auto's first state goes ahead. A request made while disabled is
dropped (`requestWhileDisabledIsDroppedOnEnable`).

## Step 5: homing

Mechanisms with a relative encoder must be homed before any transition. List them in a
`HomingSequence`; they home one at a time, in that order, on the **first enable**, before any
edge, at the home state (the state passed to `GraphFollower` as where the robot starts):

```java
SuperstructureAlarms alarms = new AlertSuperstructureAlarms();
HomingSequence homing =
    new HomingSequence(
        alarms,
        new MechanismHoming("Elevator", mechanisms.elevator(), ElevatorConstants.HOMING,
            2.0, OnHomingTimeout.TRUST_BOOT_POSITION));
```

- **The auto waits.** `GoToState` finishes only when the superstructure is at the state *and*
  homed, so an auto that starts with `new GoToState(superstructure, L4)` homes first and then goes
  (`MantaLikeSuperstructureTest.autoHomesTheElevatorThenGoesStraightToL4`). Nothing else in the
  auto needs to know about homing, so homing no longer fights the auto for the elevator.
- **Timeout.** Each mechanism has its own timeout. When it expires the mechanism stops and an error
  `Alert` says `Superstructure: Elevator homing timed out after 2.0 s`. `TRUST_BOOT_POSITION` then
  counts it as homed (the robot was set up on its stops, so the boot reading is right);
  `STAY_UNHOMED` blocks every transition (`BlockedBy` = `Homing:Elevator`) until a re-home works
  (`SuperstructureHomingTest`).
- **Re-home.** `RehomeSuperstructure` (or `superstructure.requestRehome()`) first travels to the
  home state through the graph, homes again, then goes on to the last goal
  (`SuperstructureHomingTest.rehomeTravelsHomeFirstThenReturnsToTheGoal`).
- **Disabled while homing**, the run stops and starts again on the next enable.

Mechanisms with an absolute encoder need no entry; use `HomingSequence.none(alarms)` when none
home. Outside a superstructure, `HomeToHardStop` now takes the same optional timeout and raises
its own alert (`mechanism/command/HomeToHardStop.java:30`).

## Step 6: wire the subsystem

```java
GraphFollower follower =
    new GraphFollower(graph, MantaStates.STOW, rules,
        new TransitionTiming(0.1, 3.0), homing, new DriverStationEnableState(), alarms);
Superstructure superstructure = new Superstructure(follower, new ReplayedClock());

operator.a().onTrue(new GoToState(superstructure, MantaStates.INTAKE));
operator.y().onTrue(new ScoreAtState(superstructure, MantaStates.L4,
    new EjectUntilClear(mechanisms.tunnel(), ...), MantaStates.STOW));
operator.rightBumper().onTrue(new RehomeSuperstructure(superstructure));
superstructure.atState(MantaStates.INTAKE).whileTrue(new RunRollerUntilPiece(...));
```

The `Superstructure` subsystem runs one `SuperstructureCycle` in `periodic`: `follower.update` on
the injected clock's seconds, then the recorder logs (`SuperstructureCycle.java:22`). The clock is
`ReplayedClock`, AdvantageKit's loop timestamp, so an AdvantageKit replay reproduces every edge,
settle and timeout; `new Superstructure(follower)` uses it too. Never give it `FpgaClock` or read
`Timer.getMonotonicTimestamp()` for it: replay would differ on `EdgeElapsedSeconds`, `Edge` and `Next`,
as Manta's did (decision D20 on [page 12](12-decisions.md)). A third constructor argument swaps the
`SuperstructureRecorder` for a robot that logs elsewhere.

For LEDs and other feedback, read it through `phase()`, `isMoving()`, `currentState()`,
`goalState()`, `isHomed()` and `isAt(state)` (`Superstructure.java:58`), never by copying its log
keys.

Its commands require only the `Superstructure`; do not also schedule the mechanisms' own commands
(`MoveToHeight`, default commands) while it drives them, or they will fight. A roller that runs
from sensors (eject until clear) stays a separate command, as in `ScoreAtState`.

## What it logs

| Key | Meaning |
| --- | --- |
| `Superstructure/Graph` | the graph as Mermaid text, logged once on the first loop |
| `Superstructure/Current` | the last state it was safely at |
| `Superstructure/Goal` | the requested state |
| `Superstructure/Next` | the state the active edge leads to, empty when not on an edge |
| `Superstructure/Path` | the remaining path, for example `L4>Stow>Intake` |
| `Superstructure/Edge` | the active edge, for example `Stow->L4`, empty when not on one |
| `Superstructure/Phase` | `IDLE`, `MOVING`, `HOLDING` or `HOMING` |
| `Superstructure/EdgeElapsedSeconds` | time on the active edge |
| `Superstructure/BlockedBy` | a rule's name, `Homing:<Name>`, `TimedOut`, `NoPath`, or empty |
| `Superstructure/Homed` | every mechanism homed |

Paste `Superstructure/Graph` into any Mermaid viewer (or this Book) to see the graph.
`starforge graph LOG` prints the path the robot took and the time spent on each edge
([page 5](05-use-the-tools.md), [appendix C](19-appendix-cli-flags.md)):

```text
path: Stow (0.000) -> L4 (1.500) -> Stow (4.000)

start s  edge          seconds  outcome
-------  ------------  -------  -------
0.500    Stow->L4      1.000    done
3.000    L4->Stow      1.000    done
5.000    Stow->Intake  0.000    open
```

## Testing it

All the logic is in plain classes (`GraphFollower`, `EdgeRun`, `StateGraph`, the rules), so it is
tested without HAL or the command library ([page 7](07-write-a-test.md)). `FakeJoint` moves a
fixed step per loop; `SimElevatorJoint` and `SimPivotJoint` wrap the plain-Java elevator and pivot
sims, so `MantaLikeSuperstructureTest` runs the real profiles, the carriage-mounted dispenser and
hard-stop homing, and counts every loop where the dispenser is out below the safe height (zero).
`CrossMemberSuperstructureTest` does the same for Manta's real cross member rule with fake joints.
`SuperstructureReplayTest` runs a log-then-replay: it records the joints' positions and every
logged value, then replays the positions on a clock ten times faster; on the logged loop time the
outputs match loop for loop, on wall time they do not. Test a robot's own graph the same way:
build it with sim or fake joints, request states, loop, and assert the path and the safety count.

## How Manta uses it

Manta (`starforge-manta`) builds its superstructure in `di/SuperstructureContainer.java` over the
elevator and the dispenser: `MantaStates.graph`, the `CrossMember` rule and elevator homing on the
first enable, on `new Superstructure(follower, new ReplayedClock())`. What it gets right, and the
earlier version of this page had backwards:

1. **Dispenser first, then elevator.** Every edge that takes the carriage above the cross members
   is `EdgePlan.first(dispenser).then(elevator)`; the way back lowers the elevator first. The low
   end is safe with the dispenser out, so there is no `StowedBelowHeight` rule on this robot.
2. **A keep-out zone above 0.28 m that applies only while moving.** `CrossMember.rule` is a
   `KeepOutWhileMoving` box: elevator above 0.28 m, dispenser above -10°.
3. **L1 at 0° through L1Lift.** L1 is (0.48 m, 0°), as 6328 scored it; the only way in and out is
   L1Lift (0.48 m, -12°). `MantaStatesTest` travels every pair of states with zero loops where the
   elevator moved above the cross members with the dispenser up.
4. **LEDs on the library's logged inputs.** `MantaFeedback` uses `ReplayedClock` and
   `AdvantageKitStatusInputs`, so its own `LoggedClock`, `LoggedBatteryMonitor` and
   `ReplayableSuperstructure` workarounds are gone. Its `tools/sim/check_sim.sh` replay matches
   with no differing values.

The slam intake, the climber and the rollers stay outside the graph; nothing they do can hit the
dispenser.

## Moving to Commands v3 later

The graph logic does not depend on the command library: `GraphFollower` takes the time as a
number and talks to `SuperstructureJoint`s. Only `Superstructure` (a `SubsystemBase`), the four
commands and `atState`'s `Trigger` are command-library code, about 150 lines. When Commands v3 is
stable *(inferred: its 2027 API is not checked here)*:

1. Keep `StateGraph`, `GraphFollower`, the rules, the homing classes and all their tests.
2. Rewrite `Superstructure` as a v3 mechanism whose periodic calls `follower.update(now)`.
3. Rewrite `GoToState` as a v3 command body: request, then yield until `isAt(state)`;
   `ScoreAtState` and `GoThroughStates` become sequences of those.
4. Replace `AtStateCondition` with the v3 trigger type.

Nothing in a robot's states, graph or rules changes.
