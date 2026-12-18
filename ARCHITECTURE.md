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
├── heading              where the robot heading comes from
│   ├── HeadingSource            strategy interface
│   ├── EncoderHeading           wheel-only heading
│   ├── FallbackHeading          primary with jump-free fallback
│   └── T265Trust                when a T265 reading can be used
├── input
│   └── JoystickShaping          round deadband + squared response
├── tuning               characterization math (no hardware)
│   ├── StepResponseTracker, SteerStepResult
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
- WPILib and AdvantageKit are `compileOnly`; the robot supplies them.
- Tests use JUnit 5 and must not need WPILib native libraries.
