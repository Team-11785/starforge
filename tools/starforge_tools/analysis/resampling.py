import numpy as np

DEFAULT_LOOP_PERIOD_S = 0.02


def held_values_at(series, times_s):
    """Sample-and-hold: the last logged value at or before each time (NaN before the first).

    AdvantageKit only logs a value when it changes, so holding is the faithful reconstruction.
    """
    indices = np.searchsorted(series.times_s, times_s, side="right") - 1
    held = series.values[np.clip(indices, 0, None)].astype(float)
    held[indices < 0] = np.nan
    return held


def loop_period_of(series):
    if series.times_s.size < 2:
        return DEFAULT_LOOP_PERIOD_S
    steps = np.diff(series.times_s)
    positive_steps = steps[steps > 0]
    return float(np.median(positive_steps)) if positive_steps.size else DEFAULT_LOOP_PERIOD_S


def uniform_grid(start_s, end_s, period_s):
    count = int(np.floor((end_s - start_s) / period_s)) + 1
    return start_s + period_s * np.arange(max(count, 0))


def held_span(series_list):
    """From the first time every series has a value to the last logged sample of any series.

    A series that stops changing keeps its last value, so it stays valid until the log ends.
    """
    start_s = max(float(series.times_s[0]) for series in series_list)
    end_s = max(float(series.times_s[-1]) for series in series_list)
    return start_s, end_s


def common_grid(series_list, period_s=None):
    """A uniform time grid from the first shared sample to the end of the log."""
    chosen_period = period_s or min(loop_period_of(series) for series in series_list)
    start_s, end_s = held_span(series_list)
    return uniform_grid(start_s, end_s, chosen_period), chosen_period
