import numpy as np

from starforge_tools.analysis.tracking.differences.difference_rule import DifferenceRule


class LinearDifference(DifferenceRule):
    name = "linear"

    def difference(self, minuend, subtrahend):
        return minuend - subtrahend

    def span(self, values):
        return float(np.ptp(values))
