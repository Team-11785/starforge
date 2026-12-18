import numpy as np

from starforge_tools.analysis.twin.regions.drift_contrast import contrast_of, mean_or_zero
from starforge_tools.analysis.twin.regions.region_binning import UNBINNED
from starforge_tools.analysis.twin.regions.region_stat import FRAME_GRAVITY, FRAME_MOTION, RegionStat

MIN_REGION_SAMPLES = 10
SIGNIFICANT_T = 4.0
SIGNIFICANT_SCORE = 0.03
SCORE_DECIMALS = 9
TINY_ACCELERATION = 1e-9


def nan_rms(values):
    finite = values[np.isfinite(values)]
    return float(np.sqrt(np.mean(np.square(finite)))) if finite.size else 0.0


def reference_acceleration(context):
    return max(float(np.sqrt(np.mean(np.square(context.acceleration)))), TINY_ACCELERATION)


def motion_signs(context):
    """The direction of travel; for a mechanism standing still, the direction it is pushed."""
    return np.where(context.velocity != 0, np.sign(context.velocity), np.sign(context.volts))


def frame_drifts(errors, context):
    return {
        FRAME_MOTION: errors.drift_rate * motion_signs(context),
        FRAME_GRAVITY: errors.drift_rate * context.up_sign,
    }


def explained_share(values, labels):
    """η²: the share of the variance of values explained by the label groups' means (samples a
    binning leaves out form one more group)."""
    total = float(np.sum(np.square(values - values.mean()))) if values.size else 0.0
    if total <= 0:
        return 0.0
    between = sum(
        np.sum(labels == label) * (values[labels == label].mean() - values.mean()) ** 2 for label in set(labels.tolist())
    )
    return float(between) / total


def best_frame(binning, labels, drifts):
    shares = {frame: explained_share(drifts[frame], labels) for frame in binning.frames}
    frame = max(shares, key=shares.get)
    return frame, shares[frame]


def is_significant(count, contrast_t, score):
    return count >= MIN_REGION_SAMPLES and abs(contrast_t) >= SIGNIFICANT_T and score >= SIGNIFICANT_SCORE


def worse_than_rest(region_mean, contrast):
    """The region carries the mismatch further than the rest does, rather than being a calmer
    corner of a mismatch that is everywhere (a sim fast at every speed is least fast when slow)."""
    return region_mean * contrast > 0


def region_stat(binning_name, label, in_region, frame, explained, errors, drifts, reference):
    contrast, contrast_t = contrast_of(drifts[frame], in_region)
    score = abs(contrast) / reference
    count = int(np.sum(in_region))
    region_mean = mean_or_zero(drifts[frame][in_region])
    return RegionStat(
        binning=binning_name,
        label=str(label),
        sample_count=count,
        velocity_error_rms=nan_rms(errors.velocity_error[in_region]),
        drift_along_motion=mean_or_zero(drifts[FRAME_MOTION][in_region]),
        drift_against_gravity=mean_or_zero(drifts[FRAME_GRAVITY][in_region]),
        frame=frame,
        contrast=contrast,
        contrast_t=contrast_t,
        score=score,
        explained=explained,
        significant=is_significant(count, contrast_t, score) and worse_than_rest(region_mean, contrast),
    )


def binning_stats(binning, errors, context, drifts, reference):
    labels = binning.labels(context)
    frame, explained = best_frame(binning, labels, drifts)
    return [
        region_stat(binning.name, label, labels == label, frame, explained, errors, drifts, reference)
        for label in sorted(set(labels.tolist()) - {UNBINNED})
    ]


def ranking_key(stat):
    return stat.significant, stat.explained, round(stat.score, SCORE_DECIMALS), -stat.sample_count


def region_stats(errors, context, binnings):
    """Every region of every binning that applies; significant first, then by how much of the
    mismatch their binning explains, then by size of the mismatch. A two-way split mirrors its
    contrast, so the smaller (more specific) side wins the tie."""
    drifts = frame_drifts(errors, context)
    reference = reference_acceleration(context)
    stats = [
        stat
        for binning in binnings
        if binning.applies_to(context)
        for stat in binning_stats(binning, errors, context, drifts, reference)
    ]
    return sorted(stats, key=ranking_key, reverse=True)


def worst_per_binning(stats):
    """The first (worst) significant region of each binning, in the given order."""
    seen, worst = set(), []
    for stat in stats:
        if stat.significant and stat.binning not in seen:
            seen.add(stat.binning)
            worst.append(stat)
    return worst
