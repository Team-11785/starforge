# 5. Use the tools

The `starforge` command reads `.wpilog` files and runs a robot's sim and replay checks. Install it once ([page 1](01-getting-started.md)),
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

For a Starforge mechanism that ran `MechanismVoltageTest` ([page 4](04-tune-a-mechanism.md#4-measure-the-feedforward)),
the name is enough: `starforge fit match.wpilogxz --mechanism Elevator --gravity elevator`.

**Where the acceleration comes from.** With a position and a velocity key, the fit averages over 8 loops:
the mean velocity is the position change over the time, the mean acceleration is the velocity change over the
time, and the formula above holds for those averages exactly. With only one of the two it needs a
Savitzky-Golay derivative (`--derivative savgol`, the default), which smooths over several loops. A light
elevator gets to speed in less than one loop, so smoothing hides its kA: on the template's sim the smoothed
fit said 0.0013 and the exact one 0.049, which is right.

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
| Any mechanism that logs both | give `--position` as well as `--velocity`: kA gets much better |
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
| Dashboard tunables in a log (last value of each key under `TunableInputs/Tuning/`) | `--from-log FILE` (prefix with `--log-prefix`) |
| Typed by hand | `--set NAME=VALUE` |

Use `--rename OLD=NEW` to point a value at a different constant or builder call, for example
`--rename kA=driveGains.withKA` or `--rename TunableInputs/Tuning/Steer/KP=STEER_KP`.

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

## starforge shotmap

Fits a shot map from the shots in robot logs (`starforge shotmap practice.wpilogxz`) or CSV files ([page 28](28-aim-and-shoot.md#tuning-workflow-with-starforge-shotmap)).
Each CSV row is one shot: the distance, the flywheel speed and hood angle used, and where it came
down through the target's height (`landing`) or whether it scored (`hit`). Three shots per distance
at a spread of speeds:

```text
$ starforge shotmap shots.csv --exit-speed-per-flywheel 0.0254 --java
distance m  speed rad/s  angle rad  tof s   shots  hits  from
----------  -----------  ---------  ------  -----  ----  -------
2.00        252.0        1.1800     0.8204  3      -     landing
3.00        282.6        1.1050     0.9306  3      -     landing
4.00        308.5        1.0300     0.9917  3      -     landing

new InterpolatedShotMap(
  List.of(
    new ShotSolution(2.00, 252.0, 1.1800, 0.820),
    new ShotSolution(3.00, 282.6, 1.1050, 0.931),
    new ShotSolution(4.00, 308.5, 1.0300, 0.992)))
```

Flags are in [appendix C](19-appendix-cli-flags.md#starforge-shotmap-shots).

## starforge cad

Reads an Onshape robot assembly and writes mechanism constants, an AdvantageScope robot and a
report. Not yet run on a real document. See [page 30](30-from-cad-to-sim.md).

```bash
.venv/bin/starforge cad "https://cad.onshape.com/documents/DID/w/WID/e/EID" --out ../cad-out
.venv/bin/starforge cad --diff old-cad-out ../cad-out
```

## Sim and replay checks

Every robot used to carry its own copy of a scripted Driver Station, a replay comparer and auto
checkers. They now live here, and a robot keeps two files: `tools/starforge.sh` (finds this command)
and `tools/starforge-sim.toml` (what to drive and how to grade it). The robot's
`tools/sim/check_sim.sh` and `tools/replay/check_replay.sh` are one-line wrappers. Format of the
toml: [appendix C](19-appendix-cli-flags.md#starforge-simtoml).

### Set it up once

The robot repo finds the command through `STARFORGE_HOME` (default: a `starforge` checkout next to
the robot repo), then on PATH:

```bash
cd ../starforge/tools && python3 -m venv .venv && .venv/bin/pip install -e .
STARFORGE_HOME=~/code/starforge tools/sim/check_sim.sh   # only if the checkout lives elsewhere
```

`pip install -e` means a `git pull` in Starforge updates every robot's tools. CI installs it with
`pip install ./starforge-lib-src/tools` after checking out the library. Python 3.11 or newer.
Only one sim runs at a time on a machine: they share the HAL WebSocket port 3300 and NetworkTables
port 5810.

### `starforge ds`: a scripted Driver Station

Plays a plan of modes, controller input and an OpMode pick to a sim that is already running with the
HAL WebSocket extension (VS Code **Simulate Robot Code** with **Sim Websockets Server** ticked, or
`starforge sim-run`):

```bash
starforge ds --timeline disabled:2,auto:15,disabled:1 --op-mode "Example: drive, raise, eject"
starforge ds --plan teleop                          # a plan from tools/starforge-sim.toml
```

WPILib 2027 moved autos from a dashboard chooser to the Driver Station: the robot lists its autos as
OpModes ([page 31](31-wpilib-2027.md)) and `--op-mode` picks one by the name the robot listed. A
name the robot did not list stops with the list. The pick only counts in its own mode, so a plan can
go from auto to teleop.

The tool speaks WPILib's documented
[HAL WebSocket API](https://github.com/wpilibsuite/allwpilib/blob/main/simulation/halsim_ws_core/doc/hardware_ws_api.md),
not the Driver Station's own protocol, which WPILib does not document for 2027. It sends the state every
10 ms on a fixed schedule (update *k* at *k* × 10 ms after the start), so a busy machine does not
stretch the plan. The sim keeps the last state it was sent, so the tool always ends by disabling the
robot, also after Ctrl+C. Joystick 0 is the driver's Xbox pad, joystick 1 the operator's.

### `starforge sim-run`, `replay-check`, `sim-check`

```bash
starforge sim-run auto                 # build, run the sim through the plan, print the log path
starforge replay-check                 # record the [replay] plan, replay it, compare
starforge replay-check --log match.wpilog    # replay a real log and compare
starforge replay-check --compare match_sim.wpilog   # only compare an already replayed log
starforge sim-check                    # every [[stages]] entry, then PASS: sim check
starforge sim-check --stage "Step tests (utility mode)" --no-build
```

They run from the robot repo (or `--repo`), build with
`./gradlew installDist simulateExternalJava` unless `--no-build`, run the program headless in a new temp folder (with `src/main/deploy` linked in) and
keep the logs there. Replay runs the same program with `ROBOT_SIM_MODE=REPLAY` and
`AKIT_LOG_PATH`, which `runtime.RobotMode` reads. The comparison passes when every
`ReplayOutputs/<key>` equals `RealOutputs/<key>` at the same timestamp (doubles within 1e-9;
`LoopTime/`, `Logger/`, `LoggedRobot/` and `Console` are skipped).

`sim-check` grades each stage's log. Step tests read `RealOutputs/<Name>/StepTest/Pass`,
`ReachSeconds`, `SettleSeconds` and `Overshoot`. Auto criteria are graded on the **longest**
stretch with `DriverStation/Enabled` true and `DriverStation/RobotMode` `AUTONOMOUS`, and a restart is
reported (`info: autonomous restarted 1 times; grading the longest run`). The template's run:

```text
== Example auto, then its replay
   recorded /tmp/starforge-sim-makh439y/2-auto/logs/akit_26-12-19_01-26-45.wpilog
auto ran 10.0 s
PASS reached the scoring pose: within 0.1 cm and 0.03 deg of (3.50, 2.50, 90 deg) (RealOutputs/Odometry/Robot within 0.1 cm)
PASS elevator at the scoring height when the roller ejected: when RealOutputs/Roller/Running first true 0.8974 vs 0.9 ± 0.01
PASS pivot at the scoring angle when the roller ejected: when RealOutputs/Roller/Running first true 44.75 deg vs 45 ± 1.5 deg
PASS roller ejected: lowest -8 vs -8 ± 0.5
PASS elevator stowed when the auto ended: at the end 0.001556 vs 0 ± 0.02
PASS pivot stowed when the auto ended: at the end -29.83 deg vs -30 ± 3 deg
== Replaying /tmp/starforge-sim-makh439y/2-auto/logs/akit_26-12-19_01-26-45.wpilog
== Comparing
pose went from (0.00, 0.00) to (3.50, 2.50) m, 653 samples
52 outputs, 4376 values compared, 0 outputs differ
PASS: replay matches the original
PASS: sim check
```

A new auto adds `[[stages.criteria]]` to the toml, not a new script. A new kind of check is a new
`Criterion` strategy in `analysis/simcheck/` plus one parser entry.

## `starforge operator-relay`: the operator app over USB

Forwards the operator app's NetworkTables connection from the Driver Station laptop to the robot,
so a pad on a USB cable reaches the robot with no wireless
([page 26](26-operator-input-and-apps.md)). It runs `adb reverse tcp:5810 tcp:5811` when `adb` is
on PATH, then forwards laptop port 5811 to the robot's port 5810, bytes unchanged:

```text
$ starforge operator-relay --team 11785
adb reverse: the pad's localhost:5810 -> laptop :5811
relaying laptop :5811 -> robot 10.117.85.2:5810; Ctrl+C to stop
app 127.0.0.1:50732 <-> robot 10.117.85.2:5810
```

Without `--team` it forwards to the sim on `localhost`. Flags are in
[appendix C](19-appendix-cli-flags.md#starforge-operator-relay).

## Older scripts

Python 3 only, no packages:

```bash
starforge health LOG [LOG ...] [--travel NAME=MIN:MAX] [--switch-margin X]
```

`starforge health` reports loop overruns, `LoopTime/` stage times, brownouts, battery, CAN use and
motor temperatures, and exits 1 when a threshold is broken. Temperatures are every key ending in
`TempCelsius` or `TemperatureCelsius`: Starforge mechanisms (`<Name>/TemperatureCelsius`,
`<Name>/FollowerTemperatureCelsius`) and swerve modules (`Drive/ModuleN/DriveTempCelsius`). Each is
listed with its maximum, and one over 80 °C is a breach. A key that is always 0 was never set and is
left out, as is the Systemcore's `SystemStats/CPU/Temperature`. Loop overruns and stage times are shown
for the whole log and for enabled time (`DriverStation/Enabled`); only enabled time decides the
verdict, because a slow loop while disabled matters less. It also lists sensor dropouts (the
share of enabled time each `*/Connected` key was false, a breach above 2%), the largest
external-encoder disagreement per mechanism (a breach once `SkipDetected` is set), and limit switches
that never closed although the mechanism reached that end of travel ([page 22](22-add-a-sensor.md)). On the synthetic shooter log every section says `no data` and it ends with
`PASS: all within thresholds`.

## `starforge trend`: what is getting worse?

A bearing that is going bad does not break a limit, it runs a bit hotter every match. Pass the event's logs,
oldest first:

```bash
starforge trend logs/*.wpilogxz
```

It prints one line per match (lowest battery, slow loops, hottest motor, worst sensor dropout, highest mean
current) and then what the **newest** match does worse than the median of the ones before it, per motor and
sensor. It needs at least 3 logs to compare. Matches are named from the Driver Station data, like `ISDE1 Q12`.

| Measured in enabled time | Flagged when worse by more than |
| --- | --- |
| lowest battery | 0.7 V |
| loops over 20 ms | 1 % of loops |
| hottest reading per motor (whole log) | 10 °C |
| disconnected time per sensor | 0.5 % |
| mean current per motor | 30 %, at least 2 A |

Mean current also rises when the driver uses a mechanism more, so take it as a reason to turn it by hand, not
as proof. The margins are a first guess *(inferred)*, in `analysis/trend/metric_kind.py`.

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
