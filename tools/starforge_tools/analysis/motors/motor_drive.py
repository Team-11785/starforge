from dataclasses import dataclass

from starforge_tools.analysis.motors.dc_motor import DcMotor


@dataclass(frozen=True)
class MotorDrive:
    """How motors turn the mechanism. gear_ratio is motor rotations per mechanism rotation;
    radius_m set means the fit's units are meters (wheel or drum radius), otherwise radians."""

    motor: DcMotor
    gear_ratio: float
    motor_count: int = 1
    radius_m: float | None = None

    @property
    def is_linear(self):
        return self.radius_m is not None

    @property
    def total_torque_constant(self):
        return self.motor_count * self.gear_ratio * self.motor.torque_constant_nm_per_a
