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

| `<Name>/ForwardLimit` | bool | Talon forward hard limit asserted (`Fault_ForwardHardLimit`); sim: switch closed; false with no `HardwareLimits` |
| `<Name>/ReverseLimit` | bool | the same for reverse |

Elevators and pivots also log the outputs `<Name>/HasForwardLimit` and `<Name>/HasReverseLimit` (which
limit switches are fitted), `<Name>/TravelMinimum` and `<Name>/TravelMaximum` (the
soft limits), which the health check uses as the ends of travel.

## Elevator (`ElevatorIOInputs`, `Elevator`)

| Key | Kind | Unit |
| --- | --- | --- |
| `<Name>/PositionMeters` | input | m of carriage travel |
| `<Name>/VelocityMetersPerSecond` | input | m/s |
| `<Name>/GoalMeters` | output | m, clamped goal; NaN when running open loop or stopped |
| `<Name>/AtGoal` | output | bool, within `toleranceMeters` |
| `<Name>/StagePoses` | output | `Pose3d[]`, innermost-driven stage first |
| `<Name>/CarriagePose` | output | `Pose3d` |

## Pivot (`PivotIOInputs`, `PivotArm`)

| Key | Kind | Unit |
| --- | --- | --- |
| `<Name>/PositionRadians` | input | rad, 0 horizontal |
| `<Name>/VelocityRadiansPerSecond` | input | rad/s |
| `<Name>/GoalRadians` | output | rad, clamped goal; NaN when running open loop or stopped |
| `<Name>/AtGoal` | output | bool |
| `<Name>/Pose` | output | `Pose3d` of the component, following its mount |

## Roller (`RollerIOInputs`, `Roller`)

| Key | Kind | Unit |
| --- | --- | --- |
| `<Name>/PositionRadians` | input | rad of the output shaft |
| `<Name>/VelocityRadiansPerSecond` | input | rad/s |
| `<Name>/PieceSensorTripped` | input | bool from the roller's `PieceSensorIO` (CANrange, DIO beam break, sim) |
| `<Name>/PieceSensorConnected` | input | bool; true with no sensor (`PieceSensorIONone`) |
| `<Name>/HasPiece` | output | bool from the `PieceDetector` |
| `<Name>/Running` | output | bool, last told a non-zero voltage or velocity rather than stopped |

## Flywheel (`FlywheelIOInputs`, `Flywheel`)

| Key | Kind | Unit |
| --- | --- | --- |
| `<Name>/PositionRadians` | input | rad |
| `<Name>/VelocityRadiansPerSecond` | input | rad/s |
| `<Name>/GoalRadiansPerSecond` | output | rad/s; 0 after `stop()`, NaN after `runVoltage` |
| `<Name>/AtGoal` | output | bool, within `toleranceRadiansPerSecond`; false while the goal is NaN |

## Sensors ([page 22](22-add-a-sensor.md))

`<Key>` is whatever the robot passes to `AdvantageKitInputsLog`; `<Name>/ExternalEncoder` for a seeded encoder.

| Key | Kind | Unit |
| --- | --- | --- |
| `<Key>/DistanceMeters`, `/Valid`, `/Connected`, `/SignalStrength` | input (`DistanceSensorIOInputs`) | m, bool, bool, sensor units |
| `<Key>/AngleRadians`, `/RawRotations`, `/Connected` | input (`AbsoluteEncoderIOInputs`) | rad on the mechanism, sensor rotations, bool |
| `<Key>/Position`, `/Velocity` | input (`RelativeEncoderIOInputs`) | m or rad, per s |
| `<Key>/Pressed`, `/DioHigh` | input (`LimitSwitchIOInputs`) | bool (debounced), raw DIO level |
| `<Name>/ExternalEncoder/DisagreementRadians` (pivot) or `DisagreementMeters` (elevator) | output | external minus motor encoder; 0 while unavailable |
| `<Name>/ExternalEncoder/Reseeds` | output | count, boot seed not counted |
| `<Name>/ExternalEncoder/SkipDetected` | output | bool, latched |
## Superstructure (`Superstructure`)

