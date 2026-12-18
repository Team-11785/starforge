# 8. Architecture

How Starforge is put together, and the rules that keep it that way. The full package tree is in
`ARCHITECTURE.md` at the repo root; the generated per-package map is [page 9](09-code-map.md).
Library paths are relative to `starforge-lib/src/main/java/org/team11785/starforge/`.

## What belongs in the library

Only code that is true for any robot: math, trust rules, parsing, timing, and strategy interfaces.
Anything that knows a specific drivetrain, CAN id or `Constants` class stays in the robot repo.
When a class mixes both, the library keeps the interface and the robot keeps the implementation:
the robot's gyro heading implements Starforge's `HeadingSource` (`ARCHITECTURE.md`, "What belongs
here").

## Layers of a mechanism

```mermaid
flowchart TB
  C[command<br/>MoveToHeight] --> S[subsystem<br/>Elevator]
  S -->|ElevatorIO interface| IO{{IO strategy}}
  IO --> T[ElevatorIOTalonFX<br/>hardware.phoenix]
  IO --> SI[ElevatorIOSim<br/>mechanism.sim]
  IO --> N[ElevatorIONone<br/>replay]
  S --> CFG[ElevatorConfig<br/>mechanism.config records]
  S --> MOUNT[MechanismMount<br/>poses]
  SI --> MODEL[mechanism.model<br/>FeedforwardFromModel]
  T --> CF[TalonFXConfigFactory]
```

| Layer | Package | Depends on |
| --- | --- | --- |
| Command | `mechanism/command` | the subsystem's public methods |
| Domain (subsystem, config, model) | `mechanism/<type>`, `mechanism/config`, `mechanism/model` | the IO interface, never an IO class |
| IO | `mechanism/<type>/io` | `hardware/phoenix` (Talon), `mechanism/sim` (Sim), nothing (None) |
| Sim | `mechanism/sim` | `mechanism/config`, `mechanism/model`, WPILib physics |

The subsystem gets its IO through the constructor (`Elevator(ElevatorConfig, ElevatorIO,
ElevatorPoses)`, `mechanism/elevator/Elevator.java`). Nothing creates its own dependencies, and
there are no singletons or static mutable fields in the library (checked while writing this page:
no non-final static field exists under `starforge-lib/src`).

## One robot loop

```mermaid
sequenceDiagram
  participant R as Robot.robotPeriodic
  participant P as PhoenixSignals
  participant S as CommandScheduler
  participant E as Elevator.periodic
  participant IO as ElevatorIO
  R->>P: refreshAll() (one CAN call per bus)
  R->>S: run()
  S->>E: periodic()
  E->>IO: updateInputs(inputs)
  E->>E: Logger.processInputs("Elevator", inputs)
  E->>E: poses.update, recordOutput(...)
  S->>E: commands call setGoalHeight
  E->>IO: runToHeight(goal)
```

Evidence: `PhoenixSignals.refreshAll` (`hardware/phoenix/PhoenixSignals.java:18`) refreshes each
bus group with one `BaseStatusSignal.refreshAll` (`PhoenixSignalGroup.java:27`);
`Elevator.periodic` reads, logs, then records outputs (`mechanism/elevator/Elevator.java:39-47`).

## Loop timing

`LoopStageTimer` (`diagnostics/LoopStageTimer.java`) measures how long each part of the loop takes,
with no allocation:

```mermaid
flowchart LR
  A[startLoop] --> B[stage 1 work] --> C["endStage(INPUTS)"] --> D[stage 2 work] --> E["endStage(COMMANDS)"] --> F[endLoop: TOTAL]
  C -.-> REC[StageDurationRecorder]
  E -.-> REC
  F -.-> REC
  REC --> AK[AdvantageKitStageRecorder<br/>LoopTime/...Ms]
```

The robot names its stages with an enum that implements `TimedStage`. Each stage's duration is
recorded under its `logKey()` in milliseconds. `tools/logcheck/check_health.py` reads keys that
match `RealOutputs/LoopTime/<Name>Ms`. Tests: `LoopStageTimerTest`.

The clock is a strategy too (`MicrosecondClock`): `FpgaClock` on the robot, `FakeClock` in tests.
Loop timing is never an input, so it does not affect replay ([page 2](02-concepts.md)).

## The heading chain

```mermaid
flowchart LR
  G[Pigeon 2 heading<br/>robot repo] --> F1[FallbackHeading]
  T[T265 heading<br/>robot repo, T265Trust] --> F2[FallbackHeading]
  E[EncoderHeading<br/>wheel twist] --> F2
  F2 --> F1
  F1 --> O[odometry]
```

`FallbackHeading(primary, backup)` uses the primary while `isConnected()` is true and re-seeds on
every switch so the heading never jumps (`heading/FallbackHeading.java:35`; tests
`switchingToPrimaryDoesNotJump`, `losingPrimaryMidTurnDoesNotJump`,
`reconnectingReSeedsWithoutJumping`). Nesting two of them gives the order chosen in
[page 12](12-decisions.md): Pigeon 2, then T265, then encoders. The gyro and T265 sources live in the
robot repo *(inferred from `ARCHITECTURE.md`; the robot side is not part of this repo)*.
`T265Trust` accepts a T265 reading only when it is at most 0.15 s old and its confidence is at
least 1 (`heading/T265Trust.java:9-12`).

## Vision trust

`VisionTrust.isAccepted` (`vision/trust/VisionTrust.java:42`) drops poses with no tags, an
ambiguous single tag (> 0.3), a height more than 0.75 m off the floor, or a position off the
field. `standardDeviations` scales the baseline by distance² / tag count (`:66`); MegaTag2 gets half
the linear std dev and an infinite heading std dev. Tests: `VisionTrustTest`.

## Rules

From `ARCHITECTURE.md` and the team's rules (also in [page 14](14-for-ai-agents.md)):

- Pure Java 17. No lambdas or method references unless an external API forces it.
- One class, record, enum or interface per file.
- Small functions, self-documenting names, no `//` comments, Javadoc only for non-obvious
  constraints.
- Every number is a named constant. Always import; no fully-qualified names inline.
- Manual dependency injection; variation behind strategy interfaces, not branches.
- No allocation per call in code that runs every loop.
- WPILib, the command library, AdvantageKit and Phoenix 6 are `compileOnly`.
- Tests use JUnit 5 and must not need WPILib native libraries.

!!! note "Known exceptions"
    Some per-loop code still allocates because WPILib geometry is immutable:
    `PivotArm.poseAt` builds a `Transform3d` and `Rotation3d` each loop
    (`mechanism/pivot/PivotArm.java:103`), `ElevatorPoses` builds a `Pose3d` per stage
    (`mechanism/elevator/ElevatorPoses.java:47`), and the simulated profiles get a new `State`
    every 1 ms step (`mechanism/sim/TrapezoidSetpoints.java:30`). See
    [page 16](16-open-questions.md).

## Tools architecture

`tools/starforge_tools` is one Python package. Layers only depend downward:

```mermaid
flowchart TB
  CLI[cli<br/>argparse, printing, one Command per subcommand] --> AN[analysis<br/>numpy math]
  CLI --> SRC[source<br/>Java text patching]
  AN --> IO[io<br/>wpilog read/write, tuned value sources]
  SRC --> IO
```

Strategies: `Command` (fit, track, saveback, keys), `DerivativeEstimator`, `GravityModel`,
`DifferenceRule`, `TunedValueSource`, `SourcePatcher`, `TableRenderer` (`ARCHITECTURE.md`, "Tools
architecture").
