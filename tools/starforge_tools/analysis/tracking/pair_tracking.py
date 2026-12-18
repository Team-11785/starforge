from starforge_tools.analysis.resampling import common_grid, held_values_at
from starforge_tools.analysis.tracking.mechanism_log_report import MechanismLogReport
from starforge_tools.analysis.tracking.step_analysis import analyze_step
from starforge_tools.analysis.tracking.step_detection import detect_steps
from starforge_tools.analysis.tracking.step_summary import summarize_steps


def step_metrics_of(setpoint_series, measurement_series, settings):
    grid_s, period_s = common_grid([setpoint_series, measurement_series], settings.period_s)
    setpoint = held_values_at(setpoint_series, grid_s)
    measurement = held_values_at(measurement_series, grid_s)
    steps = detect_steps(setpoint, period_s, settings)
    return [analyze_step(grid_s, setpoint, measurement, step, settings) for step in steps]


def track_pair(mechanism, log_path, setpoint_series, measurement_series, settings):
    steps = step_metrics_of(setpoint_series, measurement_series, settings)
    return MechanismLogReport(mechanism, log_path, steps, summarize_steps(steps))
