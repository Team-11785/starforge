from abc import ABC, abstractmethod

import numpy as np

from starforge_tools.analysis.twin.regions.region_stat import FRAME_MOTION

UNBINNED = ""


class RegionBinning(ABC):
    """Strategy: one way of splitting samples into operating regions (speed, height, ...)."""

    name = ""
    frames = (FRAME_MOTION,)
    """Drift frames this split can explain: motion (fast/slow) and, for load-dependent splits,
    gravity (pushed up/down)."""

    def applies_to(self, context):
        return True

    @abstractmethod
    def labels(self, context):
        """A region label per sample; UNBINNED for samples this binning leaves out."""


def fraction_of_largest(values):
    largest = float(np.max(np.abs(values))) if values.size else 0.0
    return np.abs(values) / largest if largest > 0 else np.zeros(values.shape)


def banded(fractions, low_upper_bound, high_lower_bound, names):
    """Three bands of a 0–1 fraction: below low_upper_bound, between, and from high_lower_bound."""
    low_name, middle_name, high_name = names
    return np.where(fractions < low_upper_bound, low_name, np.where(fractions < high_lower_bound, middle_name, high_name))
