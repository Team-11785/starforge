# 5. Use the tools

The `starforge` command reads `.wpilog` files. Install it once ([page 1](01-getting-started.md)),
then run `tools/.venv/bin/starforge --help`. Every flag is listed in
[appendix C](19-appendix-cli-flags.md).

The outputs on this page are real: they come from synthetic logs made with
`tools/starforge_tools/io/wpilog_writer.py` and `tools/tests/synthetic_signals.py` (a flywheel with
kS = 0.25, kV = 0.12, kA = 0.02, and three first-order steps with time constants 0.10, 0.11 and
0.25 s).

## Log keys

A key is the name of a logged value, like `Elevator/AppliedVolts`. AdvantageKit puts inputs at the
top level and outputs under `RealOutputs/` *(AdvantageKit convention)*. A leading `/` is ignored.
Add `[index]` to pick one number from an array or struct: `RealOutputs/SwerveStates/SetpointsOptimized[1]`
is the second number of that record (module 0's angle) (`tools/starforge_tools/io/key_selector.py`).

## starforge keys

Lists the numeric keys in a log, with how many samples each has and the time span they cover, so
you know what to give `--pair`, `--voltage` or `--velocity`. `--grep` filters by regular expression
(case-insensitive).

```bash
starforge keys match1.wpilog --grep "elevator/.*(volts|meters)"
```

```
key                      samples  first s  last s  width
-----------------------  -------  -------  ------  -----
Elevator/AppliedVolts    3        0.500    1.500   1
Elevator/PositionMeters  4        0.000    1.500   1
```

`width` is how many numbers one sample holds: above 1 means an array or struct, and you pick one
with `[index]` (`Drive/States[1]`). A key with few samples, or a short span, is a value that was
logged on change only or for part of the match.

## starforge fit

Fits `V = kS·sign(v) + kV·v + kA·a (+ kG, or kG·cos θ for an arm)` by least squares.
Acceleration comes from a Savitzky-Golay derivative (`--derivative savgol`, the default).

```bash
starforge fit shooter.wpilog --voltage Shooter/AppliedVolts \
    --velocity Shooter/VelocityRadPerSec --motor krakenx60 --gear-ratio 1 \
    --json shooter_fit.json
```

```
gain  value    std error
----  -------  ---------
kS    0.2501   0.001294
kV    0.12     2.776e-05
kA    0.02014  5.279e-06

R^2 1.0000   residual rms 0.01513 V   max |residual| 0.03933 V
902 samples used; dropped: 5 idle voltage, 92 near reversal (slow = |v| < 1.501)
model: gravity=none, derivative=savgol, voltage sample=end
inertia from kA: 0.0119 kg*m^2
motor-curve kV: 0.01899   fitted/motor-curve: 6.318
```

How to read it:

| Line | Meaning |
| --- | --- |
| std error | How sure the fit is about each gain. Small compared with the value is good |
| R² | 1.0 means the model explains the voltage perfectly. Real logs are lower |
| dropped | Samples thrown away: robot disabled (`--min-voltage`) or too slow (`--min-velocity`, default 2% of max) |
| inertia from kA | kA turned into inertia using `--motor` and `--gear-ratio` (mass with `--radius`) |
| fitted/motor-curve | Fitted kV over the motor's theoretical kV. Near 1 on a real mechanism. Here it is 6.3 because the synthetic flywheel was not built from a Kraken |

| Mechanism | Extra flags |
| --- | --- |
| Arm | `--gravity arm --angle Arm/PositionRad` (radians, 0 = horizontal) |
| Elevator | `--gravity elevator` |
| Only position logged | `--position KEY` instead of `--velocity` (it is differentiated) |
| Part of the log | `--window 5:25` (repeatable, either side may be empty) |

!!! warning "Which loop did the voltage drive?"
    AdvantageKit inputs log the voltage already applied during the loop that just ended, which is
    the default `--voltage-sample end`. Use `start` for logs of commanded volts. If kA comes out
    negative, the tool warns you to try the other one.

!!! note "`starforge fit` or `FeedforwardFit`?"
    Both estimate kS and kV by a line fit, for different jobs. Use `starforge fit` on a log, off the
    robot: it also gives kA and gravity, reports error bars, and works in the log's units (radians,
    meters). Use `tuning/FeedforwardFit` from robot code, in a characterization command, when the
    robot must find kS and kV itself while it drives; its kV is volts per unit/s of whatever
    velocity you feed it. Feed rad/s (or m/s) to match the rest of Starforge and `fit`; a Phoenix
    slot that works per rotation needs kV × 2π. For gains you will save back into Java, prefer
    `fit`.

## starforge track

Finds setpoint steps and grades each one: 10-90% rise time, settle time into a band (default 5% of
the step), overshoot and steady-state error. Pools all logs per mechanism (median and 95th
percentile).

