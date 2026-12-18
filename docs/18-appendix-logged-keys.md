# 18. Appendix B: logged keys

Every key a Starforge mechanism logs. `<Name>` is the config's `name`. Inputs come from the
`@AutoLog` inputs class (the generated `...AutoLogged.toLog` writes the field name with a capital
first letter) and are logged with `Logger.processInputs(<Name>, inputs)`. Outputs are
`Logger.recordOutput` keys; on the robot AdvantageKit stores them under `RealOutputs/`
*(AdvantageKit convention)*.

## Inputs shared by every mechanism

| Key | Unit | Sim value |
| --- | --- | --- |
| `<Name>/Connected` | bool | always true |
| `<Name>/FollowerConnected` | bool | always true; true on Talon IO with no follower too (`NoFollower`) |
| `<Name>/AppliedVolts` | V | applied volts of the last 1 ms sub-step |
| `<Name>/SupplyCurrentAmps` | A per motor | stator × duty cycle |
| `<Name>/StatorCurrentAmps` | A per motor | |
| `<Name>/FollowerStatorCurrentAmps` | A | same as leader with 2+ motors, else 0 |
| `<Name>/TemperatureCelsius` | °C | not set (0) |
| `<Name>/FollowerTemperatureCelsius` | °C | not set (0) |

## Elevator (`ElevatorIOInputs`, `Elevator`)

| Key | Kind | Unit |
| --- | --- | --- |
| `<Name>/PositionMeters` | input | m of carriage travel |
| `<Name>/VelocityMetersPerSecond` | input | m/s |
| `<Name>/GoalMeters` | output | m, clamped goal |
| `<Name>/AtGoal` | output | bool, within `toleranceMeters` |
| `<Name>/StagePoses` | output | `Pose3d[]`, innermost-driven stage first |
| `<Name>/CarriagePose` | output | `Pose3d` |

## Pivot (`PivotIOInputs`, `PivotArm`)

| Key | Kind | Unit |
| --- | --- | --- |
| `<Name>/PositionRadians` | input | rad, 0 horizontal |
| `<Name>/VelocityRadiansPerSecond` | input | rad/s |
| `<Name>/GoalRadians` | output | rad, clamped goal |
| `<Name>/AtGoal` | output | bool |
| `<Name>/Pose` | output | `Pose3d` of the component, following its mount |

## Roller (`RollerIOInputs`, `Roller`)

| Key | Kind | Unit |
| --- | --- | --- |
| `<Name>/PositionRadians` | input | rad of the output shaft |
| `<Name>/VelocityRadiansPerSecond` | input | rad/s |
| `<Name>/PieceSensorTripped` | input | bool; only set by an IO with a sensor, or `RollerIOSim.setPieceSensorTripped` |
| `<Name>/HasPiece` | output | bool from the `PieceDetector` |

## Flywheel (`FlywheelIOInputs`, `Flywheel`)

| Key | Kind | Unit |
| --- | --- | --- |
| `<Name>/PositionRadians` | input | rad |
| `<Name>/VelocityRadiansPerSecond` | input | rad/s |
| `<Name>/GoalRadiansPerSecond` | output | rad/s; 0 after `stop()` |
| `<Name>/AtGoal` | output | bool, within `toleranceRadiansPerSecond` |

## Step test (`MeasureStepResponse`)

Logged by any `StepTestable` mechanism under `<Name>/StepTest/` (`MeasureStepResponse.java:29`):

| Key | When | Unit |
| --- | --- | --- |
| `<Name>/StepTest/Setpoint` | every loop while measuring | mechanism units |
| `<Name>/StepTest/Actual` | every loop while measuring | mechanism units |
| `<Name>/StepTest/ReachSeconds` | at the end | s, NaN if never reached |
| `<Name>/StepTest/SettleSeconds` | at the end | s, NaN if never settled |
| `<Name>/StepTest/Overshoot` | at the end | mechanism units |
| `<Name>/StepTest/Pass` | at the end | bool |

## Loop timing

Each `TimedStage` is recorded by `AdvantageKitStageRecorder` under its own `logKey()` in
milliseconds, for example `LoopTime/CommandsMs` (`diagnostics/TimedStage.java`).
`tools/logcheck/check_health.py` looks for `RealOutputs/LoopTime/<Name>Ms` and a `Total` stage.
