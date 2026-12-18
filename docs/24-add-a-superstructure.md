# 24. Add a superstructure

A superstructure moves several mechanisms together, safely: an elevator, a pivot on its carriage
and a roller, going from "stowed" to "score on L4" without the pivot hitting the frame on the way.
This page wires Starforge's state graph into a robot. Library paths are relative to
`starforge-lib/src/main/java/org/team11785/starforge/`. Why the library owns a state graph instead
of waiting for WPILib Commands v3 is decision D17 on [page 12](12-decisions.md).

You need the mechanisms from [page 3](03-add-a-mechanism.md) and their homing settings
([page 17](17-appendix-config-records.md), `HomingSettings`).

## The idea in one picture

Each **state** is a named pose: one goal per mechanism (a height, an angle, a roller voltage).
Each **edge** is a transition the robot is allowed to make. A request for a state follows the
shortest path through the graph, one edge at a time. This is the Manta-like graph from the tests
(`MantaLikeSuperstructure.java` under `starforge-lib/src/test/java/.../superstructure/`):

```mermaid
flowchart LR
  Stow <--> Intake
  Stow <-->|elevator, then dispenser| L1
  Stow <-->|elevator, then dispenser| L2
  Stow <-->|elevator, then dispenser| L3
  Stow <-->|elevator, then dispenser| L4
  L2 <--> L3
  L3 <--> L4
  Stow <-->|elevator, then dispenser| AlgaeLow
  AlgaeLow <--> AlgaeHigh
```

Going from L4 to Intake takes the path `L4>Stow>Intake`: dispenser in, elevator down, then the
intake pose. There is no edge from L1 to L4, so the robot can never try it.

## What the library gives you

| Piece | Class | Where |
| --- | --- | --- |
| A named pose | `SuperstructureState` | `superstructure/SuperstructureState.java` |
| States and allowed edges | `StateGraphBuilder`, `StateGraph` | `superstructure/StateGraphBuilder.java:38` (`build`) |
| Joint order inside an edge | `EdgePlan` (`parallel()`, `first(...).then(...)`) | `superstructure/EdgePlan.java` |
| Safety rules | `SafetyConstraint`, `StowedBelowHeight`, `KeepOutZone` | `superstructure/constraint/` |
| The logic (plain Java, tested) | `GraphFollower` | `superstructure/GraphFollower.java:71` (`update`) |
| One edge: rules, settle, timeout | `EdgeRun` | `superstructure/EdgeRun.java:38` |
| Boot homing and re-home | `HomingSequence`, `MechanismHoming`, `OnHomingTimeout` | `superstructure/` |
| The subsystem and its log keys | `Superstructure` | `superstructure/Superstructure.java:38` |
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
      new SuperstructureState("Stow", 0.025, Math.toRadians(10.0), 0.0);
  public static final SuperstructureState INTAKE =
      new SuperstructureState("Intake", 0.0, Math.toRadians(10.0), 1.5);
  public static final SuperstructureState L4 =
      new SuperstructureState("L4", 1.62, Math.toRadians(-48.0), 0.0);
  ...
}

EdgePlan elevatorThenDispenser = EdgePlan.first(elevator).then(dispenser);
StateGraph graph =
    new StateGraphBuilder(elevator, dispenser, tunnel)
        .state(STOW).state(INTAKE).state(L1).state(L2).state(L3).state(L4)
        .state(ALGAE_LOW).state(ALGAE_HIGH)
        .twoWay(STOW, INTAKE, EdgePlan.parallel())
        .twoWay(STOW, L4, elevatorThenDispenser)
        .twoWay(L3, L4, EdgePlan.parallel())
        ...
        .build();
