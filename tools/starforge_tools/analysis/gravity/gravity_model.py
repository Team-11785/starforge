from abc import ABC, abstractmethod


class GravityModel(ABC):
    """Strategy: the gravity column of the feedforward fit (none, constant, or cosine)."""

    name = ""
    needs_angle = False

    @abstractmethod
    def column(self, angle_rad, sample_count):
        """Returns the regressor multiplied by kG, or None when the model has no gravity term."""
