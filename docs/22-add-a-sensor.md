# 22. Add a sensor

How to plug a distance sensor, an encoder or a limit switch into a mechanism. Every sensor is an IO
strategy with Real, Sim and None implementations and `@AutoLog` inputs, so it is logged and replays
like a motor. Paths are relative to `starforge-lib/src/main/java/org/team11785/starforge/`.

## The pattern

Each roboRIO-side sensor is three objects: an IO (the hardware or the sim), its inputs (the
`...AutoLogged` class on the robot), and an `InputsLog` that logs them. A small wrapper
(`DistanceSensor`, `AbsoluteEncoder`, `RelativeEncoder`, `LimitSwitch`) holds the three. Add every
wrapper to one `SensorRefreshGroup` and call `refreshAll()` once at the top of `robotPeriodic`,
right after `PhoenixSignals.refreshAll()` (`sensor/SensorRefreshGroup.java:20`). Everything else
only reads the getters, so every command in a loop sees the same reading.

```java
SensorRefreshGroup sensors = new SensorRefreshGroup();
AbsoluteEncoderIOInputsAutoLogged wristEncoderInputs = new AbsoluteEncoderIOInputsAutoLogged();
AbsoluteEncoder wristEncoder =
    sensors.add(
        new AbsoluteEncoder(
            new AbsoluteEncoderIODutyCycle(
                new AbsoluteEncoderConfig(
                    WRIST_ENCODER_DIO, WRIST_OFFSET_ROTATIONS, 1.0, false,
                    new WrapFromLowest(Math.toRadians(-150.0)))),
            wristEncoderInputs,
            new AdvantageKitInputsLog("Wrist/ExternalEncoder", wristEncoderInputs)));

/* robotPeriodic */
phoenixSignals.refreshAll();
sensors.refreshAll();
CommandScheduler.getInstance().run();
```

In replay use the `...IONone` class: `processInputs` fills the inputs from the log.

## Supported sensors

| Sensor | Class | Status |
| --- | --- | --- |
| Analog ultrasonic (MaxBotix MB10xx/MB12xx) | `sensor/distance/DistanceSensorIOAnalogUltrasonic` | implemented; unplugged reads ~0 V and counts as disconnected |
| Ping ultrasonic on 2 DIOs (HC-SR04 style) | `sensor/distance/DistanceSensorIOPingUltrasonic` | implemented (WPILib `Ultrasonic`, automatic mode) |
| CANrange as a distance sensor | `sensor/distance/DistanceSensorIOCANrange` | implemented; valid when signals are fresh and health is not Bad |
| LaserCAN | `sensor/distance/DistanceSensorIOLaserCan` | stub: needs GrappleLib; Javadoc has the robot-side class |
| Playing With Fusion TOF | `sensor/distance/DistanceSensorIOPlayingWithFusionTof` | stub: needs the PlayingWithFusion vendordep |
| REV 2m distance sensor (I2C) | `sensor/distance/DistanceSensorIORev2m` | stub: needs REV's 2m sensor vendordep |
| Sim distance | `sensor/distance/DistanceSensorIOSim` | implemented: noise, dropouts, range, seeded |
| Duty-cycle absolute encoder (REV Through Bore, MA3, CTRE Mag PWM) | `sensor/encoder/AbsoluteEncoderIODutyCycle` | implemented; no pulses or frequency < 100 Hz is disconnected |
| Analog absolute encoder | `sensor/encoder/AbsoluteEncoderIOAnalog` | implemented; always reports connected |
| Potentiometer | `sensor/encoder/AbsoluteEncoderIOPotentiometer` | implemented; use `NoWrap` |
| CANcoder read on the roboRIO | `sensor/encoder/AbsoluteEncoderIOCANcoder` | implemented |
| Sim absolute encoder | `sensor/encoder/AbsoluteEncoderIOSim` | implemented: noise, counts per revolution, calibration error |
| Quadrature encoder on 2 DIOs | `sensor/encoder/RelativeEncoderIOQuadrature` | implemented (WPILib `Encoder`, 4x) |
| Sim quadrature encoder | `sensor/encoder/RelativeEncoderIOSim` | implemented |
| Limit switch or hall effect on a DIO | `sensor/limit/LimitSwitchIODigital` | implemented; normally open or closed, debounced in loops |
| Sim limit switch | `sensor/limit/LimitSwitchIOSim` | implemented: trigger position, hysteresis, cut wire |
| Switch on the Talon FX limit pin, CANdi, CANcoder or CANrange | `mechanism/config/HardwareLimits` | implemented; the Talon reads it |

