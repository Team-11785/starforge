import numpy as np

from starforge_tools.analysis.twin.regions.region_binning import UNBINNED, RegionBinning, fraction_of_largest

MOVING_FRACTION_OF_TOP_SPEED = 0.05
LOADED_DIRECTION_NAMES = ("moving up", "moving down")
FREE_DIRECTION_NAMES = ("moving +", "moving -")


class DirectionSplit(RegionBinning):
    """Moving one way or the other; up and down for mechanisms that lift against gravity."""

    name = "direction"

    def labels(self, context):
        positive_name, negative_name = FREE_DIRECTION_NAMES if context.gravity_name == "none" else LOADED_DIRECTION_NAMES
        moving = fraction_of_largest(context.velocity) >= MOVING_FRACTION_OF_TOP_SPEED
        return np.where(~moving, UNBINNED, np.where(context.velocity > 0, positive_name, negative_name))