All outputs, logged every loop by `superstructure/AdvantageKitSuperstructureRecorder.java:39`, on replayed time (`SuperstructureCycle.java:22`) ([page 24](24-add-a-superstructure.md)).

| Key | Unit |
| --- | --- |
| `Superstructure/Graph` | string, Mermaid flowchart of every state and edge; first loop only |
| `Superstructure/Current` | string, the last state it was safely at |
| `Superstructure/Goal` | string, the requested state |
| `Superstructure/Next` | string, where the active edge leads; empty when not on an edge |
| `Superstructure/Path` | string, remaining path joined by `>` |
| `Superstructure/Edge` | string, `From->To` while on an edge, else empty (`starforge graph` reads it) |
| `Superstructure/Phase` | string, `IDLE`, `MOVING`, `HOLDING` or `HOMING` |
| `Superstructure/EdgeElapsedSeconds` | s on the active edge; 0 when not moving |
| `Superstructure/BlockedBy` | string, a rule's name, `Homing:<Name>`, `TimedOut`, `NoPath` or empty |
| `Superstructure/Homed` | bool, every listed mechanism homed |

## Operator selection (`OperatorSelectionIOInputs`)

Inputs, under the key the robot passes to `AdvantageKitInputsLog` (`Operator/Selection` on
[page 26](26-operator-input-and-apps.md)). Replay fills them from the log, so the robot's accepted
targets replay exactly (decision D21).

| Key | Unit / meaning |
| --- | --- |
| `<prefix>/SelectedTargetId` | string, the target the source reported this loop (the robot may refuse it) |
| `<prefix>/PieceType` | string, the piece id |
| `<prefix>/Sequence` | count, one more for every choice |
| `<prefix>/Connected` | bool, the app's heartbeat changed in the last 0.5 s, or the button box is plugged in |

## Live tuning (`LoggedTunableNumbers`)

With `MechanismTuning.live(name, ...)` each number is an AdvantageKit `LoggedTunableNumber`
under `/Tuning/<name>/`: `kP`, `kD`, `kS`, `kG`, `kV`, `kA`, and for position mechanisms
`CruiseVelocity`, `Acceleration`, `Jerk`. They are logged as inputs, so replay sees the same
values. A change is sent to the Talon slot (or the sim) once, on the loop it changes.

## Component poses (`ComponentPoseLogger`)

| Key | Kind | Unit |
| --- | --- | --- |
| the key you pass, e.g. `ComponentPoses` | output | `Pose3d[]` in the robot model's `config.json` order |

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

## Voltage test (`RunVoltagePass`)

| Key | When | Meaning |
| --- | --- | --- |
| `<Name>/VoltageTest/Pass` | when a pass starts and ends | `RampForward`, `RampReverse`, `StepForward`, `StepReverse` or `None`; `starforge fit --mechanism` cuts the log with it |

## Loop timing

Each `TimedStage` is recorded by `AdvantageKitStageRecorder` under its own `logKey()` in
milliseconds, for example `LoopTime/CommandsMs` (`diagnostics/TimedStage.java`).
`starforge health` looks for `RealOutputs/LoopTime/<Name>Ms` and a `Total` stage.

## Swerve drive

