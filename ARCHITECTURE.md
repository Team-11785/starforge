# Starforge library architecture

## What belongs here

Only code that is true for any robot: math, trust rules, parsing, timing and strategy interfaces.
Anything that knows about a specific drivetrain, motor controller, CAN id, `Constants` or a
robot's IO classes stays in the robot repo. When a class mixes both, the library keeps the
interface and the robot keeps the implementation (for example, `GyroHeading` stays in the robot
and implements `HeadingSource`).

## Package layout

```
org.team11785.starforge
├── diagnostics          loop timing
│   ├── TimedStage               interface: a stage with a log key (robots use an enum)
│   ├── StageDurationRecorder    strategy: where durations go
│   ├── AdvantageKitStageRecorder   records to AdvantageKit outputs
│   ├── LoopStageTimer           times stages with no allocation per loop
│   ├── MicrosecondClock         strategy: time source
│   └── FpgaClock                roboRIO FPGA time
├── hardware.phoenix     Talon FX plumbing shared by every mechanism IO
│   ├── PhoenixSignals, PhoenixSignalGroup   one refreshAll per CAN bus per loop
│   ├── PhoenixSettings, PhoenixContext      FOC and signal rates, handed to IO constructors
│   ├── TalonFXMotorGroup        leader + FollowerMotor (TalonFXFollower / NoFollower)
│   ├── TalonFXConfigFactory     config records -> TalonFXConfiguration in mechanism rotations
│   └── MotionMagicRequest       strategy: trapezoid or Expo request
├── mechanism
│   ├── config           records: CanMotorIds, Gearbox, CurrentLimits, MotorGroupConfig,
│   │                    MechanismGains, MotionConstraints, ProfileShape, SoftLimits, MechanismUnits
│   ├── model            FeedforwardFromModel -> ModelFeedforward; GravityLoad strategies;
│   │                    MechanismFeedforward (Talon-style kS + kG + kV + kA)
│   ├── sim              SimMotorDriver runs a SimControl (Neutral/Voltage/Velocity/
│   │                    ProfiledPosition) at 1 kHz over a SimPlant (Elevator/Arm/Flywheel/Roller)
│   ├── mount            MechanismMount: pose a mechanism hangs from (FixedMount, Elevator, PivotArm)
│   ├── elevator         Elevator, ElevatorConfig, ElevatorPoses, StageKinematics
│   │   └── io           ElevatorIO, ElevatorIOInputs (@AutoLog), TalonFX / Sim / None
│   ├── pivot            PivotArm, PivotConfig, PivotVisualization
│   │   └── io           PivotIO, PivotIOInputs, TalonFX / Sim / None
│   ├── roller           Roller, RollerConfig, PieceDetector (current / sensor)
│   │   └── io           RollerIO, RollerIOInputs, TalonFX / Sim / None
│   ├── flywheel         Flywheel, FlywheelConfig
│   │   └── io           FlywheelIO, FlywheelIOInputs, TalonFX / Sim / None
│   ├── command          MoveToHeight, MoveToAngle, RunRollerUntilPiece, SpinUpFlywheel
│   └── steptest         MechanismStepTest = HoldStepStart + MeasureStepResponse (PASS/FAIL)
├── heading              where the robot heading comes from
│   ├── HeadingSource            strategy interface
│   ├── EncoderHeading           wheel-only heading
│   ├── FallbackHeading          primary with jump-free fallback
│   └── T265Trust                when a T265 reading can be used
├── input
│   └── JoystickShaping          round deadband + squared response
├── tuning               characterization math (no hardware)
│   ├── StepResponseTracker, SteerStepResult, StepResponse
│   ├── StepErrorMeasure         strategy: WrappedDegreesError, LinearError
│   ├── WheelRadiusCorrection, SpinWheelRadius, DistanceFromStart
│   ├── TurnCounter, SpinCorrection
│   └── FeedforwardFit, FeedforwardGains
└── vision
    ├── PoseObservation, PoseObservationType
    ├── trust
    │   ├── VisionTrust          accept/reject + std devs (AdvantageKit template rules)
    │   └── MeasurementStdDevs
    └── limelight
        └── LimelightBotpose     botpose array parsing
```

