from starforge_tools.analysis.trend.match_health import MatchHealth
from starforge_tools.analysis.trend.metric_kind import (
    DISCONNECTED,
    HOTTEST,
    LOWEST_BATTERY,
    MEAN_CURRENT,
    SLOW_LOOPS,
)
from starforge_tools.cli.health_report import (
    BATTERY_KEY,
    FULL_CYCLE_KEY,
    LOOP_PERIOD_MS,
    disconnected_fractions,
    enabled_gate_of,
    enabled_span_us,
    judged_values,
    log_end_us,
    temperature_maxima,
)
from starforge_tools.io.match_label import match_label
from starforge_tools.io.wpilog_reader import numeric_series, read_wpilog

CURRENT_SUFFIX = "CurrentAmps"
WHOLE_ROBOT = "robot"


def lowest_battery(log, gate):
    volts = judged_values(gate, numeric_series(log, BATTERY_KEY))
    return {(LOWEST_BATTERY, WHOLE_ROBOT): min(volts)} if volts else {}


def slow_loop_share(log, gate):
    cycles = judged_values(gate, numeric_series(log, FULL_CYCLE_KEY))
    slow = sum(cycle > LOOP_PERIOD_MS for cycle in cycles)
    return {(SLOW_LOOPS, WHOLE_ROBOT): slow / len(cycles)} if cycles else {}


def mean_size(samples, gate, end_us):
    """The mean of |value| over enabled time. Weighted by time, because logs hold only changes."""
    total = observed_us = 0
    next_times = [time_us for time_us, _ in samples[1:]] + [end_us]
    for (time_us, value), next_us in zip(samples, next_times):
        span_us = enabled_span_us(gate, time_us, next_us)
        total += abs(value) * span_us
        observed_us += span_us
    return total / observed_us if observed_us else None


def mean_currents(log, gate):
    end_us = log_end_us(log)
    means = {name: mean_size(numeric_series(log, name), gate, end_us)
             for name in sorted(log) if name.endswith(CURRENT_SUFFIX)}
    return {(MEAN_CURRENT, name): mean for name, mean in means.items() if mean is not None}


def read_match_health(path):
    log = read_wpilog(path)
    gate = enabled_gate_of(log)
    return MatchHealth(match_label(log, path), {
        **lowest_battery(log, gate),
        **slow_loop_share(log, gate),
        **{(HOTTEST, name): hottest for name, hottest in temperature_maxima(log).items()},
        **{(DISCONNECTED, name): share for name, share in disconnected_fractions(log, gate).items()},
        **mean_currents(log, gate),
    })