Logged by `Drive`, `Module`, `GyroHeading` and their helpers (`swerve/`). The three
`@AutoLogOutput` keys marked *auto* only appear when the robot calls
`StarforgeAutoLogOutputs.allow()` ([page 21](21-add-a-swerve-drive.md#step-1-let-advantagekit-log-the-library)).

### Module inputs (`ModuleIOInputs`, `Drive/Module<N>/`, N = 0 to 3)

| Key | Unit | Notes |
| --- | --- | --- |
| `Drive/Module<N>/DriveConnected`, `TurnConnected`, `TurnEncoderConnected` | bool | a disconnected device raises an error alert |
| `Drive/Module<N>/DrivePositionRad` | rad of the wheel | |
| `Drive/Module<N>/DriveVelocityRadPerSec` | rad/s of the wheel | |
| `Drive/Module<N>/DriveAppliedVolts` | V | sim: average over the loop's sub-ticks; real: one sampled `MotorVoltage` |
| `Drive/Module<N>/DriveCurrentAmps`, `TurnCurrentAmps` | A, stator | |
| `Drive/Module<N>/DriveTempCelsius`, `TurnTempCelsius` | °C | not set in sim |
| `Drive/Module<N>/TurnAbsolutePosition`, `TurnPosition` | `Rotation2d` | |
| `Drive/Module<N>/TurnVelocityRadPerSec` | rad/s of the module | |
| `Drive/Module<N>/TurnAppliedVolts` | V | sim: average over the loop's sub-ticks; real: one sampled `MotorVoltage` |
| `Drive/Module<N>/OdometryTimestamps` | s, `double[]` | one per high-rate sample this loop |
| `Drive/Module<N>/OdometryDrivePositionsRad` | rad, `double[]` | |
| `Drive/Module<N>/OdometryTurnPositions` | `Rotation2d[]` | |

### Gyro inputs (`GyroIOInputs`, `Drive/Gyro/<name>/`)

| Key | Unit |
| --- | --- |
| `Drive/Gyro/<name>/Connected` | bool; false raises an error alert |
| `Drive/Gyro/<name>/YawPosition` | `Rotation2d` |
| `Drive/Gyro/<name>/YawVelocityRadPerSec` | rad/s |
| `Drive/Gyro/<name>/OdometryYawTimestamps` | s, `double[]` |
| `Drive/Gyro/<name>/OdometryYawPositions` | `Rotation2d[]` |

### Drive outputs

| Key | Kind | Unit |
| --- | --- | --- |
| `Odometry/Robot` | output, *auto* | `Pose2d` |
| `Odometry/StdDevs` | output, *auto* | `MeasurementStdDevs`: `linearMeters`, `angularRadians`, how far off the pose might be |
| `SwerveStates/Measured` | output, *auto* | `SwerveModuleVelocity[]` |
| `SwerveChassisSpeeds/Measured` | output, *auto* | `ChassisVelocities`, robot-relative |
| `SwerveStates/Setpoints` | output | `SwerveModuleVelocity[]`, empty when stopped |
| `SwerveStates/SetpointsOptimized` | output | `SwerveModuleVelocity[]` after optimizing |
| `SwerveChassisSpeeds/Setpoints` | output | `ChassisVelocities`, after the `SetpointPlanner`, discretized |
| `Odometry/Trajectory`, `Odometry/TrajectorySetpoint` | output | PathPlanner's active path and target pose |
| `FieldSimulation/RobotPosition` | output, sim only | the maple-sim body's true `Pose2d` |

### Drive model check (`DriveFeedforwardCheck`, logged once at startup)

| Key | Unit |
| --- | --- |
| `Drive/Model/ExpectedKvVoltsPerRotPerSec` | V per wheel rot/s, from the motor |
| `Drive/Model/ExpectedKaVoltsPerRotPerSecSq` | V per wheel rot/s², from the motor and the robot mass |
| `Drive/Model/ReflectedInertiaKgMetersSquared` | kg·m² per wheel |
| `Drive/Model/ConfiguredKsVolts`, `ConfiguredKvVoltsPerRotPerSec`, `ConfiguredKaVoltsPerRotPerSecSq` | the drive Slot0 gains |
| `Drive/Model/SimFrictionVolts` | V, Tuner X `DriveFrictionVoltage` |
| `Drive/Model/FrictionMissingFromGains` | bool; true also raises a warning alert |

### Characterization and tuning tests

| Key | Unit |
| --- | --- |
| `Drive/SysIdState`, `Drive/SteerSysIdState` | SysId routine state string |
| `Drive/SteerSysId/Module<N>/PositionRotations`, `VelocityRotationsPerSec`, `AppliedVolts` | mechanism rot, rot/s, V |
| `Tuning/SteerStep/SetpointDegrees` | ° (T1) |
| `Tuning/SteerStep/Module<N>/ActualDegrees`, `ReachSeconds`, `SettleSeconds`, `OvershootDegrees`, `Pass` | °, s, s, °, bool |
| `Tuning/WheelRadiusTape/OdometryDistanceMeters`, `MeasuredDistanceMeters`, `CurrentWheelRadiusMeters`, `CorrectedWheelRadiusMeters` | m (T3) |
| `Tuning/TenSpin/TotalHeadingDegrees`, `TargetDegrees`, `HeadingErrorDegrees`, `EyeOffsetDegrees`, `CorrectionFactor` | °, ratio (T4) |

## Vision (`VisionCamera`, `CameraResultsLog`, `Vision`)

| Key | Kind | Unit |
| --- | --- | --- |
| `Vision/<camera>/Connected` | input | bool |
| `Vision/<camera>/PoseObservations` | input | `PoseObservation[]`, every solve since the last loop |
| `Vision/<camera>/TagIds` | input | `int[]` |
| `Vision/<camera>/LatestTargetObservation` | input | `TargetObservation` |
| `Vision/<camera>/Accepted`, `Rejected` | output | `Pose3d[]` |
| `Vision/<camera>/RejectReason` | output | `String[]`, one `RejectReason` per rejected pose |
| `Vision/<camera>/StdDevs` | output | `double[]`, `[x, y, θ]` per accepted pose (m, m, rad) |
| `Vision/<camera>/TagPoses` | output | `Pose3d[]` |
| `Vision/Summary/AcceptedTotal` | output | count since boot |

## Align (`AlignLog`, `AlignAssist`)

| Key | Kind | Unit |
| --- | --- | --- |
| `Align/Goal` | output | `Pose2d` |
| `Align/Error/DistanceMeters`, `Align/Error/HeadingRadians` | output | m, rad (goal − robot, wrapped) |
| `Align/AtGoal` | output | bool, after the debounce |
| `Align/ProfileState/DistanceMeters`, `DistanceRateMetersPerSec` | output | distance-left setpoint, m and m/s (negative closes in) |
| `Align/ProfileState/HeadingRadians`, `TurnRateRadPerSec` | output | heading setpoint (unwrapped), rad and rad/s |
| `Align/Assist/HeadingErrorRadians` | output | rad |

## Turret (`TurretIOInputs`, `Turret`)

| Key | Kind | Unit |
| --- | --- | --- |
| `<Name>/PositionRadians` | input | rad, counter-clockwise, 0 along the mount yaw; may pass ±π inside the cable wrap |
| `<Name>/VelocityRadiansPerSecond` | input | rad/s |
| `<Name>/GoalRadians` | output | rad, the selected turn inside the wrap; NaN when open loop or stopped |
| `<Name>/GoalRateRadPerSec` | output | rad/s fed forward while tracking (field rate − robot spin) |
| `<Name>/Tracking` | output | bool, position loop with feedforward (true) or Motion Magic move (false) |
| `<Name>/GoalReachable` | output | bool, false when the goal was in the wrap's dead zone |
| `<Name>/AtGoal` | output | bool |

## Aiming (`ShotAimer`)

Written by `AdvantageKitAimingRecorder` ([page 28](28-aim-and-shoot.md)).

| Key | Kind | Unit |
| --- | --- | --- |
| `Aiming/Solution/DistanceMeters` | output | m, launcher to virtual target (where the map is read) |
| `Aiming/Solution/FieldHeadingRadians` | output | rad, field direction the shot must leave toward |
| `Aiming/Solution/HeadingRateRadPerSec` | output | rad/s, the aim feedforward |
| `Aiming/Solution/FlywheelRadPerSec`, `HoodRadians`, `TimeOfFlightSeconds` | output | the shot from the map |
| `Aiming/Solution/Iterations`, `Converged` | output | virtual-target refinements this loop, and whether it settled within 1 mm |
| `Aiming/VirtualTarget/XMeters`, `YMeters` | output | m, field |
| `Aiming/Ready` | output | bool, every check passed for the debounce |
| `Aiming/BlockedBy` | output | `ShotBlocker` name: `NONE`, `OUT_OF_RANGE`, `ROBOT_SPEED`, `ROBOT_ACCELERATION`, `FLYWHEEL`, `HOOD`, `AIM`, `SETTLING` |
| `Aiming/Conditions/AimErrorRadians`, `AimToleranceRadians` | output | rad, wrapped aim error and the distance-scaled tolerance |
| `Aiming/Conditions/RobotSpeedMetersPerSec`, `RobotAccelerationMetersPerSecSq` | output | m/s, m/s² |

Written by `AdvantageKitShotLog` once per shot:

| Key | Kind | Unit |
| --- | --- | --- |
| `Aiming/Shot/Number` | output | counts up from 1; its change marks a new shot |
| `Aiming/Shot/DistanceMeters`, `FlywheelRadPerSec`, `HoodRadians` | output | what was measured as the piece touched the flywheel |
| `Aiming/Shot/AimErrorRadians`, `RobotSpeedMetersPerSec` | output | rad, m/s at that moment |
| `Aiming/Shot/OutcomeNumber`, `Outcome` | output | which shot was marked, and `HIT` or `MISS` |

## LEDs and rumble

Recorded every loop by `AdvantageKitLedRecorder` (`feedback/led/AdvantageKitLedRecorder.java:31`)
and `AdvantageKitRumbleRecorder`. `<segment>` is the `LedSegment` name; the rumble prefix is the
one passed to the recorder (`Rumble/Driver` in [page 23](23-add-leds-and-feedback.md)).

| Key | Unit / meaning |
| --- | --- |
| `LEDs/<segment>/State` | name of the state the segment shows |
| `LEDs/<segment>/Priority` | that state's priority |
| `LEDs/<segment>/Pixels` | int array, one packed `0xRRGGBB` color per LED of the segment |
| `<prefix>/State` | rumble state name, or `None` |
| `<prefix>/Priority` | its priority, or -1 |
| `<prefix>/Strength` | 0 to 1, sent to both rumble motors |

The robot-wide LED states read the battery and the alert counts as logged **inputs** (not
outputs), so replay reproduces low battery, brownout, error and "ready"
(`feedback/led/status/AdvantageKitStatusInputs.java`, decision D20 on [page 12](12-decisions.md)).

| Key | Unit / meaning |
| --- | --- |
| `RobotStatus/Battery/Volts` | V, `RobotController.getBatteryVoltage()` this loop |
| `RobotStatus/Battery/BrownedOut` | bool, `RobotController.isBrownedOut()` this loop |
| `RobotStatus/Alerts/Errors` | active error alerts this loop |
| `RobotStatus/Alerts/Warnings` | active warning alerts this loop |

## Alerts

| Text | From |
| --- | --- |
| `<device>: <call> failed after 5 tries (<status>)` (error) | `AlertRetryFailureAlarm`, when `PhoenixRetry` gives up on a configuration or position call; also printed to the Driver Station console |
| `Drive kS is 0 but the sim drive friction is ... V` (warning) | `DriveFeedforwardCheck.report()` |
| `Disconnected <device> on module <N>.` (error) | `Module` |
| `<name> gyro disconnected.` (error) | `GyroHeading` |
| `Vision camera <name> is disconnected.` (warning) | `VisionCamera` |