## Mechanisms

Each mechanism type has an IO interface whose inputs are a top-level `@AutoLog` class, and three
IO strategies: Talon FX (Phoenix 6), Sim and None (replay). Units are SI at the mechanism: meters
for an elevator, radians (0 horizontal) for a pivot, radians per second for flywheels and rollers.
Gains use the same units; `MechanismUnits` converts them to Talon "mechanism rotations" (for an
elevator the sensor-to-mechanism ratio makes one rotation one meter).

The Sim IO runs the same control math as the Talon FX at 1 kHz (`SimStepping`): Motion Magic
trapezoid or Expo, kP on position error, kD on velocity error, Talon-style feedforward, soft limits,
stator current limit and battery clamp. Gravity is fed to the WPILib plant as its equivalent motor
voltage from `FeedforwardFromModel`, which handles a tilted mast and an arm's real center of mass.
SparkMax IO is not written yet; the IO interfaces and config records hold nothing Phoenix-specific.

## Rules

- Pure Java 17. No lambdas or method references unless an external API forces it.
- One class, record, enum or interface per file.
- Small focused functions; self-documenting names. No `//` comments; `/** */` only for a
  non-obvious constraint.
- Every number is a named constant.
- Always import; never a fully-qualified name inline.
- Manual dependency injection through constructors. Variation goes behind a strategy interface
  (`MicrosecondClock`, `StageDurationRecorder`, `HeadingSource`), not into branches.
- Code that runs every loop must not allocate per call. Where a convenience method allocates, an
  allocation-free form sits next to it (`LimelightBotpose.fillOrientation`).
- WPILib, the WPILib command library, AdvantageKit and Phoenix 6 are `compileOnly`; the robot
  supplies them.
- Tests use JUnit 5 and must not need WPILib native libraries.

# Tools architecture

`tools/starforge_tools` is one Python package (console script `starforge`, numpy only). Layers only
depend downward: `cli` → `analysis`/`source` → `io` types.

```
starforge_tools
├── io                    files in and out, no math
│   ├── wpilog_reader            dependency-free .wpilog parsing (old scripts use it through common/wpilog.py)
│   ├── wpilog_writer            synthetic logs for tests
│   ├── key_selector, log_series, time_series, missing_key_error
│   ├── source_files, tracking_baseline
│   └── tuned_values             strategy: TunedValueSource (FitJsonSource, KeyValueSource, LogTunableSource)
├── analysis              pure math on numpy arrays
│   ├── resampling, time_window, statistics
│   ├── derivatives              strategy: DerivativeEstimator (SavitzkyGolay, CentralDifference)
│   ├── gravity                  strategy: GravityModel (NoGravity, ElevatorGravity, ArmGravity)
│   ├── fit                      sample_preparation → feedforward_fitter (least squares)
│   ├── motors                   DcMotor catalog, MotorDrive, plant_estimation (kA → inertia)
│   └── tracking                 step_detection → step_analysis → step_summary → regression_detection
│       └── differences          strategy: DifferenceRule (LinearDifference, WrappedAngleDifference)
├── source                pure text patching of Java
│   ├── source_patcher           strategy: ConstantDeclarationPatcher, BuilderCallPatcher
│   ├── patch_planning           a name is patched only when it matches exactly one literal
│   └── java_literals, unified_diff, tuned_value_naming
└── cli                   argparse and printing
    ├── command                  strategy: one Command per subcommand (fit, track, saveback)
    └── table_renderer           strategy: PlainTableRenderer, MarkdownTableRenderer
```

Rules: one class or dataclass per file; small functions; named constants; no `#` comments, only
docstrings for constraints that are not obvious; tests in `tools/tests` (unittest style, run with
pytest or `python3 -m unittest discover -s tests -t .`).
