# 19. Appendix C: CLI flags

Every flag of every `starforge` subcommand, from the argparse definitions in
`tools/starforge_tools/cli/`. Run `starforge <command> --help` for the same list. Errors in input
(bad key, missing file) exit with code 2.

## `starforge keys LOG`

| Flag | Default | Meaning |
| --- | --- | --- |
| `--grep PATTERN` | all keys | only keys matching this regular expression (case-insensitive) |

Prints `key`, `samples`, `first s`, `last s` and `width` for every numeric key. Exit code: 0, or 2
on bad input (including a bad pattern).

## `starforge fit LOG`

| Flag | Default | Meaning |
| --- | --- | --- |
| `--mechanism NAME` | none | a Starforge mechanism: finds its voltage, velocity and position keys, and uses only the time its `MechanismVoltageTest` was pushing (or `--window`) |
| `--voltage KEY` | required without `--mechanism` | applied volts key |
| `--velocity KEY` | none | velocity key; if absent, `--position` is differentiated; with both, nothing is differentiated and kA is exact |
| `--position KEY` | none | position key (also the arm angle when `--angle` is absent) |
| `--angle KEY` | none | arm angle in radians, 0 = horizontal |
| `--gravity {none,elevator,arm}` | `none` | gravity term: none, constant kG, or kG·cos θ |
| `--derivative {savgol,central}` | `savgol` | how acceleration is computed when only one of velocity and position is given (Savitzky-Golay: half window 3, order 2) |
| `--window START:END` | whole log | time range in s; repeatable; either side may be empty |
| `--min-velocity V` | 2% of max | drop slower samples |
| `--min-voltage V` | 0.01 | drop samples with smaller \|volts\| (disabled robot) |
| `--period S` | the log's | resampling period |
| `--voltage-sample {start,end}` | `end` | `end`: logged volts were applied during the loop before (AdvantageKit inputs); `start`: commanded volts |
| `--motor NAME` | none | motor from [appendix D](20-appendix-motor-catalog.md); reports inertia and motor-curve kV |
| `--gear-ratio R` | none | motor rotations per mechanism rotation; required with `--motor` |
| `--motor-count N` | 1 | motors on the mechanism |
| `--radius M` | none | wheel or drum radius when the fit is in meters (reports mass) |
| `--json PATH` | none | write the result; `-` for stdout |

Exit code: 0, or 2 on bad input.

## `starforge track LOG [LOG ...]`

Logs oldest first.

| Flag | Default | Meaning |
| --- | --- | --- |
| `--pair NAME=SETPOINT_KEY,MEASUREMENT_KEY` | required | a mechanism to grade; repeatable; keys may end in `[index]` |
| `--wrap NAME` | none | the pair's values are angles in radians (wrap at ±π); repeatable |
| `--min-step X` | 5% of the setpoint range | smallest setpoint jump that counts as a step |
| `--tolerance X` | 5% of each step | settle band |
| `--period S` | the log's | resampling period |
| `--baseline JSON` | none | earlier `track --json` to compare every log against |
| `--allowed-worsening F` | 0.25 | how much worse (fraction) a metric may get before it is a regression |
| `--json PATH` | none | full report; `-` for stdout |
| `--markdown PATH` | none | Markdown report |

Without `--baseline`, the last log is compared with the median of the earlier ones (needs 2+ logs).
Exit code: 1 on a regression, 0 otherwise, 2 on bad input. A pair whose keys are missing in a log
is skipped with a message.

## `starforge saveback PATH [PATH ...]`

Paths are Java files or folders.

| Flag | Default | Meaning |
| --- | --- | --- |
| `--from-fit JSON` | none | gains from `fit --json`; repeatable |
| `--from-log LOG` | none | last value of each dashboard tunable in a log; repeatable |
| `--log-prefix P` | `TunableInputs/Tuning/` | tunable key prefix |
| `--set NAME=VALUE` | none | a value by hand; repeatable |
| `--rename OLD=NEW` | none | map a value name or log key to a constant `NAME` or `locator.method`; repeatable |
| `--name-prefix P` | none | prefix for names not renamed, upper-cased with it (`kS` → `DRIVE_KS`) |
| `--digits N` | 6 | significant digits written |
| `--write` | off | actually change the files; all or nothing unless `--allow-partial` |
| `--allow-partial` | off | with `--write`, write the matched values even when other names are unmatched or ambiguous |
| `--json PATH` | none | the plan as JSON |

Exit code: 0 when every name matched exactly once, 1 when any is unmatched or ambiguous, 2 on bad
input.

## `starforge graph LOG`

| Flag | Default | Meaning |
| --- | --- | --- |
| `--prefix KEY` | `RealOutputs/Superstructure` | where the `Current`, `Edge` and `Graph` keys are |
| `--show-graph` | off | also print the logged `Graph` text (Mermaid) |

