import numpy as np

from starforge_tools.analysis.gravity.gravity_model import GravityModel


class ArmGravity(GravityModel):
    """kG·cos(θ): θ in radians, zero when the arm is horizontal."""

    name = "arm"
    needs_angle = True

    def column(self, angle_rad, sample_count):
        return np.cos(angle_rad)
