import numpy as np

from starforge_tools.analysis.twin.twin_errors import TwinErrors
from starforge_tools.analysis.twin.twin_metrics import TwinMetrics
from starforge_tools.analysis.twin.window_error import WindowError

MOVING_FRACTION_OF_TOP_SPEED = 0.05


def rms(values):
    return float(np.sqrt(np.mean(np.square(values)))) if values.size else 0.0


def max_abs(values):
    return float(np.max(np.abs(values))) if values.size else 0.0


def optional_metric(metric, values):
    return None if values is None else metric(values)


def window_position_error(window, trace, difference):
    if trace.positions is None:
        return None
    measured = trace.positions[window.start : window.end + 1]
    return np.asarray(difference.difference(window.positions, measured))[1:]


def window_velocity_error(window, trace):
    return (window.velocities - trace.velocities[window.start : window.end + 1])[1:]


def collect_errors(windows, trace, difference):
    """Concatenates every window's errors; the first sample of each window is the reset point."""
    position_parts, velocity_parts, drift_parts, index_parts, id_parts = [], [], [], [], []
    for window_id, window in enumerate(windows):
        velocity_error = window_velocity_error(window, trace)
        velocity_parts.append(velocity_error)
        drift_parts.append(np.diff(velocity_error, prepend=0.0) / trace.period_s)
        position_parts.append(window_position_error(window, trace, difference))
        index_parts.append(window.sample_indices[1:])
        id_parts.append(np.full(velocity_error.size, window_id))
    return TwinErrors(
        sample_indices=np.concatenate(index_parts).astype(int),
        window_ids=np.concatenate(id_parts).astype(int),
        position_error=None if trace.positions is None else np.concatenate(position_parts),
        velocity_error=np.concatenate(velocity_parts),
        drift_rate=np.concatenate(drift_parts),
    )


def window_errors(windows, trace, difference):
    return [window_error(window, trace, difference) for window in windows]


def window_error(window, trace, difference):
    position_error = window_position_error(window, trace, difference)
    velocity_error = window_velocity_error(window, trace)
    return WindowError(
        start_s=float(trace.times_s[window.start]),
        end_s=float(trace.times_s[window.end]),
        position_rms=optional_metric(rms, position_error),
        position_max=optional_metric(max_abs, position_error),
        velocity_rms=rms(velocity_error),
        velocity_max=max_abs(velocity_error),
    )


def predicted_velocities(windows):
    return np.concatenate([window.velocities[1:] for window in windows])


def speed_bias(windows, trace, errors):
    measured = trace.velocities[errors.sample_indices]
    predicted = predicted_velocities(windows)
    moving = (np.abs(measured) >= MOVING_FRACTION_OF_TOP_SPEED * max_abs(measured)) & (measured != 0)
    if not np.any(moving):
        return 0.0, 0.0
    bias = float(np.mean(np.abs(predicted[moving]) - np.abs(measured[moving])))
    return bias, bias / float(np.mean(np.abs(measured[moving])))


def summarize(windows, trace, errors, per_window):
    worst = max(per_window, key=lambda window: window.velocity_rms)
    bias, bias_fraction = speed_bias(windows, trace, errors)
    return TwinMetrics(
        window_count=len(windows),
        sample_count=errors.count,
        position_rms=optional_metric(rms, errors.position_error),
        position_max=optional_metric(max_abs, errors.position_error),
        velocity_rms=rms(errors.velocity_error),
        velocity_max=max_abs(errors.velocity_error),
        worst_window_velocity_rms=worst.velocity_rms,
        worst_window_start_s=worst.start_s,
        speed_bias=bias,
        speed_bias_fraction=bias_fraction,
    )
