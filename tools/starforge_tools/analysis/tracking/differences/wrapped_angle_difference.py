import math

import numpy as np

from starforge_tools.analysis.tracking.differences.difference_rule import DifferenceRule

FULL_TURN_RAD = 2 * math.pi


class WrappedAngleDifference(DifferenceRule):
    """Radians, wrapped into [-π, π): a steer at 179° is 2° away from -179°."""

    name = "angle"

    def difference(self, minuend, subtrahend):
        raw = np.asarray(minuend) - np.asarray(subtrahend)
        return (raw + math.pi) % FULL_TURN_RAD - math.pi

    def span(self, values):
        return float(np.ptp(np.unwrap(values)))
