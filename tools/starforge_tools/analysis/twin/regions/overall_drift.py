import math

import numpy as np

from starforge_tools.analysis.twin.hints.overall_rule import OVERALL_BINNING
from starforge_tools.analysis.twin.regions.region_analysis import (
    MIN_REGION_SAMPLES,
    frame_drifts,
    is_significant,
    nan_rms,
    reference_acceleration,
)
from starforge_tools.analysis.twin.regions.region_stat import FRAME_GRAVITY, FRAME_MOTION, RegionStat

ALL_SAMPLES = "all samples"
NO_SHARE = 0.0


def one_sample_t(values):
    if values.size < MIN_REGION_SAMPLES:
        return 0.0
    standard_error = float(np.std(values, ddof=1)) / math.sqrt(values.size)
    return float(np.mean(values)) / standard_error if standard_error > 0 else 0.0


def overall_frame(t_by_frame, gravity_name):
    if gravity_name != "none" and abs(t_by_frame[FRAME_GRAVITY]) > abs(t_by_frame[FRAME_MOTION]):
        return FRAME_GRAVITY
    return FRAME_MOTION


def overall_drift(errors, context):
    """The drift every sample shares: is the sim fast/slow (motion frame) or pushed up/down
    (gravity frame) everywhere?"""
    drifts = frame_drifts(errors, context)
    t_by_frame = {frame: one_sample_t(values) for frame, values in drifts.items()}
    frame = overall_frame(t_by_frame, context.gravity_name)
    mean_drift = float(np.mean(drifts[frame]))
    score = abs(mean_drift) / reference_acceleration(context)
    return RegionStat(
        binning=OVERALL_BINNING,
        label=ALL_SAMPLES,
        sample_count=errors.count,
        velocity_error_rms=nan_rms(errors.velocity_error),
        drift_along_motion=float(np.mean(drifts[FRAME_MOTION])),
        drift_against_gravity=float(np.mean(drifts[FRAME_GRAVITY])),
        frame=frame,
        contrast=mean_drift,
        contrast_t=t_by_frame[frame],
        score=score,
        explained=NO_SHARE,
        significant=is_significant(errors.count, t_by_frame[frame], score),
    )
