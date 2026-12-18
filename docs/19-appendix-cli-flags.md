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
| `--voltage KEY` | required | applied volts key |
| `--velocity KEY` | none | velocity key; if absent, `--position` is differentiated |
| `--position KEY` | none | position key (also the arm angle when `--angle` is absent) |
| `--angle KEY` | none | arm angle in radians, 0 = horizontal |
| `--gravity {none,elevator,arm}` | `none` | gravity term: none, constant kG, or kG·cos θ |
| `--derivative {savgol,central}` | `savgol` | how acceleration is computed (Savitzky-Golay: half window 3, order 2) |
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
| `--log-prefix P` | `NetworkInputs/Tuning/` | tunable key prefix |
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

## Older scripts

| Script | Arguments | Exit code |
| --- | --- | --- |
| `tools/logcheck/check_health.py` | `LOG.wpilog [LOG.wpilog ...] [--travel NAME=MIN:MAX ...] [--switch-margin X]` | 1 when a threshold is broken |
| `tools/replay/compare_replay.py` | `LOG_sim.wpilog` | 1 when replay differs or is missing |

Thresholds in `check_health.py`: overruns ≤ 2% of loops over 20 ms, total loop p95 ≤ 15 ms, battery ≥
7 V, CAN utilization ≤ 80%, motor temperature ≤ 80 °C. Temperatures cover every key ending in
`TempCelsius` or `TemperatureCelsius`. Overruns and loop p95 are judged on enabled time
(`DriverStation/Enabled`) when the log has it, otherwise on the whole log; both are printed.
Sensors: a `*/Connected` key false for more than 2% of enabled time (time-weighted) is a breach;
`ExternalEncoder/Disagreement*` maxima are printed and any `ExternalEncoder/SkipDetected` true is a
breach; a `<Name>/ForwardLimit` or `ReverseLimit` that never closed while `<Name>/Position*` came
within `--switch-margin` (default 0.02, mechanism units) of that end is a breach. The ends are the
logged `<Name>/TravelMinimum`/`TravelMaximum`, else `--travel NAME=MIN:MAX` (repeatable); with
neither, the switch is listed with a hint.