```bash
starforge track match1.wpilog match2.wpilog match3.wpilog \
    --pair "elevator=Elevator/GoalMeters,Elevator/PositionMeters" \
    --markdown report.md --json report.json
```

```
Per log

mechanism  log            steps  rise s med/p95  settle s med/p95  overshoot med/p95  |ss err| med  unsettled
---------  -------------  -----  --------------  ----------------  -----------------  ------------  ---------
elevator   match1.wpilog  1      0.220 / 0.220   0.300 / 0.300     0.0% / 0.0%        6.621e-10     0.0%
elevator   match2.wpilog  1      0.240 / 0.240   0.340 / 0.340     0.0% / 0.0%        4.351e-09     0.0%
elevator   match3.wpilog  1      0.540 / 0.540   0.760 / 0.760     0.0% / 0.0%        0.0001962     0.0%

All logs

mechanism  steps  rise s med/p95  settle s med/p95  overshoot med/p95  |ss err| med/p95       unsettled
---------  -----  --------------  ----------------  -----------------  ---------------------  ---------
elevator   3      0.240 / 0.510   0.340 / 0.718     0.0% / 0.0%        4.351e-09 / 0.0001766  0.0%

Regressions

mechanism  metric         log            baseline  now
---------  -------------  -------------  --------  ----
elevator   rise_time_s    match3.wpilog  0.23      0.54
elevator   settle_time_s  match3.wpilog  0.32      0.76
```

The exit code was 1, because the last log (`match3`) is slower than the median of the ones
before. Give logs oldest first.

| Need | Flag |
| --- | --- |
| Compare with an earlier run | `--baseline report.json` (from an earlier `--json`); every log is checked against it |
| An angle that wraps (steering) | `--wrap NAME` for the pair named NAME (radians, wraps at ±π) |
| Ignore tiny setpoint changes | `--min-step 0.05` |
| Allow some noise before flagging | `--allowed-worsening 0.2` |

## starforge saveback

Writes tuned values into Java. It changes `static final double NAME = <number>;` and builder calls
like `.withKP(<number>)` (named `locator.withKP`), but only where the name matches exactly one
literal. Without `--write` it only prints the diff.

```bash
starforge saveback ShooterConstants.java --from-fit shooter_fit.json --name-prefix SHOOTER_
```

```diff
-  public static final double SHOOTER_KS = 0.0;
-  public static final double SHOOTER_KV = 0.0;
-  public static final double SHOOTER_KA = 0.0;
+  public static final double SHOOTER_KS = 0.25008;
+  public static final double SHOOTER_KV = 0.120007;
+  public static final double SHOOTER_KA = 0.0201428;
```

```
SHOOTER_KS: ShooterConstants.java:4 0.0 -> 0.25008
SHOOTER_KV: ShooterConstants.java:5 0.0 -> 0.120007
SHOOTER_KA: ShooterConstants.java:6 0.0 -> 0.0201428
dry run: nothing written (add --write)
```

| Source of values | Flag |
| --- | --- |
| A `fit --json` file | `--from-fit FILE` |
| Dashboard tunables in a log (last value of each key under `NetworkInputs/Tuning/`) | `--from-log FILE` (prefix with `--log-prefix`) |
| Typed by hand | `--set NAME=VALUE` |

Use `--rename OLD=NEW` to point a value at a different constant or builder call, for example
`--rename kA=driveGains.withKA` or `--rename NetworkInputs/Tuning/Steer/KP=STEER_KP`.

A name that matches nothing or more than one place is listed as `unmatched` or `ambiguous`, and the
exit code is 1:

```
unmatched (not changed): SHOOTER_KP
dry run: nothing written (add --write)
```

`--write` is all or nothing: if any name is unmatched or ambiguous, no file is touched, the list is
printed and the exit code is 1:

```
unmatched (not changed): SHOOTER_KP
nothing written: some names are unmatched or ambiguous (fix them, or add --allow-partial)
```

Add `--allow-partial` to write the matched values anyway (the exit code stays 1).

## starforge graph

Shows what a superstructure did in a match: the states it visited and how long each edge took
([page 24](24-add-a-superstructure.md)). It reads the string keys `Superstructure/Current` and
`Superstructure/Edge`; a slow edge (a long `max s`) is the first place to look for a mechanism that
settles badly or a rule that blocks.

```bash
starforge graph match1.wpilog                 # path, one row per edge run, summary per edge
starforge graph match1.wpilog --show-graph    # also the logged graph, as Mermaid
```

Output on the test log in `tools/tests/test_graph_command.py`:

```text
path: Stow (0.000) -> L4 (1.500) -> Stow (4.000)

start s  edge          seconds  outcome
-------  ------------  -------  -------
0.500    Stow->L4      1.000    done
3.000    L4->Stow      1.000    done
5.000    Stow->Intake  0.000    open

edge          runs  total s  max s
------------  ----  -------  -----
Stow->L4      1     1.000    1.000
L4->Stow      1     1.000    1.000
Stow->Intake  1     0.000    0.000
```