```

`build()` checks that every state has one goal per joint, that names are unique and that every
edge joins two added states (`StateGraphTest.rejects...`). It then runs a breadth-first search from
every state and stores the next hop and the path text for every pair
(`superstructure/ShortestPaths.java:35`), so following the graph allocates nothing. Ties between
equally short paths go to the state added first (`StateGraphTest.oneWayEdgesAreNotTakenBackwards`).

**Ordering inside one edge.** `EdgePlan.parallel()` moves every joint at once.
`EdgePlan.first(elevator).then(dispenser)` moves the elevator, waits until it has settled, then
moves the dispenser; any joint no step names moves in a last step. `twoWay(a, b, plan)` adds the
way back with the steps reversed, so "elevator up, then dispenser out" comes back as "dispenser in,
then elevator down" (`StateGraphTest.twoWayEdgeReversesTheStepsOnTheWayBack`).

## Step 3: safety rules

A `SafetyConstraint` is checked before each joint is sent to its goal. While it blocks, the joint
is not commanded, and its name is logged as `Superstructure/BlockedBy`. Rules read the other
joints' positions **and** their last goals, so a joint already sent somewhere counts as being on
its way there. That is what stops two joints commanded in the same loop from passing each other's
check (`SafetyConstraintTest.pivotMayNotLeaveStowedWhileTheElevatorIsHeadingLow`).

| Rule | Blocks |
| --- | --- |
| `StowedBelowHeight(name, elevator, height, pivot, stowed, tolerance)` | the elevator going below `height` unless the pivot is (and stays) within `tolerance` of `stowed`; the pivot leaving stowed while the elevator is, or is heading, below `height` (`constraint/StowedBelowHeight.java:40`) |
| `KeepOutZone(name, first, ZoneRange, second, ZoneRange)` | a move whose swept range, together with the other joint's range, overlaps the box; touching the edge is allowed (`constraint/KeepOutZone.java:38`) |

```java
SafetyConstraint[] rules = {
  new StowedBelowHeight("DispenserStowedLow", elevator, 0.40, dispenser,
      Math.toRadians(10.0), Math.toRadians(3.0)),
  new KeepOutZone("Bumper", elevator, new ZoneRange(0.0, 0.3),
      dispenser, new ZoneRange(Math.toRadians(-90.0), Math.toRadians(-40.0)))
};
```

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
`autonomousInit` counts, so the auto's first state goes ahead. A request made while disabled is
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
        new TransitionTiming(0.04, 3.0), homing, new DriverStationEnableState(), alarms);
Superstructure superstructure = new Superstructure(follower);

operator.a().onTrue(new GoToState(superstructure, MantaStates.INTAKE));
operator.y().onTrue(new ScoreAtState(superstructure, MantaStates.L4,
    new EjectUntilClear(mechanisms.tunnel(), ...), MantaStates.STOW));
operator.rightBumper().onTrue(new RehomeSuperstructure(superstructure));
superstructure.atState(MantaStates.INTAKE).whileTrue(new RunRollerUntilPiece(...));
```

The `Superstructure` subsystem calls `follower.update(Timer.getFPGATimestamp())` in `periodic`,
then logs. Its commands require only the `Superstructure`; do not also schedule the mechanisms' own
commands (`MoveToHeight`, default commands) while it drives them, or they will fight. A roller
that runs from sensors (eject until clear) stays a separate command, as in `ScoreAtState`.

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
Test a robot's own graph the same way: build it with sim joints, request states, loop, and assert
the path and the safety count.

## What Manta changes to use it

Manta (`starforge-manta`) today composes `MoveToHeight` and `MoveToAngle` in parallel groups
(`Stow`, `MoveToPlacement`) and homes with its own `HomeElevator` wrapper inside the auto
(`ElevatorConstants.java:94`, `ScoreOneCoralAuto`). With the superstructure *(inferred: not yet
done in the Manta repo)*:

1. Add a `MantaStates` class: Stow, Intake, L2-L4 from `DispenserGeometry.placementFor`, algae.
2. Build the graph, the rules and a `HomingSequence` with `ElevatorConstants.HOMING` in
   `MantaMechanisms` or `RobotContainer`; create one `Superstructure`.
3. Replace `Stow`, `MoveToPlacement` and `HomeElevator` with `GoToState`/`ScoreAtState`; the auto
   becomes `new GoToState(superstructure, L4)` in parallel with the drive, with no homing step.
4. Bind the re-home button to `RehomeSuperstructure`.
5. Keep the slam intake out of the graph unless it can collide with the dispenser; the elevator's
   fast stow profile stays a `UseMotionConstraints` before the request.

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
