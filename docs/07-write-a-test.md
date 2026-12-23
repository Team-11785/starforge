# 7. Write a test

Every Starforge test runs on a laptop with no robot and no WPILib native libraries. Run them with:

```bash
JAVA_HOME=~/wpilib/2027/jdk ./gradlew test
cd tools && .venv/bin/python -m pytest -q tests
```

## Where tests go

| Code | Test |
| --- | --- |
| `starforge-lib/src/main/java/org/team11785/starforge/<pkg>/Foo.java` | `starforge-lib/src/test/java/org/team11785/starforge/<pkg>/FooTest.java` |
| `tools/starforge_tools/...` | `tools/tests/test_<topic>.py` (unittest style, run by pytest) |

Java tests use JUnit 5 (`org.junit.jupiter.api.Test`). Name each test method as a sentence:
`motionMagicReachesAndHoldsTheGoal`, `gravityPullsAnIdleElevatorDown`.

## Test a mechanism through its sim IO

The sim IO is the best way to test mechanism behaviour. Build it with `SimEnvironment.nominal()`
(12 V battery, 20 sub-steps per 20 ms loop, `mechanism/sim/SimEnvironment.java:6`) and call
`updateInputs` once per simulated loop. This is from `ElevatorIOSimTest`:

```java
class ElevatorIOSimTest {
  private static final double GOAL_METERS = 1.2;
  private static final double TOLERANCE_METERS = 0.01;
  private static final double STILL_METERS_PER_SECOND = 0.02;
  private static final int LOOPS_PER_SECOND = 50;
  private static final int MOVE_LOOPS = 2 * LOOPS_PER_SECOND;

  private final ElevatorConfig config = MantaLikeConfigs.elevator(ProfileShape.TRAPEZOID);
  private final ElevatorIOInputs inputs = new ElevatorIOInputs();

  @Test
  void motionMagicReachesAndHoldsTheGoal() {
    ElevatorIOSim io = new ElevatorIOSim(config, SimEnvironment.nominal());
    io.runToHeight(GOAL_METERS);
    run(io, MOVE_LOOPS);

    assertEquals(GOAL_METERS, inputs.positionMeters, TOLERANCE_METERS);
    assertEquals(0.0, inputs.velocityMetersPerSecond, STILL_METERS_PER_SECOND);
  }

  private void run(ElevatorIOSim io, int loops) {
    for (int loop = 0; loop < loops; loop++) {
      io.updateInputs(inputs);
    }
  }
}
```

Shared test configs live in `starforge-lib/src/test/java/org/team11785/starforge/mechanism/MantaLikeConfigs.java`.
Reuse them instead of building new configs in every test.

## Test strategies with fakes

When a class takes a strategy interface, give it a small fake in the test package. Examples:

| Fake | Implements | Used by |
| --- | --- | --- |
| `diagnostics/FakeClock.java` | `MicrosecondClock` | `LoopStageTimerTest` |
| `diagnostics/LastDurationRecorder.java` | `StageDurationRecorder` | `LoopStageTimerTest` |
| `diagnostics/TestStage.java` | `TimedStage` | `LoopStageTimerTest` |
| `heading/FakeHeading.java` | `HeadingSource` | `FallbackHeadingTest` |

A fake is one class per file, package-private, with no logic beyond what the test needs.

## What cannot run in JUnit

!!! warning "No native libraries"
    - Do not use WPILib's physics sims (`ElevatorSim`, `FlywheelSim`, `DCMotorSim`): their
      matrix exponential is native and `setInputVoltage` reads `RobotController`. Starforge plants
      extend `MotorPlant`, plain Java with Runge-Kutta steps.
    - Subsystems (`Elevator`, `Roller`, ...) and commands need HAL and the command library, which
      the test classpath does not have. Put the logic in a plain class and test that
      (`HoldOnEnable`, `HardStopHoming`, `TunableGains`), and drive the IO sims directly.
    - Do not use `RobotControllerBattery`, `FpgaClock`, `ReplayedClock` or the WPILib `Timer` in a
      test; inject a test clock (`ManualClock`, `SteppedClock`). That is why
      `MechanismStepTest` is not tested directly; its grading math is tested in
      `StepTestScoringTest` through `StepResponseTracker`.
    - Talon FX IOs need Phoenix native code; test the conversions they use instead
      (`MechanismUnitsTest`).

## Python tests

Build a log with a known answer, run the code, check the answer. `tools/tests/synthetic_signals.py`
simulates a mechanism with chosen gains; `WpilogWriter` saves it as a `.wpilog`. From
`tools/tests/test_cli.py`:

```python
def test_fit_then_saveback_round_trip(self):
    write_flywheel_log(self.path("shooter.wpilog"))
    exit_code, output = run_cli("fit", self.path("shooter.wpilog"), "--voltage", "Shooter/AppliedVolts",
                                "--velocity", "Shooter/VelocityRadPerSec", "--json", self.path("fit.json"))
    self.assertEqual(exit_code, 0)
```

## Docs tests

`tools/tests/test_codemap.py` fails when [page 9](09-code-map.md) is out of date. After adding a
package or class, run `python3 -I tools/codemap.py` and commit the new page.
