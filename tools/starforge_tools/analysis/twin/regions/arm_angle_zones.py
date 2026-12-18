import numpy as np

from starforge_tools.analysis.twin.regions.region_binning import RegionBinning
from starforge_tools.analysis.twin.regions.region_stat import FRAME_GRAVITY

ARM_GRAVITY = "arm"
NEAR_HORIZONTAL_COSINE = 0.8
NEAR_VERTICAL_COSINE = 0.4
ZONE_NEAR_HORIZONTAL = "near horizontal"
ZONE_DIAGONAL = "diagonal"
ZONE_NEAR_VERTICAL = "near vertical"


class ArmAngleZones(RegionBinning):
    """Where gravity loads an arm most (horizontal, |cos θ| near 1) and least (vertical)."""

    name = "angle"
    frames = (FRAME_GRAVITY,)

    def applies_to(self, context):
        return context.position is not None and context.gravity_name == ARM_GRAVITY

    def labels(self, context):
        load = np.abs(np.cos(context.position))
        return np.where(load >= NEAR_HORIZONTAL_COSINE, ZONE_NEAR_HORIZONTAL,
                        np.where(load <= NEAR_VERTICAL_COSINE, ZONE_NEAR_VERTICAL, ZONE_DIAGONAL))
