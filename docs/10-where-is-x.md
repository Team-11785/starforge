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
| Give the elevator per-stage gains (kS, kG, kA switching with height) | `mechanism/elevator/ElevatorStages.java`, `ElevatorStage.java`, `StagedElevatorFeedforward.java`, `io/StagedMass.java` |
| Change the pivot / arm / wrist | `mechanism/pivot/PivotArm.java`, `PivotConfig.java`, `io/PivotIO*.java` |
| Change where a pivot is drawn (CAD offsets, roll/pitch/yaw axis) | `mechanism/pivot/PivotVisualization.java`, `ComponentAxis.java`, `PivotPoses.java` |
| Use a CANcoder on a pivot | `mechanism/pivot/PivotEncoder.java`, `io/PivotCANcoderFeedback.java` |
| Log all component poses in `config.json` order | `mechanism/visualization/ComponentPoseLayout.java`, `ComponentPoseLogger.java` |
| Change the roller or intake | `mechanism/roller/Roller.java`, `RollerConfig.java`, `io/RollerIO*.java` |
| Change how a game piece is detected | `mechanism/roller/CurrentPieceDetector.java`, `SensorPieceDetector.java` (interface `PieceDetector.java`) |
| Add a piece sensor (CANrange, beam break, LaserCAN) | `mechanism/roller/io/PieceSensorIO.java`, `PieceSensorIOCANrange.java`, `PieceSensorIODigital.java`, `PieceSensorIOSim.java` |
| Change the flywheel or shooter | `mechanism/flywheel/Flywheel.java`, `FlywheelConfig.java`, `io/FlywheelIO*.java` |
| Mount a mechanism on another one | `mechanism/mount/MechanismMount.java`, `FixedMount.java` |
| Use a ready-made command | `mechanism/command/MoveToHeight.java`, `MoveToAngle.java`, `RunRollerUntilPiece.java`, `RunRollerAtVolts.java`, `EjectUntilClear.java`, `SpinUpFlywheel.java` |
| Hold position when the robot enables | `mechanism/enable/HoldOnEnable.java`, `EnableState.java` |
| Home against a hard stop | `mechanism/homing/HardStopHoming.java`, `StallDetector.java`, `HomingSettings.java`, `mechanism/command/HomeToHardStop.java` |
| Add a distance sensor (ultrasonic, CANrange, LaserCAN stub) | `sensor/distance/DistanceSensorIO*.java`, `DistanceSensor.java` ([page 22](22-add-a-sensor.md)) |
| Add an absolute or quadrature encoder | `sensor/encoder/AbsoluteEncoderIO*.java`, `RelativeEncoderIO*.java`, `AbsoluteAngleConversion.java` |
| Read every Systemcore sensor once per loop | `sensor/SensorRefreshGroup.java` |
| Seed a Talon from an external encoder and detect belt skips | `mechanism/seed/ExternalPositionSeed.java`, `ExternalPositionSeeds.java`, `mechanism/pivot/PivotEncoder.java` (`externalAbsolute`) |
| Run a position loop on the Systemcore | `mechanism/riocontrol/PivotIORioControl.java`, `ElevatorIORioControl.java`, `RioProfiledPositionControl.java` |
| Detect a piece from a distance | `mechanism/roller/io/DistancePieceSensor.java`, `PieceFromDistance.java` |
| Feed the roller sim from the game-piece sim | `mechanism/roller/io/PieceSensorIOSim.java`, `RollerIOSim.java`, `sensor/distance/SimDistancePieceSight.java` |
| Add Talon hardware limit switches with auto-set | `mechanism/config/HardwareLimits.java`, `LimitSwitchSource.java`, `hardware/phoenix/HardwareLimitFill.java`, `TalonFXHardLimitSignals.java`, `mechanism/sim/SimHardLimits.java` |
| Use a DIO limit switch (guard, homing) | `sensor/limit/LimitSwitchIO*.java`, `mechanism/guard/LimitSwitchGuard.java`, `ElevatorIOSwitchGuard.java`, `mechanism/homing/LimitSwitchHoming.java`, `mechanism/command/RunHoming.java` |
| Give homing a timeout and an alert | `mechanism/homing/TimedHoming.java`, `mechanism/command/HomeToHardStop.java` |
| Move several mechanisms together safely (states, graph) | `superstructure/SuperstructureState.java`, `StateGraphBuilder.java`, `EdgePlan.java` ([page 24](24-add-a-superstructure.md)) |
| Change how the superstructure follows paths, re-plans or holds | `superstructure/GraphFollower.java`, `EdgeRun.java` |
| Add a superstructure safety rule | `superstructure/SafetyConstraint.java`, `constraint/StowedBelowHeight.java`, `constraint/KeepOutZone.java`, `constraint/KeepOutWhileMoving.java` |
| Change the superstructure's clock or what it logs | `superstructure/SuperstructureCycle.java`, `AdvantageKitSuperstructureRecorder.java`, `diagnostics/ReplayedClock.java` |
| Home mechanisms on the first enable or re-home | `superstructure/HomingSequence.java`, `MechanismHoming.java`, `command/RehomeSuperstructure.java` |
| Drive the superstructure from commands | `superstructure/command/GoToState.java`, `GoThroughStates.java`, `ScoreAtState.java`, `Superstructure.atState` |
| Switch motion constraints from a command | `mechanism/command/UseMotionConstraints.java`, `mechanism/config/MotionSwitchable.java` |
| Tune gains live from the dashboard | `mechanism/tunable/MechanismTuning.java`, `TunableGains.java`, `LoggedTunableNumber.java` |

