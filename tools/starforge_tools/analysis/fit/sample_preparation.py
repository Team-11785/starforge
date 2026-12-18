import numpy as np

from starforge_tools.analysis.fit.fit_error import FitError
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


def rejection_masks(interval_times_s, voltage, velocity, acceleration, angle, reach_samples, settings):
    """Ordered reasons to drop a sample; each sample is counted under the first reason it fails."""
    masks = {
        REJECTED_NOT_FINITE: finite_mask(voltage, velocity, acceleration, angle),
        REJECTED_OUTSIDE_WINDOWS: inside_any_window(interval_times_s, settings.windows),
        REJECTED_IDLE_VOLTAGE: np.abs(voltage) >= settings.min_abs_voltage,
        REJECTED_NEAR_REVERSAL: away_from_reversals(velocity, reach_samples),
    }
    candidates = np.logical_and.reduce(list(masks.values()))
    min_velocity = resolved_min_velocity(velocity, candidates, settings)
    masks[REJECTED_SLOW] = np.abs(velocity) >= min_velocity
    return masks, min_velocity


def rejection_counts(masks):
    kept_so_far = np.ones(next(iter(masks.values())).shape, dtype=bool)
    counts = {}
    for reason, mask in masks.items():
        counts[reason] = int(np.sum(kept_so_far & ~mask))
        kept_so_far &= mask
    return counts, kept_so_far


def prepare_fit_samples(signals, settings):
    """Puts every signal on one uniform grid, differentiates, then drops unusable samples.

    Voltage is held for a whole loop (zero-order hold), so each interval between samples is
    paired with the voltage that drove it and with its mean velocity and acceleration. Pairing
    voltage with motion at the same sample instead lags by half a loop and biases kS and kA.
    """
    grid_s, period_s = common_grid(signals.present(), settings.period_s)
    voltage = interval_voltage(signals.voltage, grid_s, settings)
    velocity, acceleration, reach_samples = interval_motion(signals, grid_s, period_s, settings)
    angle = interval_angle(signals, grid_s, settings)
    interval_times_s = grid_s[:-1] + period_s / 2
    masks, min_velocity = rejection_masks(interval_times_s, voltage, velocity, acceleration, angle,
                                          reach_samples, settings)
    rejections, keep = rejection_counts(masks)
    return FitSamples(
        times_s=interval_times_s[keep],
        voltage=voltage[keep],
        velocity=velocity[keep],
        acceleration=acceleration[keep],
        angle_rad=None if angle is None else angle[keep],
        rejections=rejections,
        min_velocity=min_velocity,
    )