Prints the visited path (`State (time s) -> ...`), one row per edge run (`start s`, `edge`,
`seconds`, `outcome`: `done` when `Current` became the edge's end, `stopped` when it did not, `open`
when the log ended on the edge) and a summary per edge (`runs`, `total s`, `max s`). Exit code: 0,
or 2 when the keys are missing.

## `starforge shotmap SHOTS...`

| Flag | Default | Meaning |
| --- | --- | --- |
| `SHOTS` | required | one or more files, pooled. A `.wpilog` or `.wpilogxz` gives the shots `ShotRecorder` logged. A CSV has one row per shot: `distance` (m), `speed` (flywheel rad/s), `angle` (hood rad), and `hit` (1/0, true/false, yes/no, hit/miss) and/or `landing` (m, where it came down through the target's height); optional `tof` (s) and `robot_speed` (m/s) |
| `--csv PATH` | none | only write the shots as CSV, to fill in hits or landings by hand |
| `--max-robot-speed V` | 0.3 | leave out shots taken while driving faster (m/s); a shot without a robot speed counts as still |
| `--bin M` | 0.25 | distance bin width; shots go to the nearest multiple |
| `--min-shots N` | 2 | skip bins with fewer shots |
| `--exit-speed-per-flywheel K` | none | m/s per rad/s; gives rows without a `tof` column a vacuum time of flight |
| `--java` | off | also print `new InterpolatedShotMap(List.of(new ShotSolution(...), ...))`; needs a time of flight for every row |
| `--json PATH` | none | write rows and skipped bins as JSON (`-` for stdout) |

With a `landing` column each bin fits landing = a + b·speed and solves for the speed that lands at
the bin's distance (√ scaling with one speed); with only `hit`, the middle of the scoring speeds and
the mean scoring angle. Prints one row per bin (`distance m`, `speed rad/s`, `angle rad`, `tof s`,
`shots`, `hits`, `from`) and a `skipped` line per bin without a row. Exit code: 0, or 2 for a
missing column, no rows, or `--java` without times ([page 28](28-aim-and-shoot.md#tuning-workflow-with-starforge-shotmap)).

## `starforge cad URL`

| Flag | Default | Meaning |
| --- | --- | --- |
| `URL` | required (unless `--diff`) | Onshape assembly URL, `https://cad.onshape.com/documents/DID/{w,v,m}/ID/e/EID` |
| `--out DIR` | `cad-out` | where `java/`, `Robot_<Name>/`, `report.md` and `cad.json` go |
| `--offline DIR` | none | read saved responses instead of calling Onshape (no keys needed) |
| `--save-responses DIR` | none | save every Onshape response for a later `--offline` |
| `--robot-name NAME` | the document name in PascalCase | AdvantageScope robot name (folder `Robot_<NAME>`) |
| `--java-package PKG` | `frc.robot.cad` | package of the generated `<Name>CadConstants.java` |
| `--no-models` | off | skip the glTF export: constants, report and `config.json` only |
| `--diff OLD NEW` | none | compare two output folders (or `cad.json` files) and print changed constants |

Live runs need `ONSHAPE_ACCESS_KEY` and `ONSHAPE_SECRET_KEY` in the environment. Prints the report
and the matching `ComponentPoseLayout`. Exit code: 0, or 2 for a bad URL, missing keys, a missing
saved response, an HTTP error or a failed export ([page 30](30-from-cad-to-sim.md)).

## `starforge ds`

| Flag | Default | Meaning |
| --- | --- | --- |
| `--plan NAME` | | a plan from the config's `[plans]` (one of `--plan`/`--timeline` is required) |
| `--timeline MODE:S,...` | | modes and seconds with no input, e.g. `disabled:2,auto:15,disabled:1` |
| `--config PATH` | `tools/starforge-sim.toml` | the sim config, for `--plan` |
| `--op-mode NAME` | the plan's `op_mode` | pick this OpMode, such as an auto, by the name the robot listed |
| `--host HOST` | `127.0.0.1` | the sim's address |
| `--period S` | `0.01` | seconds between updates |
| `--alliance STATION` | `blue1` | `red1`-`red3`, `blue1`-`blue3` |

Exit code: 0, or 2 on a bad plan an OpMode the robot does not list, or no sim to connect to.

## `starforge sim-run PLAN`, `replay-check`, `sim-check`

Shared flags:

| Flag | Default | Meaning |
| --- | --- | --- |
| `--repo DIR` | `.` | the robot repo |
| `--config PATH` | `<repo>/tools/starforge-sim.toml` | the sim config (`.json` is read as JSON) |
| `--java-home DIR` | `[sim] java_home`, else `$JAVA_HOME_OVERRIDE`, else `~/wpilib/2027/jdk` | JDK for Gradle and the sim |
| `--no-build` | off | skip `./gradlew installDist simulateExternalJava` |

| Command | Own flags | Exit code |
| --- | --- | --- |
| `sim-run PLAN` | `--work-dir DIR` (default a new temp folder) | 0; prints the log path last |
| `replay-check` | `--plan NAME` (default `[replay] plan`), or `--log LOG`, or `--compare REPLAY_LOG` | 0 PASS, 1 replay differs or compared nothing, 2 setup error |
| `sim-check` | `--stage NAME` (repeatable) | 0 when every stage passes, 1 otherwise, 2 setup error |

## `starforge operator-relay`

Forwards the operator app from the Driver Station laptop to the robot's NetworkTables server
([page 26](26-operator-input-and-apps.md)). Runs until Ctrl+C.

| Flag | Default | Meaning |
| --- | --- | --- |
| `--team N` | | the robot is at `10.TE.AM.2` (11785 gives `10.117.85.2`) |
| `--robot-host HOST` | `localhost` (the sim) | robot address; not with `--team` |
| `--port N` | `5811` | laptop port the relay listens on (127.0.0.1 only) |
| `--robot-port N` | `5810` | robot NetworkTables 4 port |
| `--device-port N` | `5810` | the port the app connects to on the pad, for `adb reverse` |
| `--no-adb` | off | do not run `adb reverse tcp:<device-port> tcp:<port>` (it is skipped with a message when `adb` is not on PATH) |

Exit code: 0 after Ctrl+C, 2 when the port is taken or the arguments are wrong.

## `starforge-sim.toml`

```toml
[sim]                          # all optional
java_home = ""                 # default: $JAVA_HOME_OVERRIDE, then ~/wpilib/2027/jdk
startup_timeout_s = 90.0       # wait for "Robot program startup complete"
replay_timeout_s = 120.0
update_period_s = 0.01
alliance_station = "blue1"
host = "127.0.0.1"

[replay]
plan = "drive"                 # what replay-check records

[plans.auto]
op_mode = "Example: drive, raise, eject"     # the name the robot listed
steps = [
  { seconds = 2.0, mode = "disabled" },      # disabled, teleop, auto, utility
  { seconds = 10.0, mode = "auto" },
  { seconds = 2.0, mode = "teleop", driver = { left_y = -0.8, buttons = ["b"] },
    operator = { buttons = ["right_bumper"] } },
]

[[stages]]
name = "Step tests (utility mode)"
plan = "utility"
step_tests = ["Elevator", "Pivot", "Roller"]

[[stages]]
name = "Example auto"
plan = "auto"
replay = true                  # also replay this stage's log and compare

[[stages.criteria]]
kind = "pose"                  # closest approach in the window
name = "reached the scoring pose"
key = "RealOutputs/FieldSimulation/RobotPosition"
target_key = "RealOutputs/Auto/ScoringPose"  # last value; or target = [x, y, heading_deg]
reference_key = "RealOutputs/Odometry/Robot" # optional, printed only
tolerance_m = 0.08
heading_tolerance_deg = 3.0

[[stages.criteria]]
kind = "value"                 # the default kind
name = "pivot at the scoring angle when the roller ejected"
key = "Pivot/PositionRadians"
unit = "deg"                   # logged radians, graded in degrees
sample = "event"               # end (default), min, max, event
event_key = "RealOutputs/Roller/Running"
event = "first_true"           # or first_change
expected = 45.0
tolerance = 1.5                # or at_least / at_most
```

Joystick axes: `left_x`, `left_y`, `left_trigger`, `right_trigger`, `right_x`, `right_y` (-1 to 1,
stick forward is negative). Buttons: `a`, `b`, `x`, `y`, `left_bumper`, `right_bumper`, `back`,
`start`, `left_stick`, `right_stick`. Criterion fields `window` (`auto`, the default: the longest
autonomous run; or `log`) and `index` (which number of an array or struct, default 0) apply to every
value criterion; `window` also to pose criteria. A missing key fails that criterion with its name.

## Older scripts

| Script | Arguments | Exit code |
| --- | --- | --- |
| `starforge health` | `LOG [LOG ...] [--travel NAME=MIN:MAX ...] [--switch-margin X]` | 1 when a threshold is broken |
| `starforge trend` | `LOG [LOG ...]`, oldest first | 1 when the newest log is worse than usual |

Thresholds in `starforge health`: overruns ≤ 2% of loops over 20 ms, total loop p95 ≤ 15 ms, battery ≥
7 V, CAN utilization ≤ 80%, motor temperature ≤ 80 °C. Temperatures cover every key ending in
`TempCelsius` or `TemperatureCelsius`. Overruns and loop p95 are judged on enabled time
(`DriverStation/Enabled`) when the log has it, otherwise on the whole log; both are printed.
Sensors: a `*/Connected` key false for more than 2% of enabled time (time-weighted) is a breach;
`ExternalEncoder/Disagreement*` maxima are printed and any `ExternalEncoder/SkipDetected` true is a
breach; a `<Name>/ForwardLimit` or `ReverseLimit` that never closed while `<Name>/Position*` came
within `--switch-margin` (default 0.02, mechanism units) of that end is a breach. The ends are the
logged `<Name>/TravelMinimum`/`TravelMaximum`, else `--travel NAME=MIN:MAX` (repeatable); with
neither, the switch is listed with a hint.
