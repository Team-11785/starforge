from abc import ABC, abstractmethod

from starforge_tools.analysis.twin.regions.region_stat import FRAME_MOTION


class HintRule(ABC):
    """Strategy: turns one kind of region mismatch into a plain-language guess at its cause."""

    @abstractmethod
    def matches(self, stat, gravity_name):
        """True when this rule explains the region."""

    @abstractmethod
    def text(self, stat, gravity_name):
        """The hint, e.g. "sim too fast at high speed → kV too low"."""


def runs_fast(stat):
    """In the region the sim gains speed faster than the robot in its direction of travel."""
    return stat.frame == FRAME_MOTION and stat.contrast > 0


def runs_slow(stat):
    return stat.frame == FRAME_MOTION and stat.contrast < 0
