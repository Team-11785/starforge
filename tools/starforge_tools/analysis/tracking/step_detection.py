import numpy as np

from starforge_tools.analysis.tracking.setpoint_step import SetpointStep
from starforge_tools.analysis.tracking.tracking_settings import DEFAULT_MIN_STEP_FRACTION_OF_RANGE


def resolved_min_step(setpoint, settings):
    if settings.min_step is not None:
        return settings.min_step
    finite = setpoint[np.isfinite(setpoint)]
    return DEFAULT_MIN_STEP_FRACTION_OF_RANGE * settings.difference.span(finite) if finite.size else np.inf


def jump_indices(setpoint, settings):
    """Grid indices where the setpoint moves by at least the minimum step in one sample."""
    jumps = np.abs(settings.difference.difference(setpoint[1:], setpoint[:-1]))
    threshold = resolved_min_step(setpoint, settings)
    return (np.flatnonzero(np.nan_to_num(jumps) >= max(threshold, np.finfo(float).tiny)) + 1).tolist()


def detect_steps(setpoint, period_s, settings):
    """Splits the grid at each jump; segments shorter than min_segment_s are too short to judge."""
    starts = jump_indices(setpoint, settings)
    ends = starts[1:] + [setpoint.size]
    min_samples = int(np.ceil(settings.min_segment_s / period_s))
    return [
        SetpointStep(start, end, float(setpoint[start]))
        for start, end in zip(starts, ends)
        if end - start >= min_samples
    ]
