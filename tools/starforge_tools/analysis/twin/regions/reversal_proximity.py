import numpy as np

from starforge_tools.analysis.twin.regions.region_binning import UNBINNED, RegionBinning, fraction_of_largest

MOVING_FRACTION_OF_TOP_SPEED = 0.05
REVERSAL_REACH_SAMPLES = 5
LABEL_REVERSING = "reversing"


def reversal_indices(velocity):
    """Where the direction of motion flips, ignoring creeping below the moving threshold."""
    moving = fraction_of_largest(velocity) >= MOVING_FRACTION_OF_TOP_SPEED
    moving_indices = np.flatnonzero(moving)
    signs = np.sign(velocity[moving_indices])
    return moving_indices[1:][signs[1:] != signs[:-1]]


class ReversalProximity(RegionBinning):
    """Samples close to a change of direction, where kS flips and backlash is taken up."""

    name = "reversal"

    def labels(self, context):
        near = np.zeros(context.velocity.shape, dtype=bool)
        for index in reversal_indices(context.velocity):
            near[max(0, index - REVERSAL_REACH_SAMPLES) : index + REVERSAL_REACH_SAMPLES] = True
        return np.where(near, LABEL_REVERSING, UNBINNED)
