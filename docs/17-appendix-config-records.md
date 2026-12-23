# 17. Appendix A: config records

Every config record, every field, its unit. Paths are relative to
`starforge-lib/src/main/java/org/team11785/starforge/`. Units come from each record's Javadoc.

## Shared records (`mechanism/config/`)

### `CanMotorIds`

| Field | Type | Unit / meaning |
| --- | --- | --- |
| `busName` | String | `"can_s0"` to `"can_s4"` for Systemcore's ports, or a CANivore name |
| `leaderId` | int | CAN id of the motor that runs the closed loop |
| `followerId` | int | CAN id of the follower, or `CanMotorIds.NO_FOLLOWER` (-1) |
| `followerOpposesLeader` | boolean | true when the follower spins against the leader |

Helper: `CanMotorIds.single(busName, leaderId)` for one motor.

### `Gearbox`

| Field | Type | Unit / meaning |
| --- | --- | --- |
| `motor` | `DCMotor` | model of **one** motor, e.g. `DCMotor.getKrakenX60Foc(1)` |
| `motorCount` | int | motors driving the output together |
| `reduction` | double | motor rotations per output rotation (> 1 is a reduction) |

### `CurrentLimits`

| Field | Unit |
| --- | --- |
| `statorAmpsPerMotor` | A, motor (torque) current; also the torque-current peak |
| `supplyAmpsPerMotor` | A, battery current |
| `supplyLowerAmpsPerMotor` | A, the supply limit after `supplyLowerTimeSeconds` of limiting |
| `supplyLowerTimeSeconds` | s, 0 for no lower limit |

`new CurrentLimits(stator, supply)` has no lower limit. 6328's elevator uses
`new CurrentLimits(stator, 80, 40, 1.5)`: 80 A, dropping to 40 A once it has been limiting for 1.5 s.
The sim models it (`SupplyCurrentClamp`, test `SupplyCurrentClampTest`).

### `MotorGroupConfig`

| Field | Type | Meaning |
| --- | --- | --- |
| `ids` | `CanMotorIds` | where the motors are |
| `gearbox` | `Gearbox` | what drives the output |
| `leaderInverted` | boolean | true sets `Clockwise_Positive` |
| `brakeWhenIdle` | boolean | true sets Brake, false Coast |
| `currentLimits` | `CurrentLimits` | per motor |
| `output` | `ControlOutput` | `VOLTAGE` (default with the 5-argument constructor) or `TORQUE_CURRENT_FOC` |

`TORQUE_CURRENT_FOC` runs the closed loop in amps (Motion Magic and velocity requests
`...TorqueCurrentFOC`). It needs Phoenix Pro; without a license the Talon will not drive. Gains
are then amps per unit, not volts: build kG and kA with `ModelFeedforward.inTorqueCurrent`. The sim
turns the requested amps into the volts that make that current flow (`TorqueCurrentControl`).

### `MechanismGains`

| Field | Unit (elevator / rotary) |
| --- | --- |
| `kP` | V/m or V/rad (velocity control: V per m/s or rad/s) |
| `kD` | V per m/s or rad/s of velocity error |
| `kS` | V |
| `kG` | V (at horizontal for an arm) |
| `kV` | V per m/s or rad/s |
| `kA` | V per m/s² or rad/s² |

### `MotionConstraints`

| Field | Unit |
| --- | --- |
| `cruiseVelocity` | units/s (cap only, for Expo) |
| `acceleration` | units/s² |
| `jerk` | units/s³, 0 for none (sim ignores it) |
| `shape` | `ProfileShape.TRAPEZOID` or `EXPONENTIAL` |

### `SoftLimits`

| Field | Unit |
| --- | --- |
| `minimum` | mechanism units |
| `maximum` | mechanism units |

`SoftLimits.UNLIMITED` is ±infinity; the Talon soft limits are only enabled when both are finite.

### `MechanismUnits`

| Field | Meaning |
| --- | --- |
| `sensorToMechanismRatio` | rotor rotations per motor-controller mechanism rotation |
| `unitsPerMechanismRotation` | 1 m (linear) or 2π rad (rotary) |

Built with `MechanismUnits.linear(gearbox, drumRadiusMeters)` or `MechanismUnits.rotary(gearbox)`.

## Mechanism configs

### `ElevatorConfig` (`mechanism/elevator/`)

| Field | Unit / meaning |
| --- | --- |
| `name` | log prefix, e.g. `"Elevator"` |
| `motors` | `MotorGroupConfig` |
| `drumRadiusMeters` | m, spool or sprocket radius |
| `movingMassKg` | kg, everything the motors lift |
| `mastAngleRadians` | rad from horizontal (π/2 is vertical) |
| `travel` | `SoftLimits` in m; the minimum is also the boot height |
| `toleranceMeters` | m, how close counts as at the goal |
| `gains` | `MechanismGains` per meter |
| `motion` | `MotionConstraints` in m |
| `stages` | `ElevatorStages`; the 9-argument constructor makes one stage from `movingMassKg` and `gains` |
| `hardwareLimits` | `HardwareLimits`; the shorter constructors use `HardwareLimits.NONE`; or `withHardwareLimits(...)` |

