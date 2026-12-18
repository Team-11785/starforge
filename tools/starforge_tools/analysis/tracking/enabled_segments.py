import numpy as np

ENABLED_THRESHOLD = 0.5


def enabled_mask(enabled_values):
    """True where the robot was enabled; a robot without an enabled signal counts as always enabled."""
    if enabled_values is None:
        return None
    return np.nan_to_num(enabled_values, nan=0.0) > ENABLED_THRESHOLD


def enabled_segments(mask, sample_count):
    """Index ranges [start, end) of consecutive enabled samples.

    A disabled robot is not following its setpoint, so steps are only graded inside these ranges.
    """
    if mask is None:
        return [(0, sample_count)]
    edges = np.flatnonzero(np.diff(mask.astype(np.int8))) + 1
    bounds = np.concatenate(([0], edges, [sample_count]))
    return [(int(start), int(end)) for start, end in zip(bounds[:-1], bounds[1:]) if mask[start]]
