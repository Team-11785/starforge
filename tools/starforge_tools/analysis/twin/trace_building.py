import numpy as np

from starforge_tools.analysis.fit.sample_preparation import interval_voltage
from starforge_tools.analysis.resampling import common_grid, held_values_at
from starforge_tools.analysis.time_window import inside_any_window
from starforge_tools.analysis.tracking.enabled_segments import enabled_mask
from starforge_tools.analysis.twin.twin_trace import TwinTrace


def optional_held(series, grid_s):
    return None if series is None else held_values_at(series, grid_s)


def sample_enabled(signals, grid_s, settings):
    if settings.include_disabled or signals.enabled is None:
        return np.ones(grid_s.shape, dtype=bool)
    return enabled_mask(held_values_at(signals.enabled, grid_s))


def finite_samples(*arrays):
    mask = np.ones(arrays[0].shape, dtype=bool)
    for array in arrays:
        if array is not None:
            mask &= np.isfinite(array)
    return mask


def counted_intervals(sample_ok, interval_volts, grid_s, settings):
    """An interval counts when both ends are enabled with data, its voltage is known, and it
    lies inside the requested time windows."""
    interval_times_s = grid_s[:-1] + np.diff(grid_s) / 2
    return (sample_ok[:-1] & sample_ok[1:] & np.isfinite(interval_volts)
            & inside_any_window(interval_times_s, settings.windows))


def interval_battery(signals, grid_s, settings):
    if signals.battery is None:
        return None
    return interval_voltage(signals.battery, grid_s, settings)


def build_trace(signals, settings):
    grid_s, period_s = common_grid(signals.motion_series(), settings.period_s)
    velocities = held_values_at(signals.velocity, grid_s)
    positions = optional_held(signals.position, grid_s)
    volts = interval_voltage(signals.voltage, grid_s, settings)
    sample_ok = sample_enabled(signals, grid_s, settings) & finite_samples(velocities, positions)
    return TwinTrace(
        times_s=grid_s,
        period_s=period_s,
        positions=positions,
        velocities=velocities,
        interval_volts=volts,
        interval_counted=counted_intervals(sample_ok, volts, grid_s, settings),
        interval_battery_volts=interval_battery(signals, grid_s, settings),
    )