Every class has a `...IONone` partner. None of the Real classes has been run on hardware yet
([page 16](16-open-questions.md)).

## Wiring examples

- **Duty-cycle encoder:** signal to a DIO's S pin, 5 V and ground to the same DIO. One DIO per
  encoder. Set `offsetRotations` to the raw reading (`<Name>/ExternalEncoder/RawRotations`) with the
  mechanism at 0.
- **Analog ultrasonic:** analog output (MaxBotix pin 3) to an analog input. A LV-MaxSonar gives
  Vcc/512 per inch, about 2.6 m/V at 5 V.
- **Ping ultrasonic:** trigger to one DIO, echo to another.
- **Limit switch:** between a DIO's S pin and ground (the roboRIO pulls it high). Normally closed is
  recommended (below).
- **Quadrature:** A and B to two DIOs, power from either.

## A Talon cannot run its loop on a roboRIO sensor

!!! warning "A Talon FX cannot close its 1 kHz loop on a roboRIO-wired sensor"
    A Talon FX closes its position loop at 1 kHz on a sensor it reads itself: its rotor, a CANcoder,
    a CANdi. A sensor wired to a roboRIO DIO or analog input is read once per 20 ms loop and reaches
    the Talon only as a new setpoint, 20 ms or more late. Do not try to make it the Talon's feedback.
    Use **seed and check** (the default) or, when nothing else works, **roboRIO-side control**.

### Seed and check (default)

The Talon keeps its own rotor sensor and Motion Magic. `ExternalPositionSeed` sets the Talon's
position from the external sensor the first loop the sensor is connected, and again whenever the
mechanism has been still for `stillLoops` loops and the two disagree by more than
`reseedThreshold`. A disagreement above `skipAlertThreshold` while moving means a belt or chain
skipped: it raises a WPILib error alert once (`mechanism/seed/ExternalPositionSeed.java:36`,
`:63`). A disconnected sensor never reseeds (`ExternalPositionSeedTest.disconnectedDutyCycleEncoderNeverReseeds`).

```java
PivotConfig wristConfig = /* ... */ PivotEncoder.externalAbsolute() /* as the encoder */;
ExternalPositionSeed wristSeed =
    ExternalPositionSeeds.pivot(
        "Wrist",
        wristEncoder,
        new ExternalPositionSeedSettings(0.05, 10, Math.toRadians(1.0), Math.toRadians(8.0)));
PivotArm wrist =
    new PivotArm(wristConfig, wristIO, carriage, wristVisualization,
        new DriverStationEnableState(), MechanismTuning.fixed(wristConfig.gains(), wristConfig.motion()),
        wristSeed);
```

`PivotArm` calls `seed.update(this)` right after its inputs are logged (`mechanism/pivot/PivotArm.java:96`;
`Elevator.java:93`). For an elevator, the source is a `LinearAbsolutePosition` (an absolute encoder
geared to under one turn of travel) or a `LimitSwitchPosition` (a roboRIO switch: the elevator is at
the switch while it is pressed). Keep `skipAlertThreshold` above top speed × 20 ms: the external
reading is one loop older than the Talon's.

### roboRIO-side control (option)

`PivotIORioControl` and `ElevatorIORioControl` wrap any pivot or elevator IO. A WPILib
`ProfiledPIDController` plus the same feedforward the Talon would use (`MechanismFeedforward` with
cosine gravity, or the staged elevator feedforward) runs on the roboRIO every loop and drives the
Talon in voltage mode (`mechanism/riocontrol/RioProfiledPositionControl.java:60`). It runs at the
loop rate, 50 Hz: Motion Magic's gains oscillate here (`RioControlTest` uses kP 8 instead of 40).
Use it only for a mechanism whose only trustworthy sensor is on the roboRIO. With the sensor
disconnected it stops instead of driving blind.

## Piece detection from distance

`DistancePieceSensor` is a `PieceSensorIO` built from any `DistanceSensor`: a piece is seen when the
distance drops below `thresholdMeters`, cleared only once it rises past threshold + hysteresis, and
either change must hold `debounceLoops` loops in a row. An invalid reading counts as no piece
(`mechanism/roller/io/PieceFromDistance.java:17`, `DistancePieceSensorTest`).

