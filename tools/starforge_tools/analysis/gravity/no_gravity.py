from starforge_tools.analysis.gravity.gravity_model import GravityModel


class NoGravity(GravityModel):
    """Flywheels, drivetrains, turrets: gravity does not load the motor."""

    name = "none"

    def column(self, angle_rad, sample_count):
        return None
