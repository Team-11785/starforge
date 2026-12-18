# 10. Where is X?

Paths are under `starforge-lib/src/main/java/org/team11785/starforge/` unless they start with
`tools/`, `docs/` or a top-level file. Every package also has a `package-info.java` that says what
it holds.

## Mechanisms

| I want to... | Go to |
| --- | --- |
| Change how an elevator moves or reports "at goal" | `mechanism/elevator/Elevator.java` |
| Add a field to the elevator config | `mechanism/elevator/ElevatorConfig.java` |
| Change how elevator stages are drawn in AdvantageScope | `mechanism/elevator/ElevatorPoses.java`, `CascadeStages.java`, `ContinuousStages.java`, `StagePickup.java` |
| Change what the elevator logs from hardware | `mechanism/elevator/io/ElevatorIOInputs.java` |
| Change how a real elevator talks to Talons | `mechanism/elevator/io/ElevatorIOTalonFX.java` |
| Change the simulated elevator | `mechanism/elevator/io/ElevatorIOSim.java`, `mechanism/sim/ElevatorPlant.java` |
| Change the pivot / arm / wrist | `mechanism/pivot/PivotArm.java`, `PivotConfig.java`, `io/PivotIO*.java` |
| Change where a pivot is drawn (CAD offsets) | `mechanism/pivot/PivotVisualization.java` |
| Change the roller or intake | `mechanism/roller/Roller.java`, `RollerConfig.java`, `io/RollerIO*.java` |
| Change how a game piece is detected | `mechanism/roller/CurrentPieceDetector.java`, `SensorPieceDetector.java` (interface `PieceDetector.java`) |
| Change the flywheel or shooter | `mechanism/flywheel/Flywheel.java`, `FlywheelConfig.java`, `io/FlywheelIO*.java` |
| Mount a mechanism on another one | `mechanism/mount/MechanismMount.java`, `FixedMount.java` |
| Use a ready-made command | `mechanism/command/MoveToHeight.java`, `MoveToAngle.java`, `RunRollerUntilPiece.java`, `SpinUpFlywheel.java` |

## Config, units and gains

| I want to... | Go to |
| --- | --- |
| Set CAN ids, bus, follower | `mechanism/config/CanMotorIds.java` |
| Set motor model, motor count, reduction | `mechanism/config/Gearbox.java` |
| Set current limits | `mechanism/config/CurrentLimits.java` |
| Set inversion and brake mode | `mechanism/config/MotorGroupConfig.java` |
| Set kP, kD, kS, kG, kV, kA | `mechanism/config/MechanismGains.java` |
| Set cruise velocity, acceleration, jerk, profile shape | `mechanism/config/MotionConstraints.java`, `ProfileShape.java` |
| Set soft limits | `mechanism/config/SoftLimits.java` |
| Change meters/radians to Talon rotations | `mechanism/config/MechanismUnits.java` |
| Predict kG, kV, kA from the motor model | `mechanism/model/FeedforwardFromModel.java` |
| Change the feedforward formula | `mechanism/model/MechanismFeedforward.java` |
| Change how gravity scales with position | `mechanism/model/GravityLoad.java`, `ConstantGravity.java`, `CosineGravity.java`, `NoGravity.java` |

## Talon FX (Phoenix 6)

| I want to... | Go to |
| --- | --- |
| Change how Talon configs are built from records | `hardware/phoenix/TalonFXConfigFactory.java` |
| Change leader/follower control and readings | `hardware/phoenix/TalonFXMotorGroup.java`, `TalonFXFollower.java`, `NoFollower.java` |
| Change how status signals are refreshed | `hardware/phoenix/PhoenixSignals.java`, `PhoenixSignalGroup.java` |
| Change FOC or signal rates | `hardware/phoenix/PhoenixSettings.java` (passed in via `PhoenixContext.java`) |
| Change trapezoid vs Expo request | `hardware/phoenix/MotionMagicRequests.java`, `MotionMagicTrapezoidRequest.java`, `MotionMagicExpoRequest.java` |
| Change boot retries | `hardware/phoenix/PhoenixRetry.java` |

## Simulation

