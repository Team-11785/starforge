"""Health report for robot logs: loop overruns, per-stage loop time, brownouts, battery,
CAN bus utilization, motor temperatures, sensor dropouts, external-encoder disagreement and limit
switches that never triggered.

Sensor dropouts are every key ending in `/Connected`, reported as the fraction of enabled time it
was false (time-weighted, because AdvantageKit logs only changes). Limit switches are
`<Name>/ForwardLimit` and `<Name>/ReverseLimit`; a switch that never closed while the mechanism's
position came within the margin of that end is flagged, unless the mechanism logs `<Name>/HasForwardLimit` (or
`HasReverseLimit`) false. The ends come from `<Name>/TravelMinimum`
and `<Name>/TravelMaximum` when logged, otherwise from `--travel`.
Motor temperatures are every key ending in TempCelsius or TemperatureCelsius (Starforge mechanisms
log `<Name>/TemperatureCelsius`, swerve modules `Drive/ModuleN/DriveTempCelsius`). Loop times are
reported for the whole log and for enabled time only (`DriverStation/Enabled`); the enabled numbers
decide the breach, because overruns while disabled matter less.
"""
import bisect
import math
import re

from starforge_tools.io.wpilog_reader import numeric_series, read_wpilog

LOOP_PERIOD_MS = 20.0
MAX_OVERRUN_FRACTION = 0.02
MAX_TOTAL_LOOP_P95_MS = 15.0
MIN_BATTERY_VOLTS = 7.0
MAX_CAN_UTILIZATION_PERCENT = 80.0
MAX_MOTOR_TEMP_CELSIUS = 80.0

FULL_CYCLE_KEY = "RealOutputs/LoggedRobot/FullCycleMS"
LOOP_STAGE_PATTERN = re.compile(r"^RealOutputs/LoopTime/(\w+)Ms$")
TOTAL_STAGE = "Total"
BROWNOUT_KEY = "SystemStats/Faults/Brownout"
BATTERY_KEY = "SystemStats/BatteryVoltage"
CAN_UTILIZATION_PATTERN = re.compile(r"^SystemStats/Network/(CAN\d+)/Utilization$")
UNUSED_BUS_PERCENT = 0.0
ENABLED_KEY = "DriverStation/Enabled"
ENABLED_THRESHOLD = 0.5
BOOLEAN_TRUE_THRESHOLD = 0.5
TEMPERATURE_KEY_PATTERN = re.compile(r"(Temp|Temperature)Celsius$")
UNSET_TEMPERATURE_CELSIUS = 0.0
NON_MOTOR_TEMPERATURE_PREFIX = "SystemStats/"
CONNECTED_KEY_PATTERN = re.compile(r"(^|/)Connected$")
MAX_DISCONNECTED_FRACTION = 0.02
DISAGREEMENT_KEY_PATTERN = re.compile(r"ExternalEncoder/Disagreement\w*$")
SKIP_DETECTED_SUFFIX = "ExternalEncoder/SkipDetected"
LIMIT_KEY_PATTERN = re.compile(r"^(?P<name>.+)/(?P<side>Forward|Reverse)Limit$")
POSITION_SUFFIXES = ("/PositionMeters", "/PositionRadians")
TRAVEL_MINIMUM_SUFFIX = "/TravelMinimum"
TRAVEL_MAXIMUM_SUFFIX = "/TravelMaximum"
REAL_OUTPUTS_PREFIX = "RealOutputs/"
HAS_LIMIT_KEY_FORMAT = "{name}/Has{side}Limit"
RADIO_KEY = "RadioStatus/Connected"
DEFAULT_SWITCH_MARGIN = 0.02


def values_of(log, name):
    return [value for _, value in numeric_series(log, name)]


class EnabledGate:
    """Keeps only the samples taken while the robot was enabled."""

    def __init__(self, enabled_samples):
        self.times_us = [time_us for time_us, _ in enabled_samples]
        self.states = [value > ENABLED_THRESHOLD for _, value in enabled_samples]

    def is_enabled_at(self, time_us):
        index = bisect.bisect_right(self.times_us, time_us) - 1
        return self.states[max(index, 0)]

    def keep(self, samples):
        return [value for time_us, value in samples if self.is_enabled_at(time_us)]