## Config, units and gains

| I want to... | Go to |
| --- | --- |
| Set CAN ids, bus, follower | `mechanism/config/CanMotorIds.java` |
| Set motor model, motor count, reduction | `mechanism/config/Gearbox.java` |
| Set current limits (and the supply lower limit) | `mechanism/config/CurrentLimits.java` |
| Run the closed loop in torque current (Phoenix Pro) | `mechanism/config/ControlOutput.java`, `hardware/phoenix/MotionMagicTorqueCurrentRequest.java`, `mechanism/sim/TorqueCurrentControl.java` |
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
| Change gains or constraints on a running Talon | `hardware/phoenix/TalonFXLiveConfig.java` |
| Change boot retries or what happens when they all fail | `hardware/phoenix/PhoenixRetry.java`, `RetryFailureAlarm.java`, `AlertRetryFailureAlarm.java` |

## REV Spark (REVLib)

| I want to... | Go to |
| --- | --- |
| Wire a mechanism or a swerve drive on Sparks | [page 27](27-use-rev-motors.md), `mechanism/*/io/*IOSpark.java`, `swerve/io/rev/SparkSwerve.java` |
| Change how Spark configs are built from records | `hardware/rev/SparkConfigFactory.java`, `SparkConfigTarget.java`, `SparkBaseConfigTarget.java` |
| Change unit conversion (factors, kP, kD, zero offset) | `hardware/rev/SparkUnits.java` |
| Change leader/follower control and readings | `hardware/rev/SparkMotorGroup.java`, `SparkFollower.java`, `NoSparkFollower.java` |
| Change MAXMotion vs Systemcore-profiled moves | `hardware/rev/SparkPositionControls.java`, `MaxMotionPositionControl.java`, `RioProfiledSparkPositionControl.java`, `SparkFeedforwardPlacement.java` |
| Change frame periods (CAN load) | `hardware/rev/SparkSignalPeriods.java`, `SparkSettings.java` |
| Change boot retries or the failure alert | `hardware/rev/SparkRetry.java`, `SparkConfigurationAttempt.java`, `AlertSparkRetryAlarm.java` |
| Change homing past soft limits | `hardware/rev/SoftLimitBypass.java`, `SparkSoftLimitToggle.java` |
| Change the Spark swerve module | `swerve/io/rev/ModuleIOSpark.java`, `SparkSwerveConfigFactory.java`, `DataPortSteerEncoder.java`, `CANcoderSteerEncoder.java` |

