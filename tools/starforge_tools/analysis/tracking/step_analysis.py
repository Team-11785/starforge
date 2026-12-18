import numpy as np

from starforge_tools.analysis.tracking.step_metrics import StepMetrics
from starforge_tools.analysis.tracking.tracking_settings import DEFAULT_TOLERANCE_FRACTION_OF_STEP


def first_time_reaching(progress, fraction, elapsed_s):
    reached = np.flatnonzero(progress >= fraction)
    return float(elapsed_s[reached[0]]) if reached.size else None


def rise_time(progress, elapsed_s, settings):
    low = first_time_reaching(progress, settings.rise_low_fraction, elapsed_s)
    high = first_time_reaching(progress, settings.rise_high_fraction, elapsed_s)
    return None if low is None or high is None else high - low


def settle_time(error, tolerance, elapsed_s):
    """Time after which |error| stays inside the band until the segment ends."""
    outside = np.flatnonzero(np.abs(error) > tolerance)
    if outside.size == 0:
        return 0.0
    if outside[-1] == error.size - 1:
        return None
    return float(elapsed_s[outside[-1] + 1])


def steady_state_error(error, settings):
    tail_count = max(1, int(round(error.size * settings.steady_state_fraction)))
    return float(np.mean(error[-tail_count:]))


def measurement_before(measurement, step):
    return measurement[max(step.start_index - 1, 0)]


def analyze_step(times_s, setpoint, measurement, step, settings):
    """Progress is how far the measurement has moved toward the target: 0 just before the
    setpoint jumped and 1 on target. Measuring from where the mechanism really was (not the old
    setpoint) keeps steps that interrupt an unfinished move honest."""
    window = slice(step.start_index, step.end_index)
    elapsed_s = times_s[window] - times_s[step.start_index]
    rule = settings.difference
    size = float(rule.difference(step.target, measurement_before(measurement, step)))
    error = rule.difference(setpoint[window], measurement[window])
    progress = 1.0 - rule.difference(step.target, measurement[window]) / size if size else np.ones(elapsed_s.size)
    tolerance = settings.tolerance if settings.tolerance is not None else DEFAULT_TOLERANCE_FRACTION_OF_STEP * abs(size)
    return StepMetrics(
        start_s=float(times_s[step.start_index]),
        size=size,
        rise_time_s=rise_time(progress, elapsed_s, settings),
        settle_time_s=settle_time(error, tolerance, elapsed_s),
        overshoot_fraction=max(0.0, float(np.max(progress)) - 1.0),
        steady_state_error=steady_state_error(error, settings),
    )
