# 4. Tune a mechanism

Tuning goes in a loop. Each step uses a tool that already exists; the last step tells you if the
next change made things better or worse.

```mermaid
flowchart LR
  M[1. Model gains<br/>FeedforwardFromModel] --> S[2. Step test in sim<br/>MechanismStepTest]
  S --> R[3. Step test on the robot]
  R --> Y[4. MechanismVoltageTest<br/>robot side]
  Y --> F[5. starforge fit]
  F --> B[6. starforge saveback]
  B --> T[7. starforge track<br/>over match logs]
  T -->|regression or slow| R
```

The example is the elevator from [page 3](03-add-a-mechanism.md), named `"Elevator"`.

## 1. Start from the model

`FeedforwardFromModel.elevator(...)` (`mechanism/model/FeedforwardFromModel.java:19`) and
`.arm(...)` (`:33`) give kG, kV and kA from the motor curve, the reduction and the mass. The model
ignores friction and gearbox losses (`FeedforwardFromModel.java:8`), so real kV is usually a little
higher and kS is not predicted at all. Start with kS = 0 and a modest kP.

The test `FeedforwardFromModelTest.elevatorKgHoldsTheWeightAlongTheMast` checks the elevator model
against WPILib's state-space model and a known Manta kG range (0.30 to 0.37 V).

## 2. Step test in sim

Bind a step test to a button:

```java
private static final double STEP_START_METERS = 0.2;
private static final double STEP_TARGET_METERS = 1.0;
private static final double STEP_TOLERANCE_METERS = 0.01;
private static final double MAX_SETTLE_SECONDS = 1.0;
private static final double MAX_OVERSHOOT_METERS = 0.02;
private static final double HOLD_SECONDS = 1.0;
private static final double MEASURE_SECONDS = 2.0;

controller.back().onTrue(
    new MechanismStepTest(
        elevator,
        new StepTestCriteria(
            STEP_START_METERS,
            STEP_TARGET_METERS,
            STEP_TOLERANCE_METERS,
            MAX_SETTLE_SECONDS,
            MAX_OVERSHOOT_METERS,
            HOLD_SECONDS,
            MEASURE_SECONDS)));
```

It holds 0.2 m for 1 s, steps to 1.0 m, measures for 2 s, then prints a line like
`Elevator step test: reach 0.620 s, settle 0.700 s, overshoot 0.000 -> PASS`
(`mechanism/steptest/StepTestReport.java`) and logs `Elevator/StepTest/Pass`
(`mechanism/steptest/MeasureStepResponse.java:29`). Pass means settle time ≤ 1 s and overshoot ≤
0.02 m (`tuning/StepResponse.java:14`).

The sim runs the same control math as the Talon ([page 11](11-phoenix-and-sim-internals.md)), so fix
what fails in sim before you try the robot. How closely sim matches a real Orion mechanism has not
been measured yet ([page 16](16-open-questions.md)).

| What you see | Try |
| --- | --- |
| Slow, no overshoot | Raise kP; check kV and the profile limits (`cruiseVelocity`, `acceleration`) |
| Overshoot or ringing | Lower kP or raise kD |
| Sags below the goal while holding | kG too small |
| Never settles (NaN settle, FAIL) | Tolerance too tight, or kS/kG missing |

An ideal sim passes with feedforward alone, which proves little about kP and kD. Make it harder
before trusting the gains: give the IO sim friction and a mismatch, for example
`SimPlantOptions.withFriction(new SimFriction(0.2, 0.05)).withMismatch(new PlantMismatch(1.2,
1.1))` (20% heavier, kV 10% higher than the gains assume). The test `RealisticPlantStepTest`
shows the same elevator failing with kP = 0 and passing with its tuned gains.

### Tune live

Build the mechanism with `MechanismTuning.live(name, config.gains(), config.motion(), new
LoggedTunableNumbers())`. kP, kD, kS, kG, kV, kA and the Motion Magic constraints appear under
`/Tuning/<name>/` in NetworkTables. A change is sent to the Talon slot (non-blocking) or the sim on
the loop it happens; replay reads the logged values. Copy the final numbers into the config, or use
`starforge saveback`.

