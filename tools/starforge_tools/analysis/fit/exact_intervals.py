"""Intervals for a log with both position and velocity, where the averages need no smoothing.

Averaged over any stretch, volts = kS + kV * mean velocity + kA * mean acceleration holds exactly,
however fast the mechanism answers: the position change gives the first mean and the velocity change
the second. So kA is right even for a mechanism that gets to speed within one robot loop, which a
smoothed derivative hides. Several loops per stretch divide the sensor noise.
"""
import numpy as np

from starforge_tools.analysis.fit.fit_intervals import FitIntervals
from starforge_tools.analysis.fit.fit_settings import VOLTAGE_AT_INTERVAL_END
from starforge_tools.analysis.resampling import held_values_at, loop_period_of

LOOPS_PER_INTERVAL = 8
SAME_LOOP_SHARE_OF_PERIOD = 0.25


def has_position_and_velocity(signals):
    return signals.velocity is not None and signals.position is not None


def logged_loop_times(series_list, period_s):
    """When the robot's loops ran, from the moments anything changed. Reading values there, instead
    of on an even grid, never puts two loops of motion into one step."""
    times_s = np.unique(np.concatenate([series.times_s for series in series_list]))
    start_s = max(series.times_s[0] for series in series_list)
    times_s = times_s[times_s >= start_s]
    last_of_loop = np.append(np.diff(times_s) > SAME_LOOP_SHARE_OF_PERIOD * period_s, True)
    return times_s[last_of_loop]


def change_over(values, loops):
    return values[loops:] - values[:-loops]


def time_weighted_mean(loop_values, loop_seconds, loops):
    totals = np.concatenate([[0.0], np.cumsum(loop_values * loop_seconds)])
    return change_over(totals, loops) / np.convolve(loop_seconds, np.ones(loops), mode="valid")


def lowest_over(loop_values, loops):
    return np.lib.stride_tricks.sliding_window_view(loop_values, loops).min(axis=1)


def exact_intervals(signals, settings):
    period_s = settings.period_s or loop_period_of(signals.velocity)
    times_s = logged_loop_times(signals.present(), period_s)
    loops = min(LOOPS_PER_INTERVAL, max(times_s.size - 1, 1))
    loop_seconds = np.diff(times_s)
    volts = held_values_at(signals.voltage, times_s)
    position = held_values_at(signals.position, times_s)
    seconds = change_over(times_s, loops)
    loop_volts = volts[1:] if settings.voltage_sample == VOLTAGE_AT_INTERVAL_END else volts[:-1]
    return FitIntervals(
        starts_s=times_s[:-loops],
        ends_s=times_s[loops:],
        voltage=time_weighted_mean(loop_volts, loop_seconds, loops),
        velocity=change_over(position, loops) / seconds,
        slowest=lowest_over(np.abs(np.diff(position)) / loop_seconds, loops),
        acceleration=change_over(held_values_at(signals.velocity, times_s), loops) / seconds,
        angle_rad=mean_angle(signals, times_s, loop_seconds, loops, settings),
        reach_samples=loops,
        loops_shared=loops,
    )


def mean_angle(signals, times_s, loop_seconds, loops, settings):
    if not settings.gravity.needs_angle:
        return None
    angles = held_values_at(signals.angle or signals.position, times_s)
    return time_weighted_mean((angles[:-1] + angles[1:]) / 2, loop_seconds, loops)
