import numpy as np

from starforge_tools.analysis.twin.regions.region_binning import UNBINNED, RegionBinning, fraction_of_largest

STOPPED_FRACTION_OF_TOP_SPEED = 0.03
PUSHING_FRACTION_OF_TOP_VOLTAGE = 0.2
LABEL_STALLED = "stalled under voltage"


class StallDetection(RegionBinning):
    """The mechanism stood still while a real voltage was applied: a wall, a hard stop, a jam."""

    name = "stall"

    def labels(self, context):
        stopped = fraction_of_largest(context.velocity) < STOPPED_FRACTION_OF_TOP_SPEED
        pushing = fraction_of_largest(context.volts) >= PUSHING_FRACTION_OF_TOP_VOLTAGE
        return np.where(stopped & pushing, LABEL_STALLED, UNBINNED)
