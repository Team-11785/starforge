import numpy as np

from starforge_tools.analysis.twin.regions.region_binning import RegionBinning, banded
from starforge_tools.analysis.twin.regions.region_stat import FRAME_GRAVITY, FRAME_MOTION

LOWER_THIRD = 1 / 3
UPPER_THIRD = 2 / 3
ELEVATOR_GRAVITY = "elevator"
HEIGHT_BAND_NAMES = ("bottom third", "middle third", "top third")
POSITION_BAND_NAMES = ("low third", "middle third", "high third")


class PositionBands(RegionBinning):
    """Three equal slices of the travel; heights for an elevator. Skipped for wrapped angles and
    arms (ArmAngleZones bins those)."""

    name = "position"
    frames = (FRAME_GRAVITY, FRAME_MOTION)

    def applies_to(self, context):
        return context.position is not None and context.gravity_name in ("none", ELEVATOR_GRAVITY)

    def labels(self, context):
        low, high = float(np.min(context.position)), float(np.max(context.position))
        travel = high - low
        fractions = (context.position - low) / travel if travel > 0 else np.zeros(context.position.shape)
        names = HEIGHT_BAND_NAMES if context.gravity_name == ELEVATOR_GRAVITY else POSITION_BAND_NAMES
        return banded(fractions, LOWER_THIRD, UPPER_THIRD, names)
