# Starforge library architecture

## What belongs here

Only code that is true for any robot: math, trust rules, parsing, timing, strategy interfaces, and
whole subsystems that every robot of a kind needs (the swerve drive, generic mechanisms). Anything
that knows a specific robot's CAN ids, gear ratios, gains, `Constants` or generated `TunerConstants`
stays in the robot repo and is passed in through config records and constructors. When a choice is
robot-specific (which gyros are fitted, which motors, which season's field), the library takes it as
a parameter: a `NamedGyro` list, a `DCMotor`, a `SimulatedArena`.

## Package layout

```
org.team11785.starforge
├── diagnostics          loop timing; StarforgeAutoLogOutputs lets AdvantageKit read library @AutoLogOutputs
│   ├── TimedStage               interface: a stage with a log key (robots use an enum)
│   ├── StageDurationRecorder    strategy: where durations go
│   ├── AdvantageKitStageRecorder   records to AdvantageKit outputs
│   ├── LoopStageTimer           times stages with no allocation per loop
│   ├── MicrosecondClock         strategy: time source
│   ├── ReplayedClock            AdvantageKit loop time; the default for control logic (D20)
│   └── FpgaClock                live Systemcore FPGA time; measurements only
├── field                AllianceFlip, AllianceSource (DriverStationAlliance), DriverPerspective, FieldSymmetry
│                        (Rotational / Mirrored)
├── feedback             LEDs and rumble through priority requests; subsystems never touch outputs
│   ├── FeedbackRequest          what a subsystem holds: setActive / activateFor / clear
│   ├── PriorityRequest, RequestArbitration   highest active priority wins, later start breaks ties
│   ├── CombinedFeedbackRequest  one call drives an LED and a rumble request
│   ├── led                      LedStatus arbiter per LedSegment -> LedPixels -> LedIO (Sim / None);
│   │                            LedState, LedPriority, AdvantageKitLedRecorder (LEDs/<segment>/)
│   │   ├── pattern              solid, blink, breathe, chase, progress bar (allocation-free),
│   │   │                        WpilibLedPattern adapter; LedPatternVisitor for on-device animation
│   │   ├── io                   LedIOAddressable (PWM strip), LedIOCandle (Phoenix 6 CANdle),
│   │   │                        LedIOBlinkin (BlinkinPattern table), HAL behind small interfaces
│   │   └── status               DefaultLedStates; error / battery / endgame / disabled sources;
│   │                            RobotStatusLeds wires them in; LoggedBatteryMonitor (BatteryIO)
│   │                            and LoggedAlertCounts log what they read under RobotStatus/
│   └── rumble                   RumbleStatus arbiter, SteadyRumble / PulseRumble, GenericHidRumbleOutput
├── hardware.rev         REVLib plumbing for SPARK MAX / Flex (page 27, D22)
│   ├── SparkMotorGroup          leader + SparkFollowerMotor; voltage, velocity and setpoint requests
│   ├── SparkConfigFactory       config records -> SparkConfigTarget calls in mechanism units;
│   │                            SparkBaseConfigTarget writes them into a SparkBaseConfig
│   ├── SparkUnits               conversion factors, kP/kD duty-cycle conversion, zero offsets
│   ├── SparkPositionControl     strategy: MaxMotionPositionControl / RioProfiledSparkPositionControl
│   ├── SparkRetry               configure retried, SparkRetryAlarm (AlertSparkRetryAlarm) on failure
│   └── SoftLimitBypass, SparkLiveConfig   homing past soft limits, live gain changes
├── hardware.phoenix     Phoenix plumbing shared by every mechanism and the swerve drive
│   ├── PhoenixSignals, PhoenixSignalGroup   one refreshAll per CAN bus per loop
│   ├── PhoenixSettings, PhoenixContext      FOC, signal rates and the odometry thread, one context
│   ├── PhoenixOdometryThread, QueueDrain    high-rate samples into queues, drained once per loop
│   ├── PhoenixRetry             config/position calls retried while the bus boots; a
│   │                            RetryFailureAlarm (AlertRetryFailureAlarm) when they all fail
│   ├── TalonFXMotorGroup        leader + FollowerMotor (TalonFXFollower / NoFollower)
│   ├── TalonFXConfigFactory     config records -> TalonFXConfiguration in mechanism rotations,
│   │                            hardware limits through HardwareLimitFill
│   ├── HardLimitState           strategy: TalonFXHardLimitSignals (fault signals) / NoHardLimitState
│   ├── TalonFXLiveConfig        non-blocking slot / Motion Magic applies for live tuning
│   ├── MotionMagicRequest       strategy: trapezoid or Expo, voltage or torque current, per slot
│   ├── VelocityRequest          strategy: VelocityVoltage or VelocityTorqueCurrentFOC
│   └── PhoenixAttempt           one retried call: TalonFX / CANcoder / CANrange configuration
├── opmode               autos on the Driver Station: OpModeCommands pairs OpModes with commands;
│                        OpModeRegistry strategy: DriverStationOpModes / a fake in tests
├── mechanism
│   ├── config           records: CanMotorIds, Gearbox, CurrentLimits, MotorGroupConfig,
│   │                    MechanismGains, MotionConstraints, ProfileShape, SoftLimits, MechanismUnits,
│   │                    HardwareLimits + LimitSwitchSource (Talon limit switches, auto-set);
│   │                    ControlOutput (voltage / torque current), LiveGains, MotionSwitchable
│   ├── model            FeedforwardFromModel -> ModelFeedforward; GravityLoad strategies;
│   │                    MechanismFeedforward (Talon-style kS + kG + kV + kA), PositionFeedforward
│   ├── sim              SimMotorDriver runs a SimControl (Neutral/Coast/Voltage/Velocity/
│   │                    ProfiledPosition/TorqueCurrent) at 1 kHz over a MotorPlant
│   │                    (Elevator/Arm/Spinning) with PlantLoad, SimFriction, PlantMismatch,
│   │                    MountMotion coupling, stator and supply clamps; SimPlantOptions;
│   │                    SimHardLimits (switches + auto-set from the true position), PlantTruth
│   ├── enable           HoldOnEnable: hold position / stop when the robot enables
│   ├── homing           HomingProcedure strategy: HardStopHoming (StallDetector) /
│   │                    LimitSwitchHoming, behind HomingTarget / Homeable
│   ├── seed             PositionSeed strategy: ExternalPositionSeed (seed and check, belt-skip
│   │                    alarm) / NoPositionSeed; ExternalPositionSource (absolute encoder,
│   │                    linear absolute, limit switch)
│   ├── riocontrol       PivotIORioControl, ElevatorIORioControl: ProfiledPIDController on the
│   │                    Systemcore from an ExternalPositionSource, Talon in voltage mode
│   ├── guard            OutputGuard strategy: LimitSwitchGuard; Elevator/PivotIOSwitchGuard decorators
│   │                    TimedHoming adds a deadline (HomeToHardStop, superstructure)
│   ├── tunable          TunableNumber strategy (Fixed / LoggedTunableNumber), TunableGains,
│   │                    TunableMotion, MechanismTuning
│   ├── visualization    ComponentPoseLayout + ComponentPoseLogger: Pose3d[] in config.json order
│   ├── mount            MechanismMount: pose a mechanism hangs from (FixedMount, Elevator, PivotArm)
│   ├── elevator         Elevator, ElevatorConfig, ElevatorPoses, StageKinematics,
│   │                    ElevatorStages (per-stage kS/kG/kA and mass)
│   │   └── io           ElevatorIO, ElevatorIOInputs (@AutoLog), TalonFX / Sim / None
│   ├── pivot            PivotArm, PivotConfig, PivotVisualization (ComponentAxis), PivotPoses,
│   │                    PivotEncoder (rotor / fused or remote CANcoder)
│   │   └── io           PivotIO, PivotIOInputs, TalonFX / Sim / None
│   ├── roller           Roller, RollerConfig, PieceDetector (current / sensor)
│   │   └── io           RollerIO, RollerIOInputs, TalonFX / Sim / None;
│   │                    PieceSensorIO (CANrange / DIO / Sim / None / DistancePieceSensor),
│   │                    PieceSensorIOInputs, read once per loop
│   ├── flywheel         Flywheel, FlywheelConfig
│   │   └── io           FlywheelIO, FlywheelIOInputs, TalonFX / Sim / None
│   ├── turret           Turret, TurretConfig, TurretGoalSelector (cable wrap, unwind),
│   │                    TurretFrame, TurretAimPlanner (track with feedforward / profiled move)
│   │   └── io           TurretIO, TurretIOInputs, TalonFX / Sim / None
│   ├── command          MoveToHeight, MoveToAngle, RunRollerUntilPiece, RunRollerAtVolts,
│   │                    EjectUntilClear, SpinUpFlywheel, HomeToHardStop, RunHoming,
│   │                    UseMotionConstraints
│   ├── steptest         MechanismStepTest = HoldStepStart + MeasureStepResponse (PASS/FAIL)
│   └── voltagetest      MechanismVoltageTest = MoveToTestStart + RunVoltagePass; strategy: VoltageShape
├── motion               allocation-free profiles: TrapezoidMotion, ExponentialMotion, ProfileState
├── sensor               Systemcore and CAN sensors that are not a motor's encoder
│   ├── SensorRefreshGroup       every sensor refreshed once at the top of robotPeriodic
│   ├── InputsLog                strategy: AdvantageKitInputsLog / NoInputsLog (tests)
│   ├── MechanismTruth           a sim mechanism's true position for sim sensors
│   ├── distance                 DistanceSensorIO: analog / ping ultrasonic, CANrange, Sim, None;
│   │                            LaserCAN / PWF TOF / REV 2m stubs; SimDistanceSource strategies
│   ├── encoder                  AbsoluteEncoderIO (duty cycle, analog, pot, CANcoder, Sim, None),
│   │                            RelativeEncoderIO (quadrature, Sim, None), AngleWrap strategy
│   └── limit                    LimitSwitchIO (DIO NO/NC, Sim, None), SimSwitchTrigger
├── heading              where the robot heading comes from
│   ├── HeadingSource            strategy interface
│   ├── EncoderHeading           wheel-only heading
│   ├── FallbackHeading          primary with jump-free fallback
│   ├── HeadingChain             [a, b] + last resort -> nested FallbackHeadings
│   └── T265Trust                when a T265 reading can be used
├── input
│   ├── DriveInput               strategy: forward, left, counter-clockwise in [-1, 1]
│   ├── XboxDriveInput           an Xbox pad as a DriveInput
│   ├── ShapedDriveInput         round deadband + squared response, allocation-free
│   └── JoystickShaping          the same shaping on raw values
├── simulation.gamepiece season-free maple-sim game pieces (arena and piece type passed in)
│   ├── IntakeZone               strategy: BumperIntakeZone (maple-sim intake on a bumper side)
│   ├── IntakeToHolderFeed       zone -> PieceTravel -> PieceHolder (a HeldPieceSensor)
│   └── PieceLauncher            LaunchKinematics + ProjectileFactory -> maple-sim projectile
├── simulation.arena     the day-1 field for a season maple-sim does not model yet
│   ├── FieldPerimeter           WallSegments: outerWalls(AprilTag layout) + withWalls(game walls)
│   ├── PerimeterFieldMap        one maple-sim border line per wall
│   ├── NewSeasonArena           SimulatedArena on that map, no game pieces
│   ├── SimBattery               fresh or worn battery for the simulated drive
│   ├── DrivetrainBattery        the same battery for the mechanisms (BatteryVoltage, ElectricalLoad)
│   └── ArenaFactory             strategy: PerimeterArenaFactory (robots add a season factory)
├── operator             operator input as data and a logged selection (page 26, D21)
│   ├── TargetGrid, TargetGridBuilder, OperatorTarget, PieceType   the season's targets as data
│   ├── TargetGridJson           the grid as the app's JSON, written once
│   ├── OperatorSelection        logged inputs -> accepted target and piece (SensorRefresh)
│   ├── SelectedTargetGoal, SelectedState, StatesByName   AlignGoal and superstructure state
│   ├── FilledTargets, SelectedPieceLeds, OperatorTargeting (facade)
│   ├── io                       strategy: OperatorSelectionIO (NT4, Sim, None); @AutoLog inputs;
│   │                            SelectionMessage, HeartbeatWatch, OperatorTopics
│   ├── buttonbox                OperatorSelectionIOButtonBox; ButtonPresses strategy (GenericHID)
│   ├── status                   OperatorStatusPublisher -> strategy OperatorStatusOutput (NT4);
│   │                            SuperstructureStatus, HeldPiece
│   └── command                  AlignAndScoreSelected, GoToSelectedState, MarkSelectedFilled
├── runtime
│   └── RobotMode                REAL / SIM / REPLAY; ROBOT_SIM_MODE=REPLAY is set by starforge replay-check
├── aiming               aim and shoot (page 28)
│   ├── ShotMap                  strategy: InterpolatedShotMap (rows of ShotSolution, no allocation)
│   ├── ballistic                BallisticShotModel (HoodSchedule, DragModel, ProjectileFlight) -> a map
│   ├── ShootOnTheMove           virtual target T − v·s(d), iterated; strategy: PieceDrift (UndampedDrift, DragDrift)
│   ├── ready                    ReadyToShootGate over ReadyChecks, first failing ShotBlocker, debounce
│   ├── ShotAimer                facade: solve, fill ShotConditions from ShotMeasurements, gate, AimingRecorder
│   ├── adapter                  TurretShotAim, ShotHeadingTarget (no turret), ShooterSpinUp, measurements
│   ├── shotlog                  ShotRecorder -> strategy ShotLog (AdvantageKitShotLog), read by starforge shotmap
│   └── sim                      ShotExitPose, SimShotLauncher -> PieceLauncher
├── superstructure       safe coordination of several mechanisms (page 24)
│   ├── SuperstructureState, StateGraphBuilder -> StateGraph (BFS next-hop table, built once)
│   ├── EdgePlan                 joint order inside an edge: parallel / first(...).then(...)
│   ├── GraphFollower            plain-Java logic: path, re-plan, hold, homing gate; EdgeRun per edge
│   ├── HomingSequence           MechanismHoming per mechanism, OnHomingTimeout, alarms strategy
│   ├── Superstructure           thin subsystem: runs SuperstructureCycle (clock + recorder);
│   │                            AtStateCondition for Trigger
│   ├── constraint               strategy: SafetyConstraint (StowedBelowHeight, KeepOutZone,
│   │                            KeepOutWhileMoving)
│   ├── joint                    ElevatorJoint, PivotJoint, RollerVoltsJoint adapters
│   └── command                  GoToState, GoThroughStates, ScoreAtState, RehomeSuperstructure
├── tuning               characterization math (no hardware)
│   ├── StepResponseTracker, StepResponse (SteerStepResult: deprecated adapter)
│   ├── StepErrorMeasure         strategy: WrappedDegreesError, LinearError
│   ├── WheelRadiusCorrection, SpinWheelRadius, DistanceFromStart
│   ├── TurnCounter, SpinCorrection
│   └── FeedforwardFit, FeedforwardGains
├── swerve               the swerve drive (see "Swerve" below)
│   ├── Drive                    facade commands talk to; Module; DriveConfig; ModuleCorner
│   ├── SwerveDriveFactory       IOs + NamedGyro list -> Modules, heading chain, odometry, Drive
│   ├── odometry                 SwerveOdometry: odometry + PoseCorrection from vision, weighed by
│   │                            PoseUncertainty (WheelDrift, HeadingDrift, slip, 5σ gate)
│   ├── heading                  GyroHeading: a GyroIO as a HeadingSource, logged as Drive/Gyro/<name>
│   ├── io                       ModuleIO, GyroIO, @AutoLog inputs, None (replay)
│   │   ├── phoenix              ModuleIOTalonFX, ModuleIOTalonFXS, GyroIOPigeon2, GyroIOPigeon3, GyroMountPose
│   │   ├── rev                  ModuleIOSpark, SparkSwerve adapter, DataPort / CANcoder steer encoders
│   │   ├── t265                 GyroIOT265 (t265-bridge over NetworkTables)
│   │   └── navx                 GyroIONavX (Studica)
│   ├── steer                    SteerGains, SteerExpoLimits, SteerExpoConstants, SteerControlSpec
│   ├── sim                      maple-sim: MapleDrivetrainFactory, SimulatedField, ModuleIOSim,
│   │                            GyroIOSim, SubTickSteerController, WrappedExponentialSetpoint,
│   │                            SteerMotorModel, DriveMotorModel, ChassisPhysics, SimDriveGains,
│   │                            SimOdometryTimestamps, LoopVoltageAverage, AveragingMotorController,
│   │                            SupplyCurrentLimit
│   ├── setpoint                 SetpointPlanner strategy inside Drive.runVelocity: ImmediateSetpoints,
│   │                            GripLimitedSetpoints (WheelLimits) -> DriveSetpoint (velocity + acceleration);
│   │                            SetpointTracker carries it from loop to loop
│   ├── path                     PathShape (points) + WheelLimits -> DrivePath (timed), GripConstraint,
│   │                            PathFollower, PathSource (FixedPath, AlliancePath); command/FollowPath
│   ├── tuner                    TunerSwerve: Tuner X TunerConstants -> every config above;
│   │                            DriveFeedforwardCheck (startup gain sanity check)
│   ├── command                  JoystickDrive, DriveAtAngle, StopWithX, PointModules, ResetHeading,
│   │                            ResetOdometry
│   ├── align                    DriveToPoseController (DistanceProfile + HeadingProfile), AlignGoal
│   │   │                        (Fixed / Nearest / AllianceFlipped), AlignConstraintsSource,
│   │   │                        AlignAssistController, HeadingTarget, TranslationAssist (LaneSnap)
│   │   └── command              DriveToPose, AlignAssist, AlignLog
│   ├── vision                   DriveVisionAdapter: the drive as vision's sink, heading, yaw rate
│   ├── characterization         DriveSysId, SteerSysId, FeedforwardCharacterization,
│   │                            WheelRadiusSpinCharacterization and their loggers
│   ├── tuning                   T1 SteerStepTest, T3 WheelRadiusTapeTest, T4 TenSpinTest
│   └── pathplanner              PathPlannerSetup + one class per AutoBuilder callback, LocalADStarAK
└── vision
    ├── Vision, VisionCamera     subsystem; one camera = IO + CameraProcessor + CameraResultsLog
    ├── VisionFactory            CameraSetup list -> Vision; standardPipeline()
    ├── VisionMeasurementSink    the pose estimator (SwerveOdometry implements it)
    ├── LatencyCompensation, VisionClock (LoggerVisionClock), RobotYawSource, YawRateSource
    ├── RobotPoseSource          where the robot really is (the sim's true pose)
    ├── PoseObservation, PoseObservationType, TargetObservation, CameraConfig
    ├── io                       VisionIO, VisionIOInputs (@AutoLog), VisionIONone (replay)
    ├── limelight                VisionIOLimelight (WPILib's driver), LimelightObservations
    ├── photon                   VisionIOPhotonVision, VisionIOPhotonVisionSim (photonlib)
    ├── sim                      VisionIOTagSim, TagVisibility, SimCameraSpec (no native code)
    ├── reject                   RejectionRule strategies, RejectionPipeline, RejectReason
    ├── trust                    StdDevModel (DistanceSquaredStdDevModel), MeasurementUse,
    │                            VisionStdDevs, VisionTrust (one-call adapter)
    └── pipeline                 VisionPipeline (reject, weigh, restrict), CameraProcessor
```

## Mechanisms

Each mechanism type has an IO interface whose inputs are a top-level `@AutoLog` class, and three
IO strategies: Talon FX (Phoenix 6), Sim and None (replay). Units are SI at the mechanism: meters
for an elevator, radians (0 horizontal) for a pivot, radians per second for flywheels and rollers.
Gains use the same units; `MechanismUnits` converts them to Talon "mechanism rotations" (for an
elevator the sensor-to-mechanism ratio makes one rotation one meter).

The Sim IO runs the same control math as the Talon FX at 1 kHz (`SimStepping`): Motion Magic
trapezoid or Expo, kP on position error, kD on velocity error, Talon-style feedforward, soft limits,
stator and supply current limits and battery clamp. The plant is a plain-Java DC motor with a
gravity load (tilted mast, an arm's real center of mass, the parent mechanism's tilt and
acceleration), optional friction and model mismatch. Brake and coast are simulated.
SparkMax IO is not written yet; the IO interfaces and config records hold nothing Phoenix-specific.

## Swerve

`Drive` is the only class commands see. `SwerveDriveFactory.create(moduleIOs, gyros, config, lock)`
builds it the same way for real, sim and replay, so replay stays faithful: only the IO objects
differ. Heading comes from the first connected gyro in the `NamedGyro` list and from the wheels
when none are (`HeadingChain` over `FallbackHeading`). Log keys are fixed by the library:
`Drive/Module<N>`, `Drive/Gyro/<name>`, `SwerveStates/*`, `SwerveChassisSpeeds/*`, `Odometry/Robot`.

A robot plugs its Tuner X `TunerConstants` in through `tuner.TunerSwerve`, which gives the
`DriveConfig`, the Talon FX module IOs, the Pigeon 2, the sim module spec and the steer control the
sim copies. Nothing in the library reads `TunerConstants` itself. The sim steer loop runs the real
Slot0 gains and Motion Magic Expo profile on every 1 kHz physics sub-tick, so steer tuning done in
sim carries over. `SimulatedField` is the only place that touches maple-sim's static arena. The sim
logs each module's applied volts as the time-weighted average over the loop's sub-ticks
(`LoopVoltageAverage`); the real Talon logs one sampled `MotorVoltage`.

Driver commands read a `DriveInput`, so any controller works; `XboxDriveInput` adapts an Xbox pad.

`Drive` uses `@AutoLogOutput`, which AdvantageKit only reads in allowed packages: the robot calls
`StarforgeAutoLogOutputs.allow()` in its `Robot` constructor.

## Rules

- Pure Java 25. No lambdas or method references unless an external API forces it.
- One class, record, enum or interface per file.
- Small focused functions; self-documenting names. No `//` comments; `/** */` only for a
  non-obvious constraint.
- Every number is a named constant.
- Always import; never a fully-qualified name inline.
- Manual dependency injection through constructors. Variation goes behind a strategy interface
  (`MicrosecondClock`, `StageDurationRecorder`, `HeadingSource`), not into branches.
- Code that runs every loop must not allocate per call. Where a convenience method allocates, an
  allocation-free form sits next to it (`ChassisSpeedsFrames.toRobotRelative`).
- WPILib, the WPILib command library, AdvantageKit, Phoenix 6, maple-sim, PathPlannerLib and
  Studica are `compileOnly`; the robot supplies them through its vendordeps.
- New packages get a `package-info.java` saying what they hold.
- Tests use JUnit 5 and must not need WPILib native libraries.

# Tools architecture

`tools/starforge_tools` is one Python package (console script `starforge`, numpy only). Layers only
depend downward: `cli` → `analysis`/`source` → `io` types.

```
starforge_tools
├── io                    files in and out, no math
│   ├── wpilog_reader            dependency-free .wpilog parsing
│   ├── wpilog_writer            synthetic logs for tests
│   ├── key_selector, log_series, time_series, missing_key_error
│   ├── source_files, tracking_baseline
│   ├── tuned_values             strategy: TunedValueSource (FitJsonSource, KeyValueSource, LogTunableSource)
│   ├── driverstation            scripted DS: DsPlan, OpMode picks and joysticks on a fixed 10 ms schedule, over the HAL WebSocket
│   ├── relay                    TcpRelay (operator app -> robot NT4), adb reverse, 10.TE.AM.2 address
│   ├── robotsim                 build the robot jar, run it headless or in replay, find its logs
│   ├── onshape                  strategy: OnshapeApi (LiveOnshapeApi signed, OfflineOnshapeApi, RecordingOnshapeApi);
│   │                            OnshapeClient endpoints, CadFetcher facade, TranslationPoller, PartModelExporter
│   ├── cad                      CAD data: CadSnapshot, CadOccurrence, CadMate, MassProperties, MateLimits
│   └── gltf                     GLB read/write, GlbComposer (parts placed by 4x4 transforms)
├── analysis              pure math on numpy arrays
│   ├── resampling, time_window, statistics
│   ├── derivatives              strategy: DerivativeEstimator (SavitzkyGolay, CentralDifference)
│   ├── gravity                  strategy: GravityModel (NoGravity, ElevatorGravity, ArmGravity)
│   ├── fit                      sample_preparation (exact_intervals, or a derivative on a grid) → feedforward_fitter
│   ├── motors                   DcMotor catalog, MotorDrive, plant_estimation (kA → inertia)
│   ├── superstructure           edge_timeline: visited path and time per edge
│   ├── cad                      JointTreeBuilder (rigid links, revolute/slider joints), MechanismExtractor;
│   │                            strategy: MechanismNumbers (RotaryNumbers, ElevatorNumbers); inertia_math, summary diff
│   ├── replay                   compare ReplayOutputs/ with RealOutputs/ per key
│   ├── shotmap                  bin logged shots; strategy: RowFit (LandingFit, HitWindowFit); flight_time
│   ├── simcheck                 longest auto window, step tests; strategy: Criterion (PoseCriterion, ValueCriterion)
│   │                            with ValueSampler (WindowEnd, Extreme, Event)
│   ├── trend                    MatchHealth per log (MetricKind -> value); drift_detection: newest against the usual
│   └── tracking                 step_detection → step_analysis → step_summary → regression_detection
│       └── differences          strategy: DifferenceRule (LinearDifference, WrappedAngleDifference)
├── source                pure text patching of Java
│   ├── source_patcher           strategy: ConstantDeclarationPatcher, BuilderCallPatcher
│   ├── patch_planning           a name is patched only when it matches exactly one literal
│   └── java_literals, unified_diff, tuned_value_naming
└── cli                   argparse and printing
    ├── command                  strategy: one Command per subcommand (fit, track, saveback, keys, twin, graph,
    │                            ds, sim-run, replay-check, sim-check, operator-relay, health, trend)
    ├── simcheck                 starforge-sim.toml loading, SimSession (record and replay), stage runner
    └── table_renderer           strategy: PlainTableRenderer, MarkdownTableRenderer
```

Rules: one class or dataclass per file; small functions; named constants; no `#` comments, only
docstrings for constraints that are not obvious; tests in `tools/tests` (unittest style, run with
pytest or `python3 -m unittest discover -s tests -t .`).