def enabled_gate_of(log):
    samples = numeric_series(log, ENABLED_KEY)
    return EnabledGate(samples) if samples else None


def percentile(sorted_values, fraction):
    index = max(0, math.ceil(fraction * len(sorted_values)) - 1)
    return sorted_values[index]


def describe_stage(name, values):
    ordered = sorted(values)
    return (
        f"  {name:<16} p50 {percentile(ordered, 0.5):6.2f}  p95 {percentile(ordered, 0.95):6.2f}"
        f"  max {ordered[-1]:6.2f} ms"
    )


def all_values(samples):
    return [value for _, value in samples]


def scopes_of(gate):
    """(label, filter) pairs: the whole log, then enabled time when the log has an enabled signal."""
    scopes = [("all", all_values)]
    if gate is not None:
        scopes.append(("enabled", gate.keep))
    return scopes


def judged_values(gate, samples):
    """The values that decide a breach: enabled time when known, else the whole log."""
    return scopes_of(gate)[-1][1](samples)


def judged_label(gate):
    return scopes_of(gate)[-1][0]


def overrun_line(label, cycles):
    if not cycles:
        return f"loop overruns ({label}): no samples"
    overruns = [cycle for cycle in cycles if cycle > LOOP_PERIOD_MS]
    return (f"loop overruns ({label}): {len(overruns)} of {len(cycles)} cycles over {LOOP_PERIOD_MS:g} ms, "
            f"worst {max(cycles):.2f} ms")


def check_overruns(log, gate, problems):
    samples = numeric_series(log, FULL_CYCLE_KEY)
    if not samples:
        print("loop overruns: no data")
        return
    for label, keep in scopes_of(gate):
        print(overrun_line(label, keep(samples)))
    judged = judged_values(gate, samples)
    overruns = [cycle for cycle in judged if cycle > LOOP_PERIOD_MS]
    if overruns and len(overruns) > MAX_OVERRUN_FRACTION * len(judged):
        problems.append(f"more than {MAX_OVERRUN_FRACTION:.0%} of loops overran ({judged_label(gate)})")


def stage_samples(log):
    matches = [(LOOP_STAGE_PATTERN.match(name), name) for name in sorted(log)]
    stages = {match.group(1): numeric_series(log, name) for match, name in matches if match}
    return {stage: samples for stage, samples in stages.items() if samples}


def check_stage_times(log, gate, problems):
    stages = stage_samples(log)
    if not stages:
        print("loop stage times:\n  no LoopTime/ data")
        return
    for label, keep in scopes_of(gate):
        print(f"loop stage times ({label}):")
        for stage, samples in stages.items():
            values = keep(samples)
            print(describe_stage(stage, values) if values else f"  {stage:<16} no samples")
    judged = judged_values(gate, stages.get(TOTAL_STAGE, []))
    if judged and percentile(sorted(judged), 0.95) > MAX_TOTAL_LOOP_P95_MS:
        problems.append(f"total loop p95 above {MAX_TOTAL_LOOP_P95_MS:g} ms ({judged_label(gate)})")


def check_brownouts(log, problems):
    flags = values_of(log, BROWNOUT_KEY)
    browned_out = any(flags)
    print(f"brownouts: {'YES' if browned_out else 'none'}")
    if browned_out:
        problems.append("robot browned out")


def check_battery(log, problems):
    volts = values_of(log, BATTERY_KEY)
    if not volts:
        print("battery: no data")
        return
    print(f"battery: min {min(volts):.2f} V")
    if min(volts) < MIN_BATTERY_VOLTS:
        problems.append(f"battery below {MIN_BATTERY_VOLTS:g} V")