## Simulation

| I want to... | Go to |
| --- | --- |
| Change the simulated motor controller loop | `mechanism/sim/SimMotorDriver.java` |
| Change the sub-step rate | `mechanism/sim/SimStepping.java` |
| Change the battery model | `mechanism/sim/BatteryVoltage.java`, `NominalBattery.java`, `RobotControllerBattery.java`, `SimEnvironment.java`; `simulation/arena/DrivetrainBattery.java` shares the drive's |
| Change the current limit model | `mechanism/sim/StatorCurrentClamp.java`, `SupplyCurrentClamp.java` |
| Change a control mode | `mechanism/sim/ProfiledPositionControl.java`, `VelocityControl.java`, `VoltageControl.java`, `NeutralControl.java` (brake), `CoastControl.java`, `TorqueCurrentControl.java` |
| Add friction, model mismatch or a boot offset to a sim | `mechanism/sim/SimPlantOptions.java`, `SimFriction.java`, `PlantMismatch.java` |
| Make a pivot feel the mechanism it rides on | `mechanism/sim/MountMotion.java`, `CarriageMotion.java`, `ArmFrameMotion.java`, `ArmGravityLoad.java` |
| Change the simulated profiles | `mechanism/sim/TrapezoidSetpoints.java`, `ExponentialSetpoints.java`, `SetpointProfiles.java` |
| Change mechanism physics | `mechanism/sim/MotorPlant.java` (all of them), `ElevatorPlant.java`, `ArmPlant.java`, `SpinningPlant.java`, loads `PlantLoad.java` |

## Swerve drive

