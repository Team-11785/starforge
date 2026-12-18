import math

import numpy as np

MIN_SAMPLES_PER_SIDE = 2


def mean_or_zero(values):
    return float(np.mean(values)) if values.size else 0.0


def welch_t(inside, outside):
    """Welch's t statistic of mean(inside) − mean(outside); 0 when either side is too small."""
    if inside.size < MIN_SAMPLES_PER_SIDE or outside.size < MIN_SAMPLES_PER_SIDE:
        return 0.0
    standard_error = math.sqrt(np.var(inside, ddof=1) / inside.size + np.var(outside, ddof=1) / outside.size)
    difference = float(np.mean(inside) - np.mean(outside))
    return difference / standard_error if standard_error > 0 else 0.0


def contrast_of(values, in_region):
    inside, outside = values[in_region], values[~in_region]
    return mean_or_zero(inside) - mean_or_zero(outside), welch_t(inside, outside)