def can_utilization_maxima(log):
    """{bus: busiest percent} for every bus that carried anything."""
    matches = [match for match in map(CAN_UTILIZATION_PATTERN.match, sorted(log)) if match]
    maxima = {match.group(1): max(values_of(log, match.group(0)), default=UNUSED_BUS_PERCENT) for match in matches}
    return {bus: percent for bus, percent in maxima.items() if percent > UNUSED_BUS_PERCENT}


def check_can(log, problems):
    maxima = can_utilization_maxima(log)
    if not maxima:
        print("CAN utilization: no data")
    for bus, percent in maxima.items():
        print(f"CAN utilization: {bus} max {percent:.0f}%")
        if percent > MAX_CAN_UTILIZATION_PERCENT:
            problems.append(f"{bus} utilization above {MAX_CAN_UTILIZATION_PERCENT:.0f}%")


def temperature_maxima(log):
    """{key: hottest reading} for every temperature key that was ever set; 0 means never set."""
    maxima = {name: max(values_of(log, name), default=UNSET_TEMPERATURE_CELSIUS)
              for name in sorted(log)
              if TEMPERATURE_KEY_PATTERN.search(name) and not name.startswith(NON_MOTOR_TEMPERATURE_PREFIX)}
    return {name: hottest for name, hottest in maxima.items() if hottest != UNSET_TEMPERATURE_CELSIUS}


def check_temperatures(log, problems):
    maxima = temperature_maxima(log)
    if not maxima:
        print("motor temperature max (C):\n  no data")
        return
    print("motor temperature max (C):")
    for name, hottest in maxima.items():
        over_limit = hottest > MAX_MOTOR_TEMP_CELSIUS
        print(f"  {name:<48} {hottest:5.1f}{'  <-- over limit' if over_limit else ''}")
        if over_limit:
            problems.append(f"{name} above {MAX_MOTOR_TEMP_CELSIUS:g} C ({hottest:.1f} C)")


def false_duration_us(samples, gate, end_us):
    """(time false, time observed) in microseconds, counting enabled time only when gated."""
    false_us = observed_us = 0
    for index, (time_us, value) in enumerate(samples):
        next_us = samples[index + 1][0] if index + 1 < len(samples) else end_us
        span_us = enabled_span_us(gate, time_us, next_us)
        observed_us += span_us
        false_us += span_us if value < BOOLEAN_TRUE_THRESHOLD else 0
    return false_us, observed_us


def enabled_span_us(gate, start_us, end_us):
    if gate is None:
        return max(end_us - start_us, 0)
    edges = [start_us] + [time_us for time_us in gate.times_us if start_us < time_us < end_us] + [end_us]
    return sum(later - earlier for earlier, later in zip(edges, edges[1:]) if gate.is_enabled_at(earlier))


def log_end_us(log):
    return max((records[-1][0] for _, records in log.values() if records), default=0)


def connected_keys(log):
    """A radio that was never seen is a robot on a cable or a sim, not a dropout."""
    keys = [name for name in sorted(log) if CONNECTED_KEY_PATTERN.search(name)]
    return [name for name in keys if name != RADIO_KEY or any(values_of(log, name))]


def disconnected_fractions(log, gate):
    end_us = log_end_us(log)
    fractions = {}
    for name in connected_keys(log):
        samples = numeric_series(log, name)
        false_us, observed_us = false_duration_us(samples, gate, end_us) if samples else (0, 0)
        if observed_us > 0:
            fractions[name] = false_us / observed_us
    return fractions


def check_sensor_dropouts(log, gate, problems):
    fractions = disconnected_fractions(log, gate)
    dropped = {name: fraction for name, fraction in fractions.items() if fraction > 0.0}
    print(f"sensor dropouts ({judged_label(gate)} time disconnected):")
    if not dropped:
        print(f"  none of {len(fractions)} Connected keys dropped")
    for name, fraction in dropped.items():
        over_limit = fraction > MAX_DISCONNECTED_FRACTION
        print(f"  {name:<48} {fraction:6.1%}{'  <-- over limit' if over_limit else ''}")
        if over_limit:
            problems.append(f"{name} disconnected {fraction:.1%} of {judged_label(gate)} time")