## 3. Step test on the robot

Same command, same criteria. Compare with sim. A big difference means the model (mass, reduction,
center of mass) or friction is wrong.

## 4. Measure the feedforward

`MechanismVoltageTest` pushes the mechanism with known voltages and lets the log say what it did. It ramps up
slowly (which shows kS, kG and kV), then jumps to a fixed voltage (which shows kA), each way. Every library
mechanism works with it:

```java
private static final double RAMP_VOLTS_PER_SECOND = 0.5;
private static final double STEP_VOLTS = 3.0;
private static final double END_MARGIN_METERS = 0.1;
private static final double BRAKING_SECONDS = 0.1;
private static final double MAX_PASS_SECONDS = 8.0;

controller.start().whileTrue(
    new MechanismVoltageTest(
        elevator,
        new VoltageTestSettings(
            RAMP_VOLTS_PER_SECOND,
            STEP_VOLTS,
            END_MARGIN_METERS,
            BRAKING_SECONDS,
            MAX_PASS_SECONDS)));
```

Each push ends before the mechanism reaches an end of its travel: once its speed would carry it into the margin
within `BRAKING_SECONDS`. The template has it as the auto **Tuning T5: Mechanism Feedforward**.

!!! warning "First time on a real mechanism"
    Check the soft limits with the motors off, start with a step of 1 or 2 V and a wide margin, and keep a
    hand on disable. Letting go of the button stops the push; an elevator then sinks slowly. Pass
    `TestDirection.FORWARD` as the last argument for a flywheel that must not turn backwards.

## 5. Fit the gains

```bash
starforge fit practice.wpilogxz --mechanism Elevator --gravity elevator \
    --motor krakenx60foc --gear-ratio 3.822 --motor-count 2 --radius 0.0254 \
    --json elevator_fit.json
```

`--mechanism` finds the voltage, velocity and position keys and uses only the time the test was pushing. The
fit prints kS, kV, kA and kG with standard errors, R² and residuals, and compares kV with the motor curve.
Details: [page 5](05-use-the-tools.md#starforge-fit).

In the template's sim, whose elevator has 0.25 V of friction and 15 % more mass than its model, the fit gives
kS 0.250 V and a kA within a few percent of the real one.

## 6. Save the gains into Java

Keep the fitted values as constants:

```java
private static final double ELEVATOR_KS = 0.0;
private static final double ELEVATOR_KG = 0.337;
private static final double ELEVATOR_KV = 2.96;
private static final double ELEVATOR_KA = 0.035;
...
new MechanismGains(KP, KD, ELEVATOR_KS, ELEVATOR_KG, ELEVATOR_KV, ELEVATOR_KA)
```

Then write the fit into them. It is a dry run until you add `--write`:

```bash
starforge saveback src/main/java --from-fit elevator_fit.json --name-prefix ELEVATOR_
starforge saveback src/main/java --from-fit elevator_fit.json --name-prefix ELEVATOR_ --write
```

`--name-prefix ELEVATOR_` turns the fit's `kS` into `ELEVATOR_KS`
(`tools/starforge_tools/source/tuned_value_naming.py`).

## 7. Track over many logs

After each event, grade how the elevator followed its goal across matches:

```bash
starforge track q1.wpilog q2.wpilog q3.wpilog \
    --pair "elevator=RealOutputs/Elevator/GoalMeters,Elevator/PositionMeters" \
    --markdown elevator.md --json elevator.json
```

The last log is compared with the median of the ones before; the exit code is 1 on a regression.
Keep `elevator.json` and pass it as `--baseline` next time.

!!! note "Goal, not profile setpoint"
    `Elevator/GoalMeters` is the final goal, not the moving Motion Magic setpoint, so the rise time
    `track` reports includes the time the profile itself takes.

Then go back to step 3 with the next change.
