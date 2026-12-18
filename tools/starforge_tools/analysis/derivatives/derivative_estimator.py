from abc import ABC, abstractmethod


class DerivativeEstimator(ABC):
    """Strategy: turns uniformly sampled values into their time derivative."""

    name = ""
    reach_samples = 1
    """How many samples on each side one derivative value depends on."""

    @abstractmethod
    def derivative(self, values, period_s):
        """The slope at each sample; same length as values."""

    @abstractmethod
    def midpoint_derivative(self, values, period_s):
        """The slope halfway between consecutive samples; one shorter than values."""