`ElevatorStages.of(stage...)` takes 1 to 3 `ElevatorStage(startsAtMeters, movingMassKg, kS, kG,
kA)`, lowest first, the first starting at the bottom. Each stage becomes a Talon slot; the
elevator switches slot at `startsAtMeters` (6328: 0.57 m and 1.18 m). kP, kD and kV come from
`gains`. The sim uses each stage's mass.

### `PivotConfig` (`mechanism/pivot/`)

| Field | Unit / meaning |
| --- | --- |
| `name` | log prefix |
| `motors` | `MotorGroupConfig` |
| `momentOfInertiaKgMetersSquared` | kg·m² about the pivot axis |
| `massKg` | kg, for the gravity load |
| `centerOfMassRadiusMeters` | m from the axis to the center of mass |
| `travel` | `SoftLimits` in rad |
| `startingAngleRadians` | rad, where the arm rests at boot (its hard stop) |
| `toleranceRadians` | rad |
| `gains` | `MechanismGains` per radian |
| `motion` | `MotionConstraints` in rad |
| `encoder` | `PivotEncoder`; the 10-argument constructor uses `PivotEncoder.rotor()` |
| `hardwareLimits` | `HardwareLimits`; the shorter constructors use `HardwareLimits.NONE`; or `withHardwareLimits(...)` |

### `PivotEncoder` (`mechanism/pivot/`)

