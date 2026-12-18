from abc import ABC, abstractmethod


class DifferenceRule(ABC):
    """Strategy: how far apart two values are (plain subtraction, or wrapped angles)."""

    name = ""

    @abstractmethod
    def difference(self, minuend, subtrahend):
        """minuend - subtrahend under this rule; works on numbers and numpy arrays."""

    @abstractmethod
    def span(self, values):
        """Distance between the extremes of finite values (used to scale default thresholds)."""
