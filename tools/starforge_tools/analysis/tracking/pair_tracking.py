from starforge_tools.analysis.resampling import common_grid, held_values_at
from starforge_tools.analysis.tracking.enabled_segments import enabled_mask, enabled_segments
from starforge_tools.analysis.tracking.mechanism_log_report import MechanismLogReport
from starforge_tools.analysis.tracking.step_analysis import analyze_step
from starforge_tools.analysis.tracking.step_detection import detect_steps
from starforge_tools.analysis.tracking.step_summary import summarize_steps


def held_or_none(series, grid_s):
    return None if series is None else held_values_at(series, grid_s)


def segment_step_metrics(grid_s, setpoint, measurement, period_s, settings):
    steps = detect_steps(setpoint, period_s, settings)
    return [analyze_step(grid_s, setpoint, measurement, step, settings) for step in steps]


def step_metrics_of(setpoint_series, measurement_series, settings, enabled_series=None):
    grid_s, period_s = common_grid([setpoint_series, measurement_series], settings.period_s)
    setpoint = held_values_at(setpoint_series, grid_s)
    measurement = held_values_at(measurement_series, grid_s)
    mask = enabled_mask(held_or_none(enabled_series, grid_s))
    metrics = []
    for start, end in enabled_segments(mask, grid_s.size):
        metrics.extend(
            segment_step_metrics(
                grid_s[start:end], setpoint[start:end], measurement[start:end], period_s, settings
            )
        )
    return metrics


def track_pair(mechanism, log_path, setpoint_series, measurement_series, settings, enabled_series=None):
    steps = step_metrics_of(setpoint_series, measurement_series, settings, enabled_series)
    return MechanismLogReport(mechanism, log_path, steps, summarize_steps(steps))
