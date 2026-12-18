import numpy as np

from starforge_tools.analysis.twin.regions.region_binning import UNBINNED, RegionBinning, fraction_of_largest

MOVING_FRACTION_OF_TOP_SPEED = 0.05
HARD_ACCELERATION_FRACTION = 0.25
PHASE_ACCELERATING = "accelerating"
PHASE_BRAKING = "braking"
PHASE_CRUISING = "cruising"


class MotionPhase(RegionBinning):
    """Speeding up, slowing down, or holding speed, from the measured acceleration."""

    name = "phase"

    def labels(self, context):
        moving = fraction_of_largest(context.velocity) >= MOVING_FRACTION_OF_TOP_SPEED
        hard = fraction_of_largest(context.acceleration) >= HARD_ACCELERATION_FRACTION
        speeding_up = context.acceleration * context.velocity > 0
        phase = np.where(~hard, PHASE_CRUISING, np.where(speeding_up, PHASE_ACCELERATING, PHASE_BRAKING))
        return np.where(moving, phase, UNBINNED)
