import numpy as np

from starforge_tools.analysis.gravity.gravity_model import GravityModel


class ElevatorGravity(GravityModel):
    """A constant load: kG is the voltage that holds the carriage still."""

    name = "elevator"

    def column(self, angle_rad, sample_count):
        return np.ones(sample_count)
