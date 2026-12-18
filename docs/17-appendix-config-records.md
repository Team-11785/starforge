# 17. Appendix A: config records

Every config record, every field, its unit. Paths are relative to
`starforge-lib/src/main/java/org/team11785/starforge/`. Units come from each record's Javadoc.

## Shared records (`mechanism/config/`)

### `CanMotorIds`

| Field | Type | Unit / meaning |
| --- | --- | --- |
| `busName` | String | `"rio"` for the roboRIO bus, or a CANivore name |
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
| `statorAmpsPerMotor` | A, motor (torque) current |
| `supplyAmpsPerMotor` | A, battery current |

### `MotorGroupConfig`

| Field | Type | Meaning |
| --- | --- | --- |
| `ids` | `CanMotorIds` | where the motors are |
| `gearbox` | `Gearbox` | what drives the output |
| `leaderInverted` | boolean | true sets `Clockwise_Positive` |
| `brakeWhenIdle` | boolean | true sets Brake, false Coast |
| `currentLimits` | `CurrentLimits` | per motor |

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

### `RollerConfig` (`mechanism/roller/`)

| Field | Unit / meaning |
| --- | --- |
| `name` | log prefix, e.g. `"Intake"` |
| `motors` | `MotorGroupConfig` |
| `momentOfInertiaKgMetersSquared` | kg·m² of the rollers, at the output |
| `gains` | `MechanismGains` per rad/s (kP, kS, kV used) |

### `FlywheelConfig` (`mechanism/flywheel/`)

| Field | Unit / meaning |
| --- | --- |
| `name` | log prefix, e.g. `"Shooter"` |
| `motors` | `MotorGroupConfig` |
| `momentOfInertiaKgMetersSquared` | kg·m² of everything spinning, at the output |
| `toleranceRadiansPerSecond` | rad/s |
| `gains` | `MechanismGains` per rad/s (kP, kS, kV used) |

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
| `pitchPerRadian` | +1 or -1: how the arm angle turns the component |
| `pitchOffsetRadians` | added to the component's pitch |

## Robot-wide records

### `PhoenixSettings` (`hardware/phoenix/`)

| Field | Unit / meaning |
| --- | --- |
| `useFoc` | boolean, FOC on every request (Phoenix Pro) |
| `controlSignalHz` | Hz for position, velocity, voltage |
| `healthSignalHz` | Hz for current and temperature |

`PhoenixContext(settings, signals)` bundles it with the robot's `PhoenixSignals`.

### `SimEnvironment` (`mechanism/sim/`)

| Field | Meaning |
| --- | --- |
| `battery` | `BatteryVoltage`: `NominalBattery` (12 V) or `RobotControllerBattery` |
| `stepping` | `SimStepping(loopPeriodSeconds, stepsPerLoop)`; `talonRate()` is 0.02 s / 20 |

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

### Vision

`PoseObservation(timestampSeconds, pose, ambiguity, tagCount, averageTagDistanceMeters, type)`:
FPGA seconds, blue-alliance `Pose3d`, 0 to 1, count, m, `PoseObservationType`.
`MeasurementStdDevs(linearMeters, angularRadians)`; `toMatrix()` gives `[x, y, heading]`.

## Swerve records

Paths are under `swerve/`. `TunerSwerve` fills most of them from a Tuner X `TunerConstants`
([page 21](21-add-a-swerve-drive.md)).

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
| `driveCurrentLimitAmps` | A, usually the slip current |
| `steerCurrentLimitAmps` | A, the steer stator limit |

### `SimDriveGains` (`swerve/sim/`)

| Field | Unit / meaning |
| --- | --- |
| `kp` | V per rad/s of wheel speed error |
| `kd` | V·s per rad/s of wheel speed error |
| `kvVoltSecondsPerRotation` | V per wheel rot/s, as in Tuner X; `kvVoltSecondsPerRadian()` converts |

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

## Simulation records

### `IntakeZoneSpec` (`simulation/gamepiece/`)

| Field | Unit / meaning |
| --- | --- |
| `pieceType` | maple-sim game-piece type, e.g. `"Coral"` |
| `side` | maple-sim `IntakeSide`: `FRONT`, `BACK`, `LEFT`, `RIGHT` |
| `widthMeters` | m along the bumper |
| `reachMeters` | m past the bumper; a few cm for in-frame intakes |
| `capacity` | pieces the zone holds before handing them on |

### `ProjectileStart` (`simulation/gamepiece/`)

| Field | Unit / meaning |
| --- | --- |
| `fieldPosition` | m, where the piece leaves the robot |
| `horizontalVelocityMetersPerSec` | m/s, the robot's motion and spin included |
| `heightMeters` | m |
| `verticalSpeedMetersPerSec` | m/s |
| `orientation` | `Rotation3d`, only for drawing the piece in flight |