| Field | Unit / meaning |
| --- | --- |
| `type` | `ROTOR`, `FUSED_CANCODER` (Phoenix Pro), `REMOTE_CANCODER`, `EXTERNAL_ABSOLUTE` (rotor sensor seeded by a Systemcore encoder, [page 22](22-add-a-sensor.md)) or `SPARK_ABSOLUTE` (through-bore on a Spark's data port, [page 27](27-use-rev-motors.md)) |
| `canId` | the CANcoder, on the pivot motor's bus |
| `magnetOffsetRotations` | added to the raw reading; set so the arm reads 0 horizontal |
| `clockwisePositive` | CANcoder direction, facing its LED |
| `sensorToMechanismRatio` | CANcoder rotations per arm rotation (1 on the arm shaft) |

Build with `PivotEncoder.rotor()`, `fusedCANcoder(id, offset, clockwisePositive)` or
`remoteCANcoder(...)`, `externalAbsolute()` or `sparkAbsolute(offsetRotations, inverted)` (Spark IOs only; `clockwisePositive` holds `inverted`). With a CANcoder the arm reads its true angle at boot, so it need not boot on
its hard stop; `startingAngleRadians` is then only used by the rotor sensor.

### `RollerConfig` (`mechanism/roller/`)

| Field | Unit / meaning |
| --- | --- |
| `name` | log prefix, e.g. `"Intake"` |
| `motors` | `MotorGroupConfig` |
| `momentOfInertiaKgMetersSquared` | kg·m² of the rollers, at the output |
| `gains` | `MechanismGains` per rad/s (kP, kS, kV used) |

### `CANrangeConfig` (`mechanism/roller/io/`)

| Field | Unit / meaning |
| --- | --- |
| `busName` | CAN bus |
| `canId` | the CANrange |
| `proximityThresholdMeters` | m, a piece is seen closer than this |
| `proximityHysteresisMeters` | m |

Used by `PieceSensorIOCANrange`. `PieceSensorIODigital(channel, trippedWhenLow)` reads a DIO beam
break. A LaserCAN has no class (its vendordep is not a Starforge dependency); implement
`PieceSensorIO` in the robot (see its Javadoc).

### `FlywheelConfig` (`mechanism/flywheel/`)

| Field | Unit / meaning |
| --- | --- |
| `name` | log prefix, e.g. `"Shooter"` |
| `motors` | `MotorGroupConfig` |
| `momentOfInertiaKgMetersSquared` | kg·m² of everything spinning, at the output |
| `toleranceRadiansPerSecond` | rad/s |
| `gains` | `MechanismGains` per rad/s (kP, kS, kV used) |

### `TurretConfig` (`mechanism/turret/`)

| Field | Unit / meaning |
| --- | --- |
| `name` | log prefix, e.g. `"Turret"` |
| `motors` | `MotorGroupConfig` |
| `momentOfInertiaKgMetersSquared` | kg·m² about the turret axis |
| `cableWrap` | `SoftLimits`, rad; may span more than 2π (±270°) |
| `startingAngleRadians` | rad at boot; the rotor sensor is seeded with it |
| `toleranceRadians` | rad, at goal |
| `trackingWindowRadians` | rad; closer goals are tracked with a velocity feedforward, farther ones use Motion Magic |
| `mountYawRadians` | rad, which way turret 0 points on the robot (0 front, π back) |
| `gains` | `MechanismGains` per rad (kG unused) |
| `motion` | `MotionConstraints`, rad/s and rad/s² |

### `HardwareLimits` and `LimitSwitchSource` (`mechanism/config/`)

`HardwareLimits(forward, reverse)`; `HardwareLimits.NONE`; `HardwareLimits.reverseHome(normallyClosed, position)`; `HardwareLimits.reverseHomeOnSpark(normallyClosed, position)`.

| `LimitSwitchSource` field | Unit / meaning |
| --- | --- |
| `type` | `LimitSwitchSourceType`: `DISABLED`, `TALON_PIN`, `REMOTE_CANDI_S1`, `REMOTE_CANDI_S2`, `REMOTE_CANCODER`, `REMOTE_CANRANGE`, `SPARK_DATA_PORT` (Spark IOs only; the Talon IOs refuse it, the Spark IOs refuse the others) |
| `remoteSensorId` | CAN id of the remote source; unused for the pin |
| `normallyClosed` | true for a normally-closed switch (recommended) |
| `autosetPosition` | whether the Talon sets its position when the switch closes |
| `autosetValue` | m or rad, the position at the switch |

Build with `LimitSwitchSource.talonPin(nc)`, `remote(type, id, nc)` or `sparkDataPort(nc)`, then `.withAutoset(value)`. On a Spark, auto-set uses REVLib's stop-and-set-position behaviour.

## Sensor records (`sensor/`, `mechanism/seed/`, `mechanism/homing/`, `mechanism/roller/io/`)

| Record | Fields (unit) |
| --- | --- |
| `DistanceRange` | `minimumMeters`, `maximumMeters` |
| `AnalogUltrasonicConfig` | `channel`, `metersPerVolt` (MaxBotix about 2.6), `offsetMeters`, `range` |
| `CANrangeDistanceConfig` | `busName`, `canId`, `range` |
| `SimDistanceSettings` | `noiseMeters` (std dev), `dropoutProbability` (0-1 per loop), `range`, `seed`; `ideal(range)` |
| `AbsoluteEncoderConfig` | `channel` (DIO, analog or CAN id), `offsetRotations` (raw reading at mechanism 0), `sensorToMechanismRatio` (sensor rotations per mechanism rotation), `inverted`, `wrap` (`WrapFromLowest(lowestRadians)` or `NoWrap`) |
| `CANcoderEncoderConfig` | `busName`, `encoder` (`AbsoluteEncoderConfig` with the CAN id as channel) |
| `QuadratureEncoderConfig` | `channelA`, `channelB`, `cyclesPerRevolution` (2048 Through Bore), `mechanismUnitsPerSensorRotation`, `inverted` |
| `SimEncoderSettings` | `noise` (mechanism units), `countsPerRevolution` (0 for none), `bootOffset` (mechanism units), `seed`; `IDEAL` |
| `LimitSwitchConfig` | `channel`, `normallyClosed`, `debounceLoops` |
| `SimSwitchPlacement` | `triggerPosition`, `hysteresis`, `side` (`BELOW` or `ABOVE`) |
| `ExternalPositionSeedSettings` | `stillSpeed` (m/s or rad/s), `stillLoops`, `reseedThreshold`, `skipAlertThreshold` (m or rad) |
| `LimitSwitchHomingSettings` | `volts`, `switchPosition` (m or rad) |
| `DistancePieceSettings` | `thresholdMeters`, `hysteresisMeters`, `debounceLoops` |

## Visualization records

### `ElevatorVisualization`

| Field | Meaning |
| --- | --- |
| `mastOrigin` | `Translation3d`, robot-relative origin of the stages |
| `carriageOffsetMeters` | how far along the mast the carriage origin sits above the stages' |
| `stages` | `StageKinematics`: `CascadeStages(stageCount)` or `ContinuousStages(StagePickup...)` |

`StagePickup(offsetMeters, restingTravelMeters)`: a continuous-rigged stage rides at the driving
part's travel plus `offsetMeters`, never below `restingTravelMeters`.

### `PivotVisualization`

| Field | Meaning |
| --- | --- |
| `axisFromMount` | `Transform3d`, the pivot axis relative to the mount pose |
| `axis` | `ComponentAxis.PITCH` (most arms), `ROLL` (a climber turning about x) or `YAW` |
| `anglePerRadian` | +1 or -1: how the arm angle turns the component |
| `angleOffsetRadians` | added to the component's angle |

The 3-argument constructor keeps the old pitch behaviour. 6328's climber is
`new PivotVisualization(Transform3d.ZERO, ComponentAxis.ROLL, 1, Math.toRadians(-35))`.

### `ComponentPoseLayout` (`mechanism/visualization/`)

`new ComponentPoseLayout(source...)` takes one `ComponentPoseSource` per AdvantageScope model
component, **in the order of the robot's `config.json`**. Sources: `MountComponent(mount)` (a
pivot, or an elevator's carriage), `ElevatorStageComponent(poses, index)`, `FixedComponent(pose)`.
`ComponentPoseLogger(key, layout)` logs the array each loop.

## Robot-wide records

### `PhoenixSettings` (`hardware/phoenix/`)

| Field | Unit / meaning |
| --- | --- |
| `useFoc` | boolean, FOC on every request (Phoenix Pro) |
| `controlSignalHz` | Hz for position, velocity, voltage |
| `healthSignalHz` | Hz for current and temperature |

`PhoenixContext(settings, signals)` bundles it with the robot's `PhoenixSignals`.

### `SparkSettings` (`hardware/rev/`)

| Field | Unit / meaning |
| --- | --- |
| `nominalVolts` | V, voltage compensation; also divides kP and kD into duty cycle |
| `signals` | `SparkSignalPeriods` |
| `loopPeriodSeconds` | s, the step of a Systemcore-side Expo profile |

`SparkSettings.defaults()`: 12 V, `SparkSignalPeriods.REVLIB_DEFAULTS`, 0.02 s.

### `SparkSignalPeriods` (`hardware/rev/`)

| Field | Unit / meaning |
| --- | --- |
| `outputPeriodMs` | ms, status 0: applied output, bus voltage, current, temperature, limit switches |
| `encoderPeriodMs` | ms, status 2 and 5: motor and absolute encoder |
| `faultPeriodMs` | ms, status 1: faults and warnings |

`REVLIB_DEFAULTS` is 10 / 20 / 250. `atOdometryRate(hz)` shortens the encoder period for swerve.

### `SparkHardware` (`hardware/rev/`)

`SparkHardware(controller, motor)`: `SparkControllerType` (`SPARK_MAX`, `SPARK_FLEX`) and
`SparkMotorType` (`NEO`, `NEO_VORTEX`, `NEO_550`). Shortcuts `sparkMaxNeo()`, `sparkMaxNeo550()`,
`sparkFlexVortex()`.

### `SimEnvironment` (`mechanism/sim/`)

| Field | Meaning |
| --- | --- |
| `battery` | `BatteryVoltage`: `NominalBattery` (12 V), `RobotControllerBattery`, or `DrivetrainBattery` (shared with the simulated drive) |
| `stepping` | `SimStepping(loopPeriodSeconds, stepsPerLoop)`; `talonRate()` is 0.02 s / 20 |

### `SimPlantOptions` (`mechanism/sim/`)

| Field | Meaning |
| --- | --- |
| `friction` | `SimFriction(coulombVolts, viscousVoltsPerUnitPerSecond)`; `SimFriction.NONE` |
| `mismatch` | `PlantMismatch(inertiaScale, kVScale)`: the plant is this much heavier / faster than the gains assume; `PlantMismatch.NONE` |
| `bootPositionOffset` | mechanism units: where the mechanism really boots minus the configured boot position |
| `limitSwitches` | `SimLimitSwitchOptions(reverseTriggerOffset, forwardTriggerOffset, hysteresis)`: where the config's hardware limit switches physically close, relative to their auto-set value (or end of travel); default `AT_CONFIGURED_POSITIONS` (0, 0, 0.005) |

`SimPlantOptions.IDEAL` is the default of every 2-argument IO sim constructor and keeps the old
deterministic plant. Every option is deterministic. Build with
`SimPlantOptions.withFriction(...)`, then `.withMismatch(...)` and `.withBootPositionOffset(...)`.

### `HomingSettings` (`mechanism/homing/`)

| Field | Unit / meaning |
| --- | --- |
| `volts` | V, slow drive toward the stop (negative for a bottom stop) |
| `stallAmps` | A per motor, stator current that counts as pushing the stop |
| `stallSpeed` | m/s or rad/s, speed below which it counts as stopped |
| `stallLoops` | loops in a row both must hold |
| `stopPosition` | m or rad, what the encoder is set to at the stop |

### `TransitionTiming` (`superstructure/`)

| Field | Unit / meaning |
| --- | --- |
| `settleSeconds` | s every joint of a step must stay at its goal before the next step (debounce) |
| `timeoutSeconds` | s one edge may take; then the superstructure holds and raises an alert |

### `MechanismHoming` (`superstructure/`)

`MechanismHoming(name, HomingTarget, HomingSettings, timeoutSeconds, OnHomingTimeout)`: one
mechanism the superstructure homes on the first enable. `OnHomingTimeout.TRUST_BOOT_POSITION`
counts a timed-out mechanism as homed; `STAY_UNHOMED` blocks transitions until a re-home.
`HomeToHardStop(mechanism, settings, timeoutSeconds)` takes the same timeout outside a
superstructure.

### `ZoneRange` (`superstructure/constraint/`)

| Field | Unit / meaning |
| --- | --- |
| `minimum` | the joint's units, lower edge of a `KeepOutZone` or `KeepOutWhileMoving` box (touching is allowed) |
| `maximum` | the joint's units, upper edge |

### `MechanismTuning` (`mechanism/tunable/`)

`MechanismTuning(TunableGains, TunableMotion)`. `MechanismTuning.fixed(gains, motion)` never
changes; `MechanismTuning.live(name, gains, motion, numbers)` reads `/Tuning/<name>/kP` and the
rest from NetworkTables through `LoggedTunableNumbers` (AdvantageKit `LoggedTunableNumber`, so
replay reads the logged values).

### `StepTestCriteria` (`mechanism/steptest/`)

| Field | Unit / meaning |
| --- | --- |
| `startValue` | mechanism units, held first |
| `stepValue` | mechanism units, the commanded step |
| `tolerance` | mechanism units |
| `maxSettleSeconds` | s, pass limit |
| `maxOvershoot` | mechanism units, pass limit |
| `holdSeconds` | s holding the start value |
| `measureSeconds` | s measuring after the step |

### `VoltageTestSettings` (`mechanism/voltagetest/`)

| Field | Unit / meaning |
| --- | --- |
| `rampVoltsPerSecond` | V/s, slow enough to cross the travel in a few seconds |
| `stepVolts` | V, the jump that shows kA |
| `endMargin` | mechanism units, how far from each end passes start and stop |
| `brakingSeconds` | s, how long the mechanism carries on when told to stop |
| `maxPassSeconds` | s, the end of a pass that has no travel to run out of |

### Vision

`PoseObservation(timestampSeconds, pose, ambiguity, tagCount, averageTagDistanceMeters, type)`:
WPILib-time seconds, field `Pose3d` (origin at the field center, +X toward the blue wall), 0 to 1, count, m, `PoseObservationType`.
`MeasurementStdDevs(linearMeters, angularRadians)`; `toMatrix()` gives `[x, y, heading]`.

| Record (`vision/...`) | Fields |
| --- | --- |
| `CameraConfig` | `name` (NetworkTables / PhotonVision name, log key), `robotToCamera` (`Transform3d`, m and rad), `stdDevFactor` (×, 1 = normal), `extraLatencySeconds` (s, default 0) |
| `CameraSetup` | `config`, `io` (`VisionIO`), `pipeline` (`VisionPipeline`) |
| `TargetObservation` | `tx`, `ty` (`Rotation2d`, camera image angles) |
| `reject/RejectionLimits` | `maxSingleTagAmbiguity` (0.3), `maxHeightErrorMeters` (0.75), `fieldMarginMeters` (0), `maxAverageTagDistanceMeters` (6), `maxYawRateRadPerSec` (2π), `maxAgeSeconds` (0.5) |
| `trust/ObservationTrust` | `linearFactor`, `angularFactor` (×; ∞ ignores that part) |
| `sim/SimCameraSpec` | `horizontalFovRadians`, `verticalFovRadians`, `maxDistanceMeters`, `noiseAtOneMeterMeters`, `headingNoiseAtOneMeterRadians`, `singleTagAmbiguity`, `latencySeconds`; `limelightLike()` |

### Align (`swerve/align/`)

| Record | Fields |
| --- | --- |
| `AlignConstraints` | `maxLinearVelocityMetersPerSec`, `maxLinearAccelerationMetersPerSecSq`, `maxAngularVelocityRadPerSec`, `maxAngularAccelerationRadPerSecSq`; `slow()` 1 m/s, 1.5 m/s², π rad/s, 2π rad/s²; `fast()` 3.5, 4, 2π, 4π |
| `AlignGains` | `translationKp` (m/s per m, 3), `rotationKp` (rad/s per rad, 4), `feedforwardFadeStartMeters` (0.02), `feedforwardFadeEndMeters` (0.1) |
| `AlignTolerance` | `translationMeters` (0.02), `rotationRadians` (1.5°), `debounceSeconds` (0.1) |

### Aiming (`aiming/`, [page 28](28-aim-and-shoot.md))

| Record | Fields |
| --- | --- |
| `ShotSolution` | `distanceMeters`, `flywheelRadiansPerSecond`, `hoodRadians` (launch angle above the horizon), `timeOfFlightSeconds`; rows of `InterpolatedShotMap`, increasing distance |
| `ShotTarget` | `center` (`Translation2d`, flipped for the alliance by the robot), `radiusMeters` (how far off center still scores) |
| `VirtualTargetSettings` | `maxIterations` (10), `convergenceMeters` (0.001); `DEFAULT` |
| `LaunchGeometry` (`ballistic/`) | `exitHeightMeters`, `targetHeightMeters`, `exitSpeedPerFlywheelSpeed` (m/s per rad/s: wheel radius × fraction kept, about 0.5) |
| `DragModel` (`ballistic/`) | `dragCoefficient`, `crossSectionSquareMeters`, `massKg`, `airDensityKgPerCubicMeter`; `NONE`, `ball(diameter, mass, cd)` at 1.225 kg/m³ |
| `ReadyGateSettings` (`ready/`) | `flywheelToleranceRadiansPerSecond`, `hoodToleranceRadians`, `usableTargetFraction` (0-1), `minimumAimToleranceRadians`, `maxRobotSpeedMetersPerSec`, `maxRobotAccelerationMetersPerSecSquared`, `debounceSeconds` |

### Operator (`operator/`, [page 26](26-operator-input-and-apps.md))

| Record | Fields |
| --- | --- |
| `PieceType` | `id` (the name the app and the selection use), `rgbColor` (packed `0xRRGGBB`, `RgbColor`) |
| `OperatorTarget` | `id`, `column` (0 = blue drivers' left), `row` (0 = bottom), `group` (drawn together), `allowedPieces` (piece ids), `bluePose` (m, rad; blue origin), `stateName` (a `SuperstructureState` name) |
| `ScriptedSelection` (`operator/io/`) | `atSeconds` (s after the IO was built), `targetId`, `pieceType` |
| `ButtonBoxConfig` (`operator/buttonbox/`) | `port` (Driver Station joystick port), `targetButtons`, `pieceButtons`, `startPieceId` |
| `TargetButton`, `PieceButton` | `button` (1-based, as the Driver Station numbers them), `targetId` or `pieceId` |
| `OperatorStatusSources` (`operator/status/`) | `selection`, `filled`, `heldPiece`, `superstructure`, `aligned` (`AtGoal`), `match` (`MatchState`), `alerts` (`AlertCounts`, the logged ones) |

## Swerve records

Paths are under `swerve/`. `TunerSwerve` fills most of them from a Tuner X `TunerConstants`
([page 21](21-add-a-swerve-drive.md)).

### `SparkSwerveConstants` (`swerve/io/rev/`)

| Field | Unit / meaning |
| --- | --- |
| `drive`, `steer` | `SparkHardware` of the drive and steer motors |
| `driveGearRatio`, `steerGearRatio` | motor rotations per wheel / module rotation |
| `wheelRadiusMeters` | m |
| `driveCurrentAmps`, `steerCurrentAmps` | A, smart current limit |
| `driveGains` | `SparkDriveGains`, per wheel **radian** |
| `steerGains` | `SparkSteerGains(kpVoltsPerRadian, kdVoltSecondsPerRadian)` |
| `steerMotorInverted` | true for MAXSwerve |
| `steerEncoder` | `SteerEncoderType`: `SPARK_DATA_PORT` or `CANCODER` |
| `steerEncoderInverted` | true for MAXSwerve's through-bore |
| `canBusName` | the bus of the CANcoders (Sparks are always on the Systemcore bus) |
| `speedAt12VoltsMetersPerSec` | m/s, free speed for the drive limits |
| `driveFrictionVolts`, `steerFrictionVolts` | V, sim friction |

### `SparkDriveGains` (`swerve/io/rev/`)

`SparkDriveGains(kpVoltsPerRadPerSec, ksVolts, kvVoltsPerRadPerSec, kaVoltsPerRadPerSecSq)`, all per
wheel radian. Build from other units with `perWheelRotation(kp, ks, kv, ka)` or
`perMotorRotation(kp, ks, kv, ka, driveGearRatio)`.

### `SparkModuleConstants` (`swerve/io/rev/`)

| Field | Unit / meaning |
| --- | --- |
| `driveId`, `steerId` | Spark CAN ids |
| `cancoderId` | CANcoder id, or -1 for `dataPort(...)` |
| `driveInverted` | drive direction |
| `encoderOffsetRotations` | added to the absolute reading so the module reads 0 facing forward |
| `location` | `Translation2d`, m from the robot center |

Build with `SparkModuleConstants.dataPort(...)` or the full constructor for a CANcoder.

### `DriveConfig` (`swerve/`)

| Field | Unit / meaning |
| --- | --- |
| `moduleTranslations` | `Translation2d[]`, m from the robot center, in `ModuleCorner` order (FL, FR, BL, BR) |
| `wheelRadiusMeters` | m |
| `driveGearRatio` | motor rotations per wheel rotation |
| `slipCurrentAmps` | A, drive stator limit |
| `maxLinearSpeedMetersPerSec` | m/s at 12 V (`kSpeedAt12Volts`) |

Helpers: `driveBaseRadiusMeters()` (farthest module), `maxAngularSpeedRadPerSec()`.

### `NamedGyro` (`swerve/`)

| Field | Meaning |
| --- | --- |
| `io` | a `GyroIO` |
| `name` | logged as `Drive/Gyro/<name>`, e.g. `Pigeon2` |

### `SteerControlSpec` (`swerve/steer/`)

| Field | Unit / meaning |
| --- | --- |
| `gains` | `SteerGains`, Slot0 converted to per radian (`SteerGains.fromPhoenixPerRotation`) |
| `expoLimits` | `SteerExpoLimits`, the Motion Magic Expo kV and kA per radian |
| `configuredKvVoltsPerRotPerSec` | the Slot0 kV as configured, printed next to the motor model's |

### `ChassisPhysics` (`swerve/sim/`)

| Field | Unit / meaning |
| --- | --- |
| `massKilograms` | kg, with battery and bumpers |
| `bumperLengthMeters` | m, front to back, bumpers included |
| `bumperWidthMeters` | m, left to right |
| `wheelCoefficientOfFriction` | tread grip on carpet; past it the wheels slip |
| `steerInertiaKgMetersSquared` | kg·m² per module; maple-sim needs ≥ 0.005, or the steering angle turns NaN |

### `SwerveModuleSimSpec` (`swerve/sim/`)

| Field | Unit / meaning |
| --- | --- |
| `driveMotor`, `steerMotor` | one `DCMotor` each, e.g. `DCMotor.getKrakenX60(1)` |
| `driveGearRatio`, `steerGearRatio` | motor rotations per wheel / module rotation |
| `driveFrictionVolts` | V; also the sim drive loop's kS (Tuner X default 0.2) |
| `steerFrictionVolts` | V |
| `wheelRadiusMeters` | m |
| `driveCurrentLimitAmps` | A of stator current, usually the slip current |
| `driveSupplyLimitAmps` | A one drive motor may draw from the battery; `NO_SUPPLY_LIMIT` for a Spark |
| `steerCurrentLimitAmps` | A, the steer stator limit |

### `SimBattery` (`simulation/arena/`)

| Field | Unit / meaning |
| --- | --- |
| `restingVolts` | V with nothing running |
| `resistanceOhms` | V lost per amp, wiring included |

`FRESH` is 13.0 V and 0.018 Ω, `WORN` 12.3 V and 0.03 Ω *(inferred: typical values, not our batteries)*.

### `SimDriveGains` (`swerve/sim/`)

| Field | Unit / meaning |
| --- | --- |
| `kp` | V per rad/s of wheel speed error |
| `kd` | V·s per rad/s of wheel speed error |
| `kvVoltSecondsPerRotation` | V per wheel rot/s, as in Tuner X; `kvVoltSecondsPerRadian()` converts |
| `kaVoltSecondsSqPerRotation` | V per wheel rot/s²: the real robot's kA, so the sim follows no better than it does |

Build it with `SimDriveGains.fromMotorModel(model, kp, kd, ka)` or `TunerSwerve.simDriveGains(...)` so
kV matches the gear ratio ([page 25](25-align-and-vision.md#sim-drive-gains)).

### `WheelLimits` (`swerve/setpoint/`)

| Field | Unit / meaning |
| --- | --- |
| `gripMetersPerSecSq` | m/s², the hardest the carpet pushes; `forTread` computes μ · g · share |
| `topSpeedMetersPerSec` | m/s, where the motor has no push left |
| `motorTimeConstantSeconds` | s, drive kA / kV; `DriveMotorModel.timeConstantSeconds()` |

### `MapleDrivetrainSpec` (`swerve/sim/`)

| Field | Meaning |
| --- | --- |
| `drive` | `DriveConfig` |
| `module` | `SwerveModuleSimSpec` |
| `steer` | `SteerControlSpec` |
| `chassis` | `ChassisPhysics` |
| `measuredSteerKaVoltsPerRotPerSecSq` | steer kA from SysId, V per rot/s²; 0 or less keeps `chassis.steerInertiaKgMetersSquared()` |
| `gyro` | maple-sim gyro model, e.g. `COTS.ofPigeon2()` |

### `DriveMotorModel` (`swerve/sim/`)

Not a record, but filled the same way: `DriveMotorModel.forRobot(motor, gearRatio,
wheelRadiusMeters, robotMassKilograms, moduleCount, wheelInertiaKgMetersSquared)`, or
`TunerSwerve.driveMotorModel(motor, robotMassKilograms, wheelInertiaKgMetersSquared)`. Gives
`expectedKvVoltsPerRotPerSec()`, `expectedKaVoltsPerRotPerSecSq()` (per wheel rotation) and
`reflectedInertiaKgMetersSquared()` = wheel inertia + mass/modules · r².

### `PathPlannerSettings` (`swerve/pathplanner/`)

| Field | Unit / meaning |
| --- | --- |
| `robotMassKilograms` | kg |
| `momentOfInertiaKgMetersSquared` | kg·m² about the vertical axis |
| `wheelCoefficientOfFriction` | tread grip |
| `driveMotor` | one drive motor before the gearbox, e.g. `DCMotor.getKrakenX60Foc(1)` |
| `translationKp` | m/s per m of path error |
| `rotationKp` | rad/s per rad of heading error |

## Feedback records

### `LedSegment` (`feedback/led/`)

| Field | Unit / meaning |
| --- | --- |
| `name` | log name: keys go under `LEDs/<name>/` |
| `firstIndex` | index of the segment's first LED on the strip (0-based) |
| `length` | LEDs in the segment; segments must not overlap or leave the strip (`SegmentLayoutCheck`) |

### `LedState` (`feedback/led/`)

| Field | Unit / meaning |
| --- | --- |
| `name` | logged as `LEDs/<segment>/State` |
| `priority` | higher wins; defaults in `LedPriority` (0 idle to 90 brownout) |
| `pattern` | an `LedPattern`: solid, blink, breathe, chase, progress bar or a WPILib `LEDPattern` |

### `CandleConfig` (`feedback/led/io/`)

| Field | Unit / meaning |
| --- | --- |
| `canId` | CAN id of the CANdle |
| `canBus` | Phoenix 6 `CANBus` |
| `stripType` | `StripTypeValue`, for example `GRB` (most WS2812 strips) |
| `brightnessScalar` | 0 to 1, applied by the CANdle |
| `firstStripLed` | CANdle index of strip LED 0: 8 for an external strip (`ONBOARD_LED_COUNT`) |

### `RobotStatusInputs` (`feedback/led/status/`)

| Field | Unit / meaning |
| --- | --- |
| `alerts` | `AlertCounts`: `AdvantageKitStatusInputs.alerts(source)` wrapping `NetworkTablesAlertCounts` or `RegisteredAlertCounts`, so replay sees the logged counts |
| `battery` | `BatteryMonitor`: `AdvantageKitStatusInputs.battery()`, the Systemcore battery logged as inputs |
| `match` | `MatchState`: `DriverStationMatchState` |
| `endgame` | `EndgameCountdown(match, endgameSeconds)`; default 20 s |
| `lowRestingVolts` | V; low battery below this while disabled for `BatteryStatus.LOW_CONFIRM_LOOPS` (10) loops in a row (default 12.3) |

### `RumbleState` (`feedback/rumble/`)

| Field | Unit / meaning |
| --- | --- |
| `name` | logged as `Rumble/<controller>/State` |
| `priority` | higher wins |
| `pattern` | `SteadyRumble(strength)` or `PulseRumble(strength, onSeconds, offSeconds, pulseCount)`; strength 0 to 1 |

## Simulation records

### `IntakeZoneSpec` (`simulation/gamepiece/`)

| Field | Unit / meaning |
| --- | --- |
| `pieceType` | maple-sim game-piece type, e.g. `"Coral"` |
| `side` | maple-sim `IntakeSide`: `FRONT`, `BACK`, `LEFT`, `RIGHT` |
| `widthMeters` | m along the bumper |
| `reachMeters` | m past the bumper; a few cm for in-frame intakes |
| `capacity` | pieces the zone holds before handing them on |

### `WallSegment` (`simulation/arena/`)

| Field | Unit / meaning |
| --- | --- |
| `start` | `Translation2d`, m, blue-origin field coordinates |
| `end` | `Translation2d`, m; `new WallSegment(startX, startY, endX, endY)` builds both |

### `FieldPerimeter` (`simulation/arena/`)

| Field | Unit / meaning |
| --- | --- |
| `walls` | `List<WallSegment>`, copied and unmodifiable; `outerWalls(layout)` and `rectangle(length, width)` give the four outer walls, centered on the origin, blue wall at +x |

### `ProjectileStart` (`simulation/gamepiece/`)

| Field | Unit / meaning |
| --- | --- |
| `fieldPosition` | m, where the piece leaves the robot |
| `horizontalVelocityMetersPerSec` | m/s, the robot's motion and spin included |
| `heightMeters` | m |
| `verticalSpeedMetersPerSec` | m/s |
| `orientation` | `Rotation3d`, only for drawing the piece in flight |
