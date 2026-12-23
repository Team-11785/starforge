import numpy as np

from starforge_tools.analysis.fit.exact_intervals import exact_intervals, has_position_and_velocity
from starforge_tools.analysis.fit.fit_error import FitError
from starforge_tools.analysis.fit.fit_intervals import ONE_LOOP, FitIntervals
from starforge_tools.analysis.fit.fit_samples import FitSamples
from starforge_tools.analysis.fit.fit_settings import DEFAULT_MIN_VELOCITY_FRACTION, VOLTAGE_AT_INTERVAL_END
from starforge_tools.analysis.resampling import common_grid, held_values_at
from starforge_tools.analysis.time_window import inside_any_window


REJECTED_NOT_FINITE = "no data"
REJECTED_OUTSIDE_WINDOWS = "outside windows"
REJECTED_IDLE_VOLTAGE = "idle voltage"
REJECTED_NEAR_REVERSAL = "near reversal"
REJECTED_SLOW = "slow"


def midpoints(values):
    return None if values is None else (values[:-1] + values[1:]) / 2


def motion_from_velocity(velocity_series, grid_s, period_s, derivative):
    velocity = held_values_at(velocity_series, grid_s)
    return midpoints(velocity), derivative.midpoint_derivative(velocity, period_s), derivative.reach_samples


def motion_from_position(position_series, grid_s, period_s, derivative):
    """Position differences are the exact mean velocity of each interval, so no smoothing is
    spent on velocity; only the acceleration is differentiated."""
    velocity = np.diff(held_values_at(position_series, grid_s)) / period_s
    return velocity, derivative.derivative(velocity, period_s), derivative.reach_samples + 1


def interval_voltage(voltage_series, grid_s, settings):
    voltage = held_values_at(voltage_series, grid_s)
    return voltage[1:] if settings.voltage_sample == VOLTAGE_AT_INTERVAL_END else voltage[:-1]


def interval_motion(signals, grid_s, period_s, settings):
    """Velocity and acceleration over each interval between grid samples, and how many samples
    on each side the acceleration depends on."""
    if signals.velocity is not None:
        return motion_from_velocity(signals.velocity, grid_s, period_s, settings.derivative)
    if signals.position is not None:
        return motion_from_position(signals.position, grid_s, period_s, settings.derivative)
    raise FitError("a velocity or a position key is required")


def interval_angle(signals, grid_s, settings):
    if not settings.gravity.needs_angle:
        return None
    angle_series = signals.angle or signals.position
    if angle_series is None:
        raise FitError(f"gravity model '{settings.gravity.name}' needs an angle key")
    return midpoints(held_values_at(angle_series, grid_s))


def away_from_reversals(velocity, reach_samples):
    """kS flips sign when the velocity does, so acceleration jumps there; any derivative whose
    window spans that jump is smeared, and those samples are dropped."""
    signs = np.sign(velocity)
    reversal_indices = np.flatnonzero(signs[1:] != signs[:-1])
    mask = np.ones(velocity.shape, dtype=bool)
    for index in reversal_indices:
        mask[max(0, index - reach_samples) : index + reach_samples + 2] = False
    return mask


def finite_mask(*arrays):
    mask = np.ones(arrays[0].shape, dtype=bool)
    for array in arrays:
        if array is not None:
            mask &= np.isfinite(array)
    return mask


def resolved_min_velocity(velocity, candidate_mask, settings):
    if settings.min_velocity is not None:
        return settings.min_velocity
    candidates = np.abs(velocity[candidate_mask])
    return DEFAULT_MIN_VELOCITY_FRACTION * float(candidates.max()) if candidates.size else 0.0


def grid_intervals(signals, settings):
    """One interval per loop on an even time grid, with a smoothed derivative."""
    grid_s, period_s = common_grid(signals.present(), settings.period_s)
    velocity, acceleration, reach_samples = interval_motion(signals, grid_s, period_s, settings)
    return FitIntervals(
        starts_s=grid_s[:-1],
        ends_s=grid_s[:-1] + period_s,
        voltage=interval_voltage(signals.voltage, grid_s, settings),
        velocity=velocity,
        slowest=np.abs(velocity),
        acceleration=acceleration,
        angle_rad=interval_angle(signals, grid_s, settings),
        reach_samples=reach_samples,
    )


def inside_windows(intervals, windows):
    """A stretch of several loops must lie inside its window whole: before a voltage test the motor
    controller was changing the voltage within each loop, which the log does not show."""
    if intervals.loops_shared == ONE_LOOP or not windows:
        return inside_any_window(intervals.middles_s, windows)
    return np.logical_or.reduce(
        [window.contains(intervals.starts_s) & window.contains(intervals.ends_s) for window in windows])


def rejection_masks(intervals, settings):
    """Ordered reasons to drop a sample; each sample is counted under the first reason it fails."""
    velocity = intervals.velocity
    masks = {
        REJECTED_NOT_FINITE: finite_mask(intervals.voltage, velocity, intervals.acceleration, intervals.angle_rad),
        REJECTED_OUTSIDE_WINDOWS: inside_windows(intervals, settings.windows),
        REJECTED_IDLE_VOLTAGE: np.abs(intervals.voltage) >= settings.min_abs_voltage,
        REJECTED_NEAR_REVERSAL: away_from_reversals(velocity, intervals.reach_samples),
    }
    candidates = np.logical_and.reduce(list(masks.values()))
    min_velocity = resolved_min_velocity(velocity, candidates, settings)
    masks[REJECTED_SLOW] = intervals.slowest >= min_velocity
    return masks, min_velocity


def rejection_counts(masks):
    kept_so_far = np.ones(next(iter(masks.values())).shape, dtype=bool)
    counts = {}
    for reason, mask in masks.items():
        counts[reason] = int(np.sum(kept_so_far & ~mask))
        kept_so_far &= mask
    return counts, kept_so_far


def prepare_fit_samples(signals, settings):
    """Cuts the log into intervals and drops the unusable ones.

    Voltage is held for a whole loop (zero-order hold), so each interval between samples is
    paired with the voltage that drove it and with its mean velocity and acceleration. Pairing
    voltage with motion at the same sample instead lags by half a loop and biases kS and kA.
    """
    cut = exact_intervals if has_position_and_velocity(signals) else grid_intervals
    intervals = cut(signals, settings)
    masks, min_velocity = rejection_masks(intervals, settings)
    rejections, keep = rejection_counts(masks)
    return FitSamples(
        times_s=intervals.middles_s[keep],
        voltage=intervals.voltage[keep],
        velocity=intervals.velocity[keep],
        acceleration=intervals.acceleration[keep],
        angle_rad=None if intervals.angle_rad is None else intervals.angle_rad[keep],
        rejections=rejections,
        min_velocity=min_velocity,
        loops_shared=intervals.loops_shared,
    )
