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