| I want to... | Go to |
| --- | --- |
| Wire a swerve drive into a robot | [page 21](21-add-a-swerve-drive.md), `swerve/tuner/TunerSwerve.java`, `swerve/SwerveDriveFactory.java` |
| Change what commands can ask the drive | `swerve/Drive.java` |
| Change how modules log and run | `swerve/Module.java`, `swerve/io/ModuleIOInputs.java` |
| Change the real module or gyro hardware | `swerve/io/phoenix/ModuleIOTalonFX.java`, `ModuleIOTalonFXS.java`, `swerve/io/rev/ModuleIOSpark.java`, `GyroIOPigeon2.java`, `GyroIOPigeon3.java`, `PigeonYawReader.java`; `swerve/io/t265/GyroIOT265.java`; `swerve/io/navx/GyroIONavX.java` |
| Change the heading chain built from the gyro list | `swerve/SwerveDriveFactory.java`, `swerve/heading/GyroHeading.java`, `heading/HeadingChain.java` |
| Drive a curve in auto | `swerve/path/PathShape.java`, `command/FollowPath.java` ([page 32](32-follow-a-path.md)) |
| Keep the drive from browning out | the supply limit in `TunerConstants`; in sim `swerve/sim/SupplyCurrentLimit.java`, `simulation/arena/SimBattery.java` |
| Limit how hard the drive accelerates | `swerve/setpoint/GripLimitedSetpoints.java`, `WheelLimits.java` |
| Build AdvantageKit for the 2027 beta | `tools/build_advantagekit.sh` |
| Change the pose estimator | `swerve/odometry/SwerveOdometry.java` |
| Change how fast odometry loses trust | `swerve/odometry/WheelDrift.java`, `heading/HeadingDrift.java` |
| Measure a turn without vision's corrections | `Drive.getRawHeading()` |
| Ask how sure the robot is of its pose | `Drive.getPoseStdDevs()` |
| Put the sim robot back at the start for each auto | `swerve/sim/SimulatedField.java` (`resetForAuto`), called from the robot's `SimHardware.prepareForAuto` |
| Change the maple-sim drivetrain | `swerve/sim/MapleDrivetrainFactory.java`, `ChassisPhysics.java`, `SimulatedField.java` |
| Change the sim module or its steer loop | `swerve/sim/ModuleIOSim.java`, `SubTickSteerController.java`, `WrappedExponentialSetpoint.java` |
| Change how sim applied volts are averaged | `swerve/sim/LoopVoltageAverage.java`, `AveragingMotorController.java` |
| Predict steer or drive kV and kA from the motor | `swerve/sim/SteerMotorModel.java`, `DriveMotorModel.java` |
| Change the startup drive gain check | `swerve/tuner/DriveFeedforwardCheck.java` |
| Support another controller for driving | `input/DriveInput.java` (see `XboxDriveInput.java`) |
| Change joystick driving or snap-to-angle | `swerve/command/JoystickDrive.java`, `DriveAtAngle.java`, `input/ShapedDriveInput.java` |
| Change the tuning tests T1, T3, T4 | `swerve/tuning/SteerStepTest.java`, `WheelRadiusTapeTest.java`, `TenSpinTest.java` |
| Change SysId routines | `swerve/characterization/DriveSysId.java`, `SteerSysId.java`, `FeedforwardCharacterization.java` |
| Change PathPlanner wiring | `swerve/pathplanner/PathPlannerSetup.java`, `PathPlannerSettings.java` |
| Drive to a pose (auto-align) | [page 25](25-align-and-vision.md), `swerve/align/DriveToPoseController.java`, `swerve/align/command/DriveToPose.java` |
| Change which way is forward for the driver | `field/DriverPerspective.java` |
| Change the profile math (trapezoid, exponential) | `motion/TrapezoidMotion.java`, `ExponentialMotion.java` |
| Switch a vendor on or off, port to a new WPILib | [page 31](31-wpilib-2027.md), `gradle.properties` (`starforgeVendors`), `starforge-lib/build.gradle` |
| Choose the align goal (fixed, nearest, alliance flip) | `swerve/align/FixedGoal.java`, `NearestGoal.java`, `AllianceFlippedGoal.java`, `field/FieldSymmetry.java` |
| Change align speed limits | `swerve/align/AlignConstraints.java`, `FixedAlignConstraints.java`, `SwitchedAlignConstraints.java` |
| Aim while the driver drives, snap to a lane | `swerve/align/AlignAssistController.java`, `AimAtPoint.java`, `LaneSnap.java`, `swerve/align/command/AlignAssist.java` |
| Reset odometry to a known pose | `swerve/command/ResetOdometry.java` |
| Get the sim drive kV from the motor | `swerve/tuner/TunerSwerve.java` (`simDriveGains`), `swerve/sim/SimDriveGains.java` |
| Let AdvantageKit log library `@AutoLogOutput`s | `diagnostics/StarforgeAutoLogOutputs.java` |

## Game pieces in sim

