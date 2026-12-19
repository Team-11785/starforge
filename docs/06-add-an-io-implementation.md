# 6. Add an IO implementation

Starforge mechanisms have Talon FX and REV Spark hardware IOs ([page 27](27-use-rev-motors.md)).
This page shows how to add another one, using a SparkMax elevator as the example. The finished
version of that example is `mechanism/elevator/io/ElevatorIOSpark.java`, with its plumbing in
`hardware/rev/`; compare your class with it.

## What an IO must do

Take `ElevatorIO` (`mechanism/elevator/io/ElevatorIO.java`):

| Method | Must |
| --- | --- |
| `updateInputs(ElevatorIOInputs inputs)` | Fill every field in mechanism units (meters, m/s, volts, amps, °C). No allocation |
| `runVoltage(double volts)` | Apply open-loop volts |
| `runToHeight(double heightMeters)` | Start a profiled move. The subsystem already clamped the height to the soft limits |
| `stop()` | Neutral output |
| `resetHeight(double heightMeters)` | Set the encoder so the current position reads `heightMeters` |

All methods have empty defaults, which is what replay (`ElevatorIONone`) uses.

## Rules for the new class

- **Put it next to the others:** `mechanism/elevator/io/ElevatorIOSparkMax.java`.
- **Take the config record and a context record in the constructor.** Talon IOs take
  `(ElevatorConfig, PhoenixContext)`. Make a `RevContext` record (one file) for what every REV IO
  shares, instead of static state.
- **Convert units with `MechanismUnits`.** `MechanismUnits.linear(gearbox, drumRadius)` gives the
  rotor-to-meter ratio (`mechanism/config/MechanismUnits.java:16`). Gains in `MechanismGains` are
  per meter or per radian; convert them once in the constructor.
- **Build request and config objects once.** `updateInputs` and the `run...` methods run every loop.
- **Keep vendor code out of `mechanism/config`.** The config records hold nothing Phoenix-specific,
  so a SparkMax IO can use them unchanged.
- **Shared vendor plumbing goes in `hardware/<vendor>/`**, like `hardware/phoenix/`.

## Dependency

Add the vendor library to `starforge-lib/build.gradle` as `compileOnly` (the robot supplies it
through its vendordep), with its version in `gradle.properties`, and add it to `requires` in
`vendordeps/Starforge.json` only if every robot must install it. REVLib is done this way
(`revlibVersion`, decision D22) and is not in `requires`.

!!! warning "Same units, same behaviour"
    The subsystem and the sim assume the IO behaves like the Talon: profiled moves, gains in
    mechanism units, soft limits enforced on the controller. A SparkMax has its own profile mode
    (MAXMotion, trapezoid only in REVLib 2026); where a controller lacks a feature, document the
    difference in the class Javadoc and on the vendor's Book page, as
    [page 27](27-use-rev-motors.md#ctre-and-rev-side-by-side) does.

## Skeleton

The vendor calls are left out on purpose: check them against the REVLib docs for the version the
robot uses.

```java
package org.team11785.starforge.mechanism.elevator.io;

/** SparkMax elevator: heights in meters, converted with the same MechanismUnits as the Talon IO. */
public class ElevatorIOSparkMax implements ElevatorIO {
  private final MechanismUnits units;

  public ElevatorIOSparkMax(ElevatorConfig config, RevContext rev) {
    units = MechanismUnits.linear(config.motors().gearbox(), config.drumRadiusMeters());
    configureController(config);
    resetHeight(config.travel().minimum());
  }

  @Override
  public void updateInputs(ElevatorIOInputs inputs) {
    inputs.connected = leaderConnected();
    inputs.positionMeters = units.toUnits(encoderRotations() / units.sensorToMechanismRatio());
    inputs.appliedVolts = appliedVolts();
  }

  @Override
  public void runToHeight(double heightMeters) {
    startProfiledMove(units.toMechanismRotations(heightMeters));
  }
}
```

## Test it

The hardware IO cannot run in JUnit. Test the pure parts (unit conversions, config building) like
`MechanismUnitsTest`, and keep the class thin. See [page 7](07-write-a-test.md).

## Wire it

The robot picks it like any other IO ([page 3](03-add-a-mechanism.md), step 3):

```java
case REAL -> new ElevatorIOSparkMax(ElevatorConstants.CONFIG, rev);
```
