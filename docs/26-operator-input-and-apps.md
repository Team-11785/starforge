# 26. Operator input and apps

How the operator tells the robot *where* to score, and how the robot tells the operator what it is
doing. The scoring targets are **data** (a `TargetGrid`), the operator's choice is a **logged
input** (decision D21 on [page 12](12-decisions.md)), and the choice can come from a tablet app, a
button box or a script. Everything on the robot side runs in JUnit and in the template's sim; the
app has run against a sim robot through the relay, not yet on the Autel pad
([page 16](16-open-questions.md#operator-input)).

| Package | What |
| --- | --- |
| `operator` | `TargetGrid`, `TargetGridBuilder`, `OperatorTarget`, `PieceType`, `TargetGridJson`; `OperatorSelection`; the glue: `SelectedTargetGoal`, `SelectedState`, `StatesByName`, `FilledTargets`, `SelectedPieceLeds`, `OperatorTargeting` |
| `operator.io` | `OperatorSelectionIO`, `OperatorSelectionIOInputs` (`@AutoLog`), `OperatorSelectionIONT4`, `OperatorSelectionIOSim`, `OperatorSelectionIONone`, `SelectionMessage`, `HeartbeatWatch`, `OperatorTopics` |
| `operator.buttonbox` | `OperatorSelectionIOButtonBox`, `ButtonBoxConfig`, `TargetButton`, `PieceButton`, `ButtonPresses`, `GenericHidButtonPresses` |
| `operator.status` | `OperatorStatusPublisher`, `OperatorStatusSources`, `OperatorStatusOutput` (`OperatorStatusOutputNT4`), `SuperstructureStatus` (`SuperstructureSubsystemStatus`, `GraphFollowerStatus`), `HeldPiece` |
| `operator.command` | `AlignAndScoreSelected`, `GoToSelectedState`, `MarkSelectedFilled`, `DriveToPoseAtGoal` |
| `tools/.../io/relay`, `cli/operator_relay_command.py` | `starforge operator-relay`: the laptop end of the USB link |
| `starforge-operator` (separate repo) | the Android app: Kotlin, Jetpack Compose, a pure-Kotlin NT4 client |

## The picture

```mermaid
flowchart LR
  subgraph PAD["Operator pad (Android, USB to the laptop)"]
    UI[Compose grid + status bar] --> VM[OperatorViewModel]
    VM --> REPO[Nt4OperatorRepository]
    REPO --> NT4C[OkHttpNt4Client]
  end
  subgraph DS["Driver Station laptop"]
    ADB["adb reverse tcp:5810 tcp:5811"] --> RELAY["starforge operator-relay :5811"]
  end
  subgraph ROBOT["roboRIO 10.TE.AM.2 (or the sim on localhost)"]
    NTS[NT4 server :5810] --> IO[OperatorSelectionIONT4]
    BOX[Button box: USB HID on the DS] --> BIO[OperatorSelectionIOButtonBox]
    IO --> IN["OperatorSelectionIOInputs<br/>logged: Operator/Selection"]
    BIO --> IN
    IN --> SEL[OperatorSelection]
    SEL --> GOAL[SelectedTargetGoal] --> D2P[DriveToPose]
    SEL --> ST[SelectedState] --> SS[Superstructure]
    SEL --> LED[SelectedPieceLeds] --> LEDS[LedStatus]
    SEL --> PUB[OperatorStatusPublisher]
    SS --> PUB
    D2P --> PUB
    PUB --> NTS
  end
  NT4C -- "ws://localhost:5810 over USB" --> ADB
  RELAY -- "TCP over the field network" --> NTS
```

The app publishes one string, `sequence|targetId|pieceType`, and a heartbeat counter. The robot
reads them into `@AutoLog` inputs, so replay sees exactly the choices the robot saw
(`OperatorSelectionReplayTest`). Only after logging does `OperatorSelection` decide anything: a
new sequence number is accepted when the target is in the grid and takes the piece, otherwise the
last good choice stays (`OperatorSelection.java:40`). The robot then publishes back what it
accepted, so the app shows the robot's view, not its own guess.

## Wiring at competition

No wireless is allowed at the driver station, so the pad talks to the robot through the Driver
Station laptop's USB port:

1. Pad: developer mode, USB debugging on, the app installed (see the app's README). **Airplane
   mode on**; on the Autel Smart Controller also stop the drone radio (SkyLink), see
   [the rules warning](#rules-warning).
2. Plug the pad into the DS laptop. On the laptop, once per session:

    ```bash
    tools/starforge.sh operator-relay --team 11785     # robot at 10.117.85.2:5810
    ```

    It runs `adb reverse tcp:5810 tcp:5811` itself when `adb` is on PATH (`--no-adb` to skip), then
    forwards every connection on laptop port 5811 to the robot's NetworkTables port, bytes
    unchanged: NT4 is a WebSocket over TCP, so nothing needs decoding.
3. The app connects to `ws://localhost:5810` (its default), which `adb reverse` carries over the
   cable to the relay. The status bar turns green when the robot answers.

In sim, leave out `--team`: the relay forwards to `localhost:5810`, the sim's NT4 server. The relay
listens on 5811 so it never fights the sim (or AdvantageScope) for 5810.

```text
$ starforge operator-relay --port 5811
adb reverse: the pad's localhost:5810 -> laptop :5811
relaying laptop :5811 -> robot localhost:5810; Ctrl+C to stop
app 127.0.0.1:50238 <-> robot localhost:5810
```

All flags are in [appendix C](19-appendix-cli-flags.md#starforge-operator-relay).

## The grid is data

A season's targets are built once in robot code with `TargetGridBuilder` and never hard-coded in
the app. Each target has an id, a cell (column, row, group), the pieces it takes, the scoring pose
for the **blue** alliance and the name of the superstructure state that reaches it. The 2023 grid
(`src/test/java/.../operator/chargedup/ChargedUpGrid.java`) is the worked example: test data, not
robot API.

```java
TargetGridBuilder builder =
    new TargetGridBuilder("ChargedUp2023", 9, 3)
        .mirroredForRed()
        .piece(new PieceType("Cone", RgbColor.YELLOW))
        .piece(new PieceType("Cube", RgbColor.PURPLE));
builder.target("C2-High", 1, 2, "Left", List.of("Cube"), nodePose, "CubeHigh");
TargetGrid grid = builder.build();
```

The 2023 node poses come from WPILib's `k2023ChargedUp` AprilTag layout: blue tags 6, 7 and 8 face
out of the middle (cube) column of the left, co-op and right grids, the cone columns are 22 in to
either side, and the robot stands 13.8 in (tag to grid edge) plus half its length in front of the
tag, facing the grid (`ChargedUpGridTest.theCoopCubeColumnLinesUpWithItsTag`,
`columnsStepTwentyTwoInchesFromTheDriversLeft`). The 13.8 in is *(inferred from the 2023 field
drawings)*.

`TargetGridJson.write(grid)` turns it into the JSON the app draws (format 1). The robot writes it
once, at startup, and publishes it on `/Operator/Grid`. Abridged from
`src/test/resources/.../operator/chargedup/charged-up-grid.json`, which
`ChargedUpGridTest.jsonMatchesTheCheckedInExample` keeps equal to the code:

```json
{
  "format": 1,
  "name": "ChargedUp2023",
  "columns": 9,
  "rows": 3,
  "mirroredForRed": true,
  "pieces": [
    { "id": "Cone", "color": "#FFC800" },
    { "id": "Cube", "color": "#8000FF" }
  ],
  "targets": [
    {
      "id": "C2-High", "column": 1, "row": 2, "group": "Left", "pieces": ["Cube"],
      "x": 1.82795, "y": 4.424426, "headingDegrees": 180.0, "state": "CubeHigh"
    }
  ]
}
```

| Field | Meaning |
| --- | --- |
| `format` | 1. The app refuses any other number rather than draw a grid it does not understand |
| `columns`, `rows` | grid size; row 0 is the bottom row, column 0 the blue drivers' left |
| `mirroredForRed` | true on a mirrored field (2023, 2024): the red operator sees the columns reversed, so the app draws them reversed when the robot says it is red |
| `pieces[].color` | `#RRGGBB`, the same color the LEDs show for that piece |
| `targets[].group` | cells with the same group are drawn together (2023: the three grids) |
| `targets[].pieces` | pieces the target takes; a choice with another piece is refused by the robot |
| `x`, `y`, `headingDegrees` | the robot's scoring pose, blue origin; flipped for red by `FieldSymmetry` on the robot |
| `state` | a `SuperstructureState` name; `StatesByName.requireEveryTargetState` checks them all at startup |

## Topics

`operator.io.OperatorTopics` and the app's `OperatorTopics` are one contract: change both together.

| Topic | Type | Direction | Meaning |
| --- | --- | --- | --- |
| `/Operator/App/Selection` | string | app to robot | `sequence|targetId|pieceType` (`SelectionMessage`) |
| `/Operator/App/Heartbeat` | int | app to robot | counts up every 100 ms; the app is "connected" while it changed in the last 0.5 s (`HeartbeatWatch`) |
| `/Operator/Grid` | string | robot to app | the grid JSON |
| `/Operator/Status/SelectedTarget`, `SelectedPiece` | string | robot to app | what the robot accepted |
| `/Operator/Status/Filled` | boolean[] | robot to app | filled flags in grid order (`FilledTargets`) |
| `/Operator/Status/HeldPiece` | string | robot to app | `HeldPiece.heldPieceId()`, empty when holding nothing |
| `/Operator/Status/Phase`, `CurrentState`, `GoalState`, `AtState` | string, bool | robot to app | from `Superstructure.phase()`, `currentState()`, `goalState()`, `isAt(goal)` |
| `/Operator/Status/Aligned` | boolean | robot to app | `AlignAndScoreSelected.aligned()` or any `AtGoal` |
| `/Operator/Status/MatchTime`, `RedAlliance` | double, bool | robot to app | from `MatchState` |
| `/Operator/Status/ErrorCount` | int | robot to app | logged alert count; the app also reads WPILib's `/SmartDashboard/Alerts/errors` for the texts |

`OperatorStatusPublisher` sends a value only when it changed, compares primitives and the same
string objects, and allocates nothing per loop (`OperatorStatusPublisherTest.aQuietLoopSendsNothing`).

## Wire it into a robot

```java
OperatorSelectionIOInputsAutoLogged inputs = new OperatorSelectionIOInputsAutoLogged();
OperatorSelectionIO io =
    mode == RobotMode.REPLAY
        ? new OperatorSelectionIONone()
        : new OperatorSelectionIONT4(new FpgaClock());
OperatorSelection selection =
    sensors.add(new OperatorSelection(grid, io, inputs,
        new AdvantageKitInputsLog("Operator/Selection", inputs)));

OperatorTargeting targeting =
    new OperatorTargeting(selection, new MirroredFieldSymmetry(layout.getFieldLength()),
        new DriverStationAlliance(), new StatesByName(graph), States.STOW);
AlignAndScoreSelected score =
    new AlignAndScoreSelected(drive, alignController, superstructure, targeting,
        new EjectUntilClear(intake, EJECT_SETTINGS), States.STOW);
driver.rightBumper().whileTrue(score);

leds.addSource(new SelectedPieceLeds(selection, leds, PIECE_REQUEST_PRIORITY));
operatorStatus =
    new OperatorStatusPublisher(
        new OperatorStatusSources(selection, targeting.filled(), heldPiece,
            new SuperstructureSubsystemStatus(superstructure), score.aligned(),
            new DriverStationMatchState(), statusInputs.alerts()),
        new OperatorStatusOutputNT4());
```

- `OperatorSelectionIONT4` times the heartbeat on `FpgaClock`: it is a measurement, and its result
  is logged, so replay does not need the clock (D20).
- Call `operatorStatus.update()` once per loop after the scheduler. `selection` is refreshed with the
  other sensors, before the scheduler.
- `AlignAndScoreSelected` reads the selection **when it starts**: drive to the target in parallel
  with `GoToSelectedState`, run the scoring action, `MarkSelectedFilled`, then go to the leave
  state. A new choice mid-score takes effect on the next press.
- `SelectedTargetGoal` holds the robot where it is when nothing is selected, instead of driving to
  a stale pose. `SelectedState` falls back to the state you pass (stow).
- `SelectedPieceLeds` shows the selected piece's color so the human player knows what to bring. Put
  its priority between `LedPriority.INTAKING` (20) and `PIECE_HELD` (30), for example 25.
- `FilledTargets` only knows what the robot marked; a missed piece is cleared with `markEmpty`.

## The button box

An Arduino Leonardo/Micro or a Raspberry Pi Pico running a USB HID joystick sketch shows up in the
Driver Station like a controller (up to 32 buttons per device). Map its buttons to targets:

```java
ButtonBoxConfig box =
    new ButtonBoxConfig(
        BUTTON_BOX_PORT,
        List.of(new TargetButton(1, "C1-High"), new TargetButton(2, "C2-High")),
        List.of(new PieceButton(28, "Cone"), new PieceButton(29, "Cube")),
        "Cone");
OperatorSelectionIO io = new OperatorSelectionIOButtonBox(box);
```

A target button selects its target with the current piece; a piece button changes the piece and
re-selects the current target. Each press is a new sequence number, logged like the app's, so a
box and the app are interchangeable (`OperatorSelectionIOButtonBoxTest`). 27 targets and two
piece buttons fit one 32-button device. A box is a wired USB controller like a gamepad, so it
should pass inspection where the pad may not *(inferred: check the season's operator-console
rules)*; it is the fallback.

## The app

`/home/liran/Documents/frc-code/starforge-operator` *(local repo, no remote yet)*. Kotlin, Jetpack
Compose, full screen landscape, `minSdk` 26.

- **Grid screen:** drawn from `/Operator/Grid`, top row first, columns reversed for red on a mirrored
  field, a gap between groups. Each cell shows its pieces' colors; the robot's accepted target has
  a white border, filled targets are dark, targets that do not take the chosen piece are dimmed.
  Tapping a target sends it with the chosen piece, or with the target's only piece (tapping a cube
  node with "Cone" chosen sends a cube).
- **Piece toggle:** a big button in the chosen piece's color; each tap moves to the next piece.
- **Status bar:** connection (tap to change the address), held piece, superstructure
  (`MOVING → ConeHigh` or `At ConeHigh`), aligned, match time, errors.

Architecture, one class per file:

| Layer | Classes |
| --- | --- |
| `ui` | `MainActivity`, `OperatorScreen`, `grid/TargetGridView`, `TargetCell`, `PieceToggle`, `status/StatusBar`, `OperatorViewModel` |
| `domain` | `OperatorRepository` and `SettingsRepository` (interfaces), `model/` (`TargetGrid`, `RobotStatus`, ...), `usecase/SelectTargetUseCase`, `PieceChoice` |
| `data` | `Nt4OperatorRepository`, `GridJsonParser`, `StatusTopicReducer`, `SelectionMessage`, `OperatorTopics` |
| `di` | `AppContainer`: manual DI, the one place that knows the concrete classes |
| `:nt4` module | `Nt4Client` (strategy interface), `OkHttpNt4Client`, `MessagePackWriter`/`Reader`, `Nt4BinaryCodec`, `Nt4TextCodec`, `Nt4TimeSync` (pure Kotlin/JVM) |

The NT4 client follows the NetworkTables 4.1 spec: WebSocket subprotocol
`v4.1.networktables.first.wpi.edu`, JSON text frames for `publish`/`subscribe`/`announce`, and
MessagePack binary frames `[id, timestamp, type, value]`. It syncs time with the server (id -1),
re-publishes, re-subscribes and re-sends its last values after every reconnect. Selection
sequence numbers start at the wall clock in milliseconds, so a restarted app is never mistaken for
an old choice.

**Proof against a sim robot.** `RobotSimInteropTest` (app, JVM) runs the real repository and
`OkHttpNt4Client` through `starforge operator-relay` against the template robot's sim, with the
2023 grid, `OperatorSelectionIONT4` and a two-joint 2023 arm wired in for the test (not committed
to the template). It is skipped unless `STARFORGE_INTEROP_URL` is set. One run, 2026-12-19:

```text
INTEROP grid ChargedUp2023: 27 targets, 9x3
INTEROP robot accepted C3-High/Cone
INTEROP arm IDLE at ConeHigh (goal ConeHigh), match time -1.0
INTEROP robot refused a cone on cube node C2-High; still C3-High
INTEROP robot accepted C5-Hybrid/Cube, arm at Hybrid; errors 0
```

The robot's log has `Operator/Selection/Connected` true from the app's first heartbeat (6.62 s) to
0.5 s after it left (11.06 s), and `starforge replay-check --log` on it, replaying with
`OperatorSelectionIONone`, gave `48 outputs, 4789 values compared, 0 outputs differ`: the accepted
targets (`C3-High` at 6.76 s, `C5-Hybrid` at 8.96 s), the refusal and the arm states replayed
exactly.

The first run found a real bug: the client sent its first heartbeat before the time sync answered,
stamped with the pad's own clock, far ahead of the robot's. The server keeps only newer values, so
every later heartbeat was dropped and the robot saw the app as gone. The client now sends nothing
until the clock is synced (`OkHttpNt4ClientTest.holdsValuesUntilTheClockIsSyncedThenSendsThemInServerTime`).

## Sim and tests

| Test | Shows |
| --- | --- |
| `ChargedUpOperatorSimTest` | a red 2023 robot: a scripted selection (one refused first) becomes a superstructure request (arm reaches `ConeHigh`) and a drive-to-pose goal (robot reaches the mirrored node within 3 cm and 2°); the app is told selected, at state and aligned |
| `OperatorSelectionReplayTest` | log, then replay with no app: every loop's accepted target matches; without the log it does not |
| `OperatorSelectionTest`, `SelectedTargetGoalTest`, `FilledTargetsTest` | acceptance rules, alliance flip, filled flags |
| `OperatorStatusPublisherTest` | grid once, everything on the first loop, nothing on a quiet loop, only changes after |
| `ChargedUpGridTest` | 27 targets, cube/cone columns, node poses from the tags, JSON equals the checked-in example |
| `SelectedPieceLedsTest`, `OperatorSelectionIOButtonBoxTest`, `SelectionMessageTest`, `HeartbeatWatchTest`, `OperatorSelectionIOSimTest` | the rest |
| `tools/tests/test_operator_relay.py` | the relay forwards both ways, binary unchanged, several apps at once, closes the app when the robot is down; addresses and `adb` handling |

In sim, `OperatorSelectionIOSim` plays a list of `ScriptedSelection`s on the injected clock, so an
auto or a sim check can "be" the operator.

## Rules warning

!!! warning "Check the game manual every season"
    The pad is a wireless device. FRC rules have long banned wireless communication at the driver
    station except the field's own network (2023: R710 and the "OPERATOR CONSOLE" rules; the
    numbers change every year). Before using the pad at an event:

    - Read that season's OPERATOR CONSOLE and wireless rules and search the official Q&A for
      tablets and phones. Some seasons have Q&A answers about tablets used as wired controllers;
      none was checked for this page *(inferred)*.
    - Put the pad in **airplane mode** with Wi-Fi and Bluetooth off, and make sure the Autel Smart
      Controller's built-in drone radio (SkyLink) is not transmitting: no drone paired, the Autel
      flight app closed. A field inspector may still refuse a device that *can* transmit.
    - Keep the USB cable the only link, and bring the button box as the fallback.

    Using a pad at home, in practice and in sim needs none of this.

## Logged keys

| Key | Meaning |
| --- | --- |
| `Operator/Selection/SelectedTargetId` | input: the target id the source reported (may be refused) |
| `Operator/Selection/PieceType` | input: the piece id |
| `Operator/Selection/Sequence` | input: goes up by one per choice |
| `Operator/Selection/Connected` | input: app heartbeat alive, or button box plugged in |

The prefix is the key the robot passes to `AdvantageKitInputsLog`; `Operator/Selection` is the
suggestion. Accepted target, rejected count and filled flags are derived from these inputs, so the
robot logs them as outputs if it wants them in AdvantageScope.