| I want to... | Go to |
| --- | --- |
| Pick up pieces with a bumper-side intake | `simulation/gamepiece/BumperIntakeZone.java`, `IntakeZoneSpec.java` (interface `IntakeZone.java`) |
| Move a piece from the intake to the holder | `simulation/gamepiece/IntakeToHolderFeed.java`, `PieceTravel.java` |
| Let a sim piece sensor see the held piece | `simulation/gamepiece/PieceHolder.java` (a `HeldPieceSensor`) |
| Launch a piece from a mechanism pose | `simulation/gamepiece/PieceLauncher.java`, `LaunchKinematics.java` |
| Add a season's scoring target to a launched piece | `simulation/gamepiece/ProjectileFactory.java` (see `PlainProjectileFactory.java`) |
| Sim a new game before maple-sim has its arena | [page 21](21-add-a-swerve-drive.md#the-day-1-field), `simulation/arena/PerimeterArenaFactory.java`, `FieldPerimeter.java`, `WallSegment.java` |
| Pick between the day-1 field and a season arena | `simulation/arena/ArenaFactory.java` |

## Aim and shoot ([page 28](28-aim-and-shoot.md))

| I want to... | Go to |
| --- | --- |
| Add or change a turret | `mechanism/turret/Turret.java`, `TurretConfig.java`, `io/TurretIO*.java` |
| Change how the turret picks a turn or unwinds | `mechanism/turret/TurretGoalSelector.java` |
| Change field-relative aim, tracking vs profiled moves | `mechanism/turret/TurretAimPlanner.java`, `TurretFrame.java`, `mechanism/sim/TrackingPositionControl.java` |
| Change the shot table | `aiming/InterpolatedShotMap.java`, `ShotSolution.java` (interface `ShotMap.java`) |
| Generate a shot map from physics | `aiming/ballistic/BallisticShotModel.java`, `ProjectileFlight.java`, `DragModel.java`, `LinearHoodSchedule.java` |
| Change shoot-on-the-move | `aiming/ShootOnTheMove.java`, `MovingShotSolution.java` |
| Correct moving shots for drag | `aiming/DragDrift.java` (interface `PieceDrift.java`) |
| Log shots with hit or miss | `aiming/shotlog/ShotRecorder.java`, `AdvantageKitShotLog.java`; read by `tools/starforge_tools/io/shot_log_reader.py` |
| Add a reason not to shoot | `aiming/ready/ReadyCheck.java`, `ShotBlocker.java`, `StandardReadyChecks.java` |
| Wire aiming into a robot | `aiming/ShotAimer.java`, `aiming/adapter/` (`TurretShotAim`, `ShotHeadingTarget`, `ShooterSpinUp`) |
| Fire sim shots from the solution | `aiming/sim/SimShotLauncher.java`, `ShotExitPose.java` |
| See a shooting superstructure state | `starforge-lib/src/test/java/org/team11785/starforge/superstructure/TurretShooterSuperstructure.java` |
| Fit a shot map from logged shots | `tools/starforge_tools/cli/shotmap_command.py`, `analysis/shotmap/` |

## CAD to sim ([page 30](30-from-cad-to-sim.md))

| I want to... | Go to |
| --- | --- |
| Read an Onshape assembly (signing, endpoints, offline replay) | `tools/starforge_tools/io/onshape/` (`request_signer.py`, `onshape_client.py`, `cad_fetcher.py`, `offline_onshape_api.py`) |
| Change how mates become joints and mechanisms | `analysis/cad/joint_tree_builder.py`, `mechanism_extractor.py` |
| Change a mechanism's generated constants | `analysis/cad/rotary_numbers.py`, `elevator_numbers.py`, `mechanism_numbers.py` |
| Change the Java or AdvantageScope output | `cli/cad/cad_constants_java_renderer.py`, `advantage_scope_config.py`, `cad_output_writer.py` |
| Change the GLB export | `io/onshape/part_model_exporter.py`, `io/gltf/glb_composer.py` |
| Test against a fake robot assembly | `tools/tests/onshape_synthetic_robot.py`, `test_cad_pipeline.py`, `test_onshape_io.py` |

## Testing and tuning

| I want to... | Go to |
| --- | --- |
| Run a PASS/FAIL step test on a mechanism | `mechanism/steptest/MechanismStepTest.java`, `StepTestCriteria.java` |
| Measure a mechanism's feedforward | `mechanism/voltagetest/MechanismVoltageTest.java`, `VoltagePass.java`; fitted by `tools/starforge_tools/analysis/fit/exact_intervals.py` |
| Make a new mechanism voltage-testable | `mechanism/voltagetest/VoltageTestable.java` |
| Make a new mechanism step-testable | `mechanism/steptest/StepTestable.java` |
| Change how a step is graded | `tuning/StepResponseTracker.java`, `StepResponse.java`, `LinearError.java`, `WrappedDegreesError.java` |
| Correct the wheel radius | `tuning/WheelRadiusCorrection.java`, `SpinWheelRadius.java`, `DistanceFromStart.java` |
| Correct the gyro scale from a spin test | `tuning/SpinCorrection.java`, `TurnCounter.java` |
| Fit kS and kV from a ramp on the robot | `tuning/FeedforwardFit.java`, `FeedforwardGains.java` |

## Robot-wide helpers

| I want to... | Go to |
| --- | --- |
| Tell real, sim and replay apart | `runtime/RobotMode.java` (`ROBOT_SIM_MODE`) |
| Time the stages of the robot loop | `diagnostics/LoopStageTimer.java`, `TimedStage.java`, `AdvantageKitStageRecorder.java`, `FpgaClock.java` |
| Give control logic the time (replay-safe) | `diagnostics/ReplayedClock.java`, `MicrosecondClock.java` |
| Change where the heading comes from | `heading/HeadingSource.java`, `FallbackHeading.java`, `EncoderHeading.java` |
| Change when a T265 reading is trusted | `heading/T265Trust.java` |
| Change joystick deadband or curve | `input/JoystickShaping.java`, `ShapedDriveInput.java` |
| Wire cameras into a robot | [page 25](25-align-and-vision.md), `vision/VisionFactory.java`, `CameraSetup.java`, `CameraConfig.java`, `swerve/vision/DriveVisionAdapter.java` |
| Add or change a camera type | `vision/io/VisionIO.java`; `vision/limelight/VisionIOLimelight.java`; `vision/photon/VisionIOPhotonVision.java`, `VisionIOPhotonVisionSim.java`; `vision/sim/VisionIOTagSim.java` |
| Add or change a vision rejection rule | `vision/reject/RejectionRule.java`, `StandardRejectionRules.java`, `RejectionLimits.java`, `RejectReason.java` |
| Change how much vision poses are trusted | `vision/trust/DistanceSquaredStdDevModel.java`, `ObservationTrust.java`, `MeasurementUse.java` |
| Change camera latency handling | `vision/LatencyCompensation.java` |
| Change what vision logs | `vision/CameraResultsLog.java`, `vision/pipeline/CameraResults.java` |
| Swap the pose estimator vision feeds | `vision/VisionMeasurementSink.java`, `swerve/odometry/SwerveOdometry.java` |
| Change the older one-call vision trust | `vision/trust/VisionTrust.java` |
| Change the vision standard deviations type | `vision/trust/MeasurementStdDevs.java` |
| Turn a Limelight frame into pose observations | `vision/limelight/LimelightObservations.java` |
| Add a field to a vision observation | `vision/PoseObservation.java`, `PoseObservationType.java` |

## LEDs and driver feedback

| I want to... | Go to |
| --- | --- |
| Ask for an LED or rumble state from a subsystem | `feedback/FeedbackRequest.java`, `CombinedFeedbackRequest.java` |
| Change how a winner is picked | `feedback/RequestArbitration.java`, `PriorityRequest.java` (`beats`), `feedback/led/SegmentRequests.java` |
| Set up the LED strip and segments | `feedback/led/LedStatus.java`, `LedSegment.java`, `LedState.java`, `LedPriority.java` |
| Change a built-in state's color or priority | `feedback/led/status/DefaultLedStates.java`, `feedback/led/LedPriority.java` |
| Change when error, battery, endgame or disabled states show | `feedback/led/status/ErrorAlertStatus.java`, `BatteryStatus.java`, `EndgameStatus.java`, `DisabledStatus.java`, `RobotStatusLeds.java` |
| Log the battery or alert counts the LEDs read | `feedback/led/status/AdvantageKitStatusInputs.java`, `LoggedBatteryMonitor.java`, `BatteryIORobotController.java`, `LoggedAlertCounts.java` |
| Add a pattern | `feedback/led/pattern/LedPattern.java`, `LedPatternVisitor.java`, an existing pattern such as `BlinkPattern.java` |
| Use a WPILib `LEDPattern` | `feedback/led/pattern/WpilibLedPattern.java` |
| Drive a strip, CANdle or Blinkin | `feedback/led/io/LedIOAddressable.java`, `LedIOCandle.java`, `CandleSegmentWriter.java`, `LedIOBlinkin.java`, `BlinkinPattern.java` |
| Change what is logged for LEDs | `feedback/led/AdvantageKitLedRecorder.java` |
| Rumble the controller | `feedback/rumble/RumbleStatus.java`, `DefaultRumbleStates.java`, `PulseRumble.java`, `GenericHidRumbleOutput.java` |

## Operator input ([page 26](26-operator-input-and-apps.md))

| I want to... | Go to |
| --- | --- |
| Describe a season's scoring targets | `operator/TargetGridBuilder.java`, `TargetGrid.java`, `OperatorTarget.java`, `PieceType.java`; example `src/test/java/.../operator/chargedup/ChargedUpGrid.java` |
| Change the grid JSON the app reads | `operator/TargetGridJson.java` (bump `FORMAT` on a breaking change) |
| Change how a selection is accepted | `operator/OperatorSelection.java` |
| Take selections from the app, a script or nothing | `operator/io/OperatorSelectionIONT4.java`, `OperatorSelectionIOSim.java`, `OperatorSelectionIONone.java` |
| Change the topics shared with the app | `operator/io/OperatorTopics.java` (and the app's `data/OperatorTopics.kt`) |
| Use a button box | `operator/buttonbox/OperatorSelectionIOButtonBox.java`, `ButtonBoxConfig.java` |
| Drive to the selected target or go to its state | `operator/SelectedTargetGoal.java`, `SelectedState.java`, `command/AlignAndScoreSelected.java`, `GoToSelectedState.java` |
| Show the selected piece on the LEDs | `operator/SelectedPieceLeds.java` |
| Send status back to the app | `operator/status/OperatorStatusPublisher.java`, `OperatorStatusOutputNT4.java` |
| Forward the app over USB to the robot | `tools/starforge_tools/cli/operator_relay_command.py`, `io/relay/tcp_relay.py` |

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
| See which superstructure edges a match took and how long | `tools/starforge_tools/cli/graph_command.py`, `analysis/superstructure/edge_timeline.py` |
| Pick an auto on the Driver Station | `opmode.OpModeCommands`, `opmode.DriverStationOpModes` |
| Check log health (overruns, brownouts) | `starforge health` |
| See what gets worse from match to match | `starforge trend`: `tools/starforge_tools/analysis/trend/metric_kind.py` (what counts as worse), `cli/match_health_reader.py` |
| Check that replay matches | `starforge replay-check` ([page 5](05-use-the-tools.md#sim-and-replay-checks)): `tools/starforge_tools/analysis/replay/replay_comparison.py` |
| Drive a sim with a scripted Driver Station | `tools/starforge_tools/io/driverstation/` (`scripted_driver_station.py`, `packet_schedule.py`, `nt4_string_publisher.py`) |
| Forward the operator app to the robot (`operator-relay`) | `tools/starforge_tools/io/relay/` (`tcp_relay.py`, `adb_reverse.py`, `robot_address.py`) |
| Run the robot jar headless or in replay | `tools/starforge_tools/io/robotsim/`, `cli/simcheck/sim_session.py` |
| Add a sim-check criterion kind | `tools/starforge_tools/analysis/simcheck/criterion.py` (see `pose_criterion.py`, `value_criterion.py`), `cli/simcheck/criterion_parsing.py` |
| Change how the auto run is found | `tools/starforge_tools/analysis/simcheck/auto_window.py` |
| Change the `starforge-sim.toml` format | `tools/starforge_tools/cli/simcheck/config_loading.py`, `plan_parsing.py`, `criterion_parsing.py` |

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