```java
DistanceSensorIOInputsAutoLogged intakeRangeInputs = new DistanceSensorIOInputsAutoLogged();
DistanceSensor intakeRange =
    sensors.add(new DistanceSensor(
        new DistanceSensorIOCANrange(new CANrangeDistanceConfig("rio", 40, new DistanceRange(0.0, 1.0)), phoenix),
        intakeRangeInputs,
        new AdvantageKitInputsLog("Intake/Range", intakeRangeInputs)));
RollerIO intakeIO =
    new RollerIOTalonFX(intakeConfig, phoenix,
        new DistancePieceSensor(intakeRange, new DistancePieceSettings(0.08, 0.02, 3)));
```

A piece sensor is read once per loop through `PieceSensorIO.updateInputs`; the older
`tripped()`/`connected()` pair is a deprecated adapter. In sim, `RollerIOSim` can read the
game-piece simulation directly: pass a `PieceHolder` (or a `SimDistancePieceSight` over any
`SimDistanceSource`) as its piece source (`PieceSensorSourceTest`). For noise and debounce in sim,
use a `DistanceSensorIOSim` over a `HeldPieceDistanceSource` inside a `DistancePieceSensor`.

## Limit switches

| | Talon hardware limit (`HardwareLimits`) | roboRIO DIO switch (`LimitSwitchIODigital`) |
| --- | --- | --- |
| Wiring | Talon FX limit pins (through a breakout), or a CANdi S1/S2, CANcoder or CANrange as a remote source | a DIO's S pin and ground |
| Who stops the motor | the Talon, in its own loop | `ElevatorIOSwitchGuard`/`PivotIOSwitchGuard` on the roboRIO |
| Speed | 1 kHz, no roboRIO involved | once per 20 ms loop, about 20 ms slower |
| Re-zeroing | auto-set: the Talon sets its position each time the switch closes | `LimitSwitchHoming` or a `LimitSwitchPosition` seed |
| Use it for | end-of-travel protection and zeroing an elevator or arm | switches the Talon cannot reach; homing |
| Logged as | `<Name>/ForwardLimit`, `<Name>/ReverseLimit` | the switch's own `Pressed`, `DioHigh` |

**Talon hardware limits.** Add `HardwareLimits` to the mechanism config
(`config.withHardwareLimits(HardwareLimits.reverseHome(true, travel.minimum()))`).
`TalonFXConfigFactory.fillHardwareLimits` writes Phoenix 6's `ForwardLimitSource/Type/Enable`,
`ForwardLimitAutosetPositionEnable/Value` and the reverse fields
(`hardware/phoenix/TalonFXConfigFactory.java:115`). The IOs read the Talon's
`Fault_ForwardHardLimit`/`Fault_ReverseHardLimit` signals in the shared refresh
(`hardware/phoenix/TalonFXMotorGroup.java:118`). In sim, `SimHardLimits` closes each switch from the
plant's true position (trigger and hysteresis in `SimPlantOptions.limitSwitches`), cuts output
toward it and auto-sets the encoder when it closes (`mechanism/sim/SimMotorDriver.java:130`;
`HardwareLimitSimTest.bottomSwitchReZeroesAfterBeltDrift`).

**DIO switches.** `LimitSwitchIODigital` reads the DIO, applies the normally-open or -closed wiring
and debounces in loops. `LimitSwitchGuard` blocks output toward a pressed switch; the guard IOs stop
a voltage or move heading into it each loop (`SwitchGuardTest`). `LimitSwitchHoming` drives slowly
toward the switch and zeroes there; run it with the `RunHoming` command
(`LimitSwitchHomingTest`). Expect the zero to land up to one loop of homing travel late.

!!! tip "Use normally-closed switches"
    The roboRIO and the Talon both pull the line high; a closed switch pulls it to ground. A
    normally-closed switch is closed until pressed, so a cut or unplugged wire reads **pressed**: the
    mechanism stops and the health check sees a switch that never opens. A normally-open switch with a
    cut wire reads released forever and the mechanism drives through the stop
    (`LimitSwitchTest.cutWireFailsSafeOnlyWhenNormallyClosed`).

## Health check

`tools/logcheck/check_health.py` reports the share of enabled time each `*/Connected` key was false
(a breach above 2%), the largest `ExternalEncoder/Disagreement*` per mechanism (a breach if
`SkipDetected` was ever true), and a Talon limit switch that never closed even though the mechanism
came within `--switch-margin` of that end. The ends come from the logged
`<Name>/TravelMinimum`/`TravelMaximum`, or `--travel NAME=MIN:MAX`
([page 5](05-use-the-tools.md), [appendix C](19-appendix-cli-flags.md)).