def check_external_encoders(log, problems):
    keys = [name for name in sorted(log) if DISAGREEMENT_KEY_PATTERN.search(name)]
    if not keys:
        print("external encoder disagreement: no data")
        return
    print("external encoder disagreement (max |value|):")
    for name in keys:
        print(f"  {name:<48} {max(abs(value) for value in values_of(log, name)):8.4f}")
    for name in sorted(log):
        if name.endswith(SKIP_DETECTED_SUFFIX) and any(values_of(log, name)):
            problems.append(f"{name}: belt or chain skip detected")


def output_value(log, key):
    values = values_of(log, key) or values_of(log, REAL_OUTPUTS_PREFIX + key)
    return values[-1] if values else None


def mechanism_positions(log, name):
    for suffix in POSITION_SUFFIXES:
        values = values_of(log, name + suffix)
        if values:
            return values
    return []


def travel_end(log, name, side, cli_travel):
    suffix = TRAVEL_MAXIMUM_SUFFIX if side == "Forward" else TRAVEL_MINIMUM_SUFFIX
    logged = output_value(log, name + suffix)
    if logged is not None and math.isfinite(logged):
        return logged
    ends = cli_travel.get(name)
    return None if ends is None else (ends[1] if side == "Forward" else ends[0])


def came_near_end(positions, end, side, margin):
    return max(positions) >= end - margin if side == "Forward" else min(positions) <= end + margin


def switch_status(log, key, name, side, cli_travel, margin):
    """(line, problem or None) for one hardware limit switch key."""
    triggered = any(values_of(log, key))
    end = travel_end(log, name, side, cli_travel)
    positions = mechanism_positions(log, name)
    if triggered:
        return f"  {key:<48} triggered", None
    if end is None or not positions:
        return f"  {key:<48} never triggered (end of travel unknown: pass --travel {name}=MIN:MAX)", None
    if came_near_end(positions, end, side, margin):
        return (f"  {key:<48} NEVER triggered though {name} reached within {margin:g} of {end:g}",
                f"{key} never triggered while {name} reached its {side.lower()} end")
    return f"  {key:<48} never triggered ({name} never came within {margin:g} of {end:g})", None


def is_fitted(log, name, side):
    """Older logs do not say, so a switch counts as fitted unless the log denies it."""
    return output_value(log, HAS_LIMIT_KEY_FORMAT.format(name=name, side=side)) != 0.0


def check_limit_switches(log, cli_travel, margin, problems):
    matches = [(LIMIT_KEY_PATTERN.match(name), name) for name in sorted(log)]
    switches = [(match.group("name"), match.group("side"), name) for match, name in matches if match]
    switches = [switch for switch in switches if is_fitted(log, switch[0], switch[1])]
    if not switches:
        print("limit switches: no data")
        return
    print("limit switches:")
    for name, side, key in switches:
        line, problem = switch_status(log, key, name, side, cli_travel, margin)
        print(line)
        if problem:
            problems.append(problem)


def check_log(path, cli_travel=None, switch_margin=DEFAULT_SWITCH_MARGIN):
    print(f"== {path}")
    log = read_wpilog(path)
    problems = []
    gate = enabled_gate_of(log)
    print("enabled gating: " + ("on (DriverStation/Enabled)" if gate else "off (no DriverStation/Enabled)"))
    check_overruns(log, gate, problems)
    check_stage_times(log, gate, problems)
    check_brownouts(log, problems)
    check_battery(log, problems)
    check_can(log, problems)
    check_temperatures(log, problems)
    check_sensor_dropouts(log, gate, problems)
    check_external_encoders(log, problems)
    check_limit_switches(log, cli_travel or {}, switch_margin, problems)
    for problem in problems:
        print(f"BREACH: {problem}")
    return problems


def parse_travel(text):
    """NAME=MIN:MAX -> (NAME, (MIN, MAX))."""
    name, ends = text.split("=", 1)
    minimum, maximum = ends.split(":", 1)
    return name, (float(minimum), float(maximum))
