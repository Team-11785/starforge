from dataclasses import replace

import numpy as np

from starforge_tools.analysis.derivatives.savitzky_golay import SavitzkyGolay
from starforge_tools.analysis.tracking.differences.wrapped_angle_difference import WrappedAngleDifference
from starforge_tools.analysis.twin.error_metrics import collect_errors, summarize, window_errors
from starforge_tools.analysis.twin.hints.hint_catalog import default_hint_rules, hinted, with_hints
from starforge_tools.analysis.twin.regions.overall_drift import overall_drift
from starforge_tools.analysis.twin.regions.region_analysis import region_stats
from starforge_tools.analysis.twin.regions.region_catalog import default_binnings
from starforge_tools.analysis.twin.regions.region_context import RegionContext
from starforge_tools.analysis.twin.rollout import roll_out, substeps_per_interval
from starforge_tools.analysis.twin.twin_result import TwinResult

MIN_PREDICTED_SAMPLES = 2


def sampled_positions(trace, errors):
    return None if trace.positions is None else trace.positions[errors.sample_indices]


def binnable_position(trace, errors, settings):
    if isinstance(settings.difference, WrappedAngleDifference):
        return None
    return sampled_positions(trace, errors)


def up_signs(model, positions, count):
    """+1 where gravity pulls toward −, so pushing + is pushing up; +1 without gravity."""
    loads = None if positions is None else model.gravity.column(positions, count)
    if loads is None:
        return np.ones(count)
    return np.where(np.asarray(loads) >= 0, 1.0, -1.0)


def region_context(model, trace, errors, settings):
    acceleration = SavitzkyGolay().derivative(trace.velocities, trace.period_s)
    return RegionContext(
        velocity=trace.velocities[errors.sample_indices],
        acceleration=acceleration[errors.sample_indices],
        position=binnable_position(trace, errors, settings),
        volts=trace.interval_volts[errors.sample_indices - 1],
        gravity_name=model.gravity.name,
        up_sign=up_signs(model, sampled_positions(trace, errors), errors.count),
    )


def horizon_errors_at(local_errors, horizon_errors, sample_count):
    """The horizon rollout's velocity error at the one-step samples (NaN where the horizon
    rollout restarted)."""
    full = np.full(sample_count, np.nan)
    full[horizon_errors.sample_indices] = horizon_errors.velocity_error
    return replace(local_errors, velocity_error=full[local_errors.sample_indices])


def one_step_errors(model, trace, settings):
    """Every sample predicted one log period ahead from the measured state: the local mismatch
    at that operating point, not smeared by the error carried over from earlier in a horizon."""
    one_step = replace(settings, horizon_s=trace.period_s)
    return collect_errors(roll_out(model, trace, one_step), trace, settings.difference)


def horizon_rollout(model, trace, settings):
    windows = roll_out(model, trace, settings)
    if not windows:
        raise ValueError("no enabled samples to roll out (is the robot ever enabled in the --window?)")
    errors = collect_errors(windows, trace, settings.difference)
    if errors.count < MIN_PREDICTED_SAMPLES:
        raise ValueError(f"only {errors.count} predicted samples; use a longer log or --horizon")
    return windows, errors


def check_twin(model, trace, settings, binnings=None, hint_rules=None):
    """Rolls the model forward over every enabled horizon to measure how far it misses, then
    predicts one step at a time to find where."""
    binnings = binnings or default_binnings()
    hint_rules = hint_rules or default_hint_rules()
    windows, errors = horizon_rollout(model, trace, settings)
    local_errors = horizon_errors_at(one_step_errors(model, trace, settings), errors, trace.times_s.size)
    context = region_context(model, trace, local_errors, settings)
    overall = overall_drift(local_errors, context)
    per_window = window_errors(windows, trace, settings.difference)
    return TwinResult(
        gains=model.gains(),
        gravity=model.gravity.name,
        substeps=substeps_per_interval(model, trace.period_s, settings.min_substeps),
        metrics=summarize(windows, trace, errors, per_window),
        windows=per_window,
        overall=hinted(overall, model.gravity.name, hint_rules),
        regions=with_hints(region_stats(local_errors, context, binnings), model.gravity.name, hint_rules),
        rollout=windows,
    )