## Older scripts

Python 3 only, no packages:

```bash
python3 -I tools/logcheck/check_health.py LOG.wpilog [LOG.wpilog ...] [--travel NAME=MIN:MAX] [--switch-margin X]
python3 -I tools/replay/compare_replay.py LOG_sim.wpilog
```

`check_health.py` reports loop overruns, `LoopTime/` stage times, brownouts, battery, CAN use and
motor temperatures, and exits 1 when a threshold is broken. Temperatures are every key ending in
`TempCelsius` or `TemperatureCelsius`: Starforge mechanisms (`<Name>/TemperatureCelsius`,
`<Name>/FollowerTemperatureCelsius`) and swerve modules (`Drive/ModuleN/DriveTempCelsius`). Each is
listed with its maximum, and one over 80 °C is a breach. A key that is always 0 was never set and is
left out, as is the roboRIO's `SystemStats/CPUTempCelsius`. Loop overruns and stage times are shown
for the whole log and for enabled time (`DriverStation/Enabled`); only enabled time decides the
verdict, because a slow loop while disabled matters less. It also lists sensor dropouts (the
share of enabled time each `*/Connected` key was false, a breach above 2%), the largest
external-encoder disagreement per mechanism (a breach once `SkipDetected` is set), and limit switches
that never closed although the mechanism reached that end of travel ([page 22](22-add-a-sensor.md)). On the synthetic shooter log every section says `no data` and it ends with
`PASS: all within thresholds`.

`compare_replay.py` checks that every `ReplayOutputs/` value equals the `RealOutputs/` value at the
same time. On a log without replay it prints `FAIL: no ReplayOutputs in the log - did replay run?`
and exits 1.

## `starforge twin`: does the sim model match the robot?

Rolls the model `a = (V − kS·sign(v) − kV·v − kG·g(θ)) / kA` forward from the logged applied
volts, with the same DC-motor plant, gravity loads and stator/battery clamps as the Java sim
(`mechanism/sim`, `FeedforwardFromModel`), and compares it with the measured position and velocity:

- **How big:** the model restarts from the measured state every `--horizon` (0.5 s) and is
  integrated with RK4 (more substeps when kA/kV is short). Position/velocity RMS and max per window,
  and the speed bias (positive: the sim runs fast).
- **Where:** every sample is also predicted one loop ahead, and that local error is binned by
  speed, height or arm angle, direction, accelerating/cruising/braking, voltage, reversals and
  stalls. The regions that carry the mismatch are listed with a hint, e.g. `sim too fast at high
  speed → kV too low or friction missing`, `error grows with height → kG/stage mass wrong`.
- **Fix:** `starforge fit` on the same samples, the model-vs-fitted gains, and the twin error with
  the fitted gains.

Only enabled samples count (`DriverStation/Enabled`). Outputs: a table, `--json`, `--markdown`,
and with matplotlib (`pip install -e '.[plot]'`) `--plot DIR` PNGs of measured vs predicted.

```bash
starforge twin match.wpilog --swerve --params steer=steer.toml --params drive=drive_fit.json --plot plots
starforge twin match.wpilog --mechanism "elevator=Elevator/AppliedVolts,Elevator/PositionMeters,Elevator/VelocityMetersPerSec" \
    --params elevator=elevator.toml --markdown elevator_twin.md
```

`--swerve` checks `steerN`/`driveN` from `Drive/ModuleN/TurnAppliedVolts`, `TurnPosition` (wrapped
at ±π), `TurnVelocityRadPerSec`, `DriveAppliedVolts`, `DrivePositionRad` and
`DriveVelocityRadPerSec`. `--params NAME=PATH` picks a file per mechanism (`steer=` covers every
`steerN`; a bare path covers the rest). A params file is `starforge fit --json` output or JSON/TOML
config; kV/kA may come from the motor and inertia instead, like `FeedforwardFromModel`:

```toml
kS = 0.1
kV = 1.91                 # per `units`
kA = 0.0                  # 0 = not tuned: derived from inertia below
units = "rotation"        # radian | meter | rotation | motor_rotation (Phoenix rotor units)
gravity = "none"          # none | elevator | arm (0 rad = horizontal)
motor = "krakenx60"
gear_ratio = 15.43
inertia = 0.004           # kg·m², or moving mass in kg with radius_m
stator_limit_amps = 60    # per motor: adds the Java sim's stator current clamp
```

Code: `tools/starforge_tools/analysis/twin/` (`rollout.py` integrates, `regions/` bins,
`hints/` explains, `correction.py` refits), `io/twin/` (keys, swerve preset, params files) and
`cli/twin_command.py`.