| I want to... | Go to |
| --- | --- |
| Change the simulated motor controller loop | `mechanism/sim/SimMotorDriver.java` |
| Change the sub-step rate | `mechanism/sim/SimStepping.java` |
| Change the battery model | `mechanism/sim/BatteryVoltage.java`, `NominalBattery.java`, `RobotControllerBattery.java`, `SimEnvironment.java` |
| Change the current limit model | `mechanism/sim/StatorCurrentClamp.java` |
| Change a control mode | `mechanism/sim/ProfiledPositionControl.java`, `VelocityControl.java`, `VoltageControl.java`, `NeutralControl.java` |
| Change the simulated profiles | `mechanism/sim/TrapezoidSetpoints.java`, `ExponentialSetpoints.java`, `SetpointProfiles.java` |
| Change mechanism physics | `mechanism/sim/ElevatorPlant.java`, `ArmPlant.java`, `FlywheelPlant.java`, `RollerPlant.java` |
| Avoid WPILib native code in a sim | `mechanism/sim/RungeKuttaFlywheelSim.java`, `RungeKuttaDCMotorSim.java`, `LinearDynamics.java` |

## Testing and tuning

| I want to... | Go to |
| --- | --- |
| Run a PASS/FAIL step test on a mechanism | `mechanism/steptest/MechanismStepTest.java`, `StepTestCriteria.java` |
| Make a new mechanism step-testable | `mechanism/steptest/StepTestable.java` |
| Change how a step is graded | `tuning/StepResponseTracker.java`, `StepResponse.java`, `LinearError.java`, `WrappedDegreesError.java` |
| Correct the wheel radius | `tuning/WheelRadiusCorrection.java`, `SpinWheelRadius.java`, `DistanceFromStart.java` |
| Correct the gyro scale from a spin test | `tuning/SpinCorrection.java`, `TurnCounter.java` |
| Fit kS and kV from a ramp on the robot | `tuning/FeedforwardFit.java`, `FeedforwardGains.java` |

## Robot-wide helpers

| I want to... | Go to |
| --- | --- |
| Time the stages of the robot loop | `diagnostics/LoopStageTimer.java`, `TimedStage.java`, `AdvantageKitStageRecorder.java`, `FpgaClock.java` |
| Change where the heading comes from | `heading/HeadingSource.java`, `FallbackHeading.java`, `EncoderHeading.java` |
| Change when a T265 reading is trusted | `heading/T265Trust.java` |
| Change joystick deadband or curve | `input/JoystickShaping.java` |
| Change how vision poses are trusted | `vision/trust/VisionTrust.java` |
| Change the vision standard deviations type | `vision/trust/MeasurementStdDevs.java` |
| Parse Limelight botpose arrays | `vision/limelight/LimelightBotpose.java` |
| Add a field to a vision observation | `vision/PoseObservation.java`, `PoseObservationType.java` |

## Tools (Python)

| I want to... | Go to |
| --- | --- |
| Add a `starforge` subcommand | `tools/starforge_tools/cli/` (one `Command` class per file, register in `cli/main.py`) |
| Change the feedforward fit | `tools/starforge_tools/analysis/fit/feedforward_fitter.py`, `sample_preparation.py` |
| Add a motor to `--motor` | `tools/starforge_tools/analysis/motors/motor_catalog.py` |
| Change step detection or grading in `track` | `tools/starforge_tools/analysis/tracking/` |
| Change regression rules | `tools/starforge_tools/analysis/tracking/regression_detection.py` |
| Change how Java is patched by `saveback` | `tools/starforge_tools/source/` |
| Read or write `.wpilog` files | `tools/starforge_tools/io/wpilog_reader.py`, `wpilog_writer.py` |
| Change where saveback values come from | `tools/starforge_tools/io/tuned_values/` |
| Check log health (overruns, brownouts) | `tools/logcheck/check_health.py` |
| Check that replay matches | `tools/replay/compare_replay.py` |

## Project files

| I want to... | Go to |
| --- | --- |
| Change library dependency versions | `gradle.properties` |
| Change dependencies or publishing | `starforge-lib/build.gradle` |
| Change formatting rules | `build.gradle` (Spotless) |
| Change the vendordep | `vendordeps/Starforge.json` |
| Change the Book site | `mkdocs.yml`, `docs/`, `docs/build-site.sh`, `docs/assets/book-init.js` |
| Regenerate the code map (page 9) | `tools/codemap.py` |
| Export the Book as one file | `tools/book_markdown.py`, `tools/book_html.py` |
| Add a test | `starforge-lib/src/test/java/...` (same package as the class), `tools/tests/` |
