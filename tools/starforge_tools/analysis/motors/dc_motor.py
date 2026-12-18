import math
from dataclasses import dataclass

NOMINAL_VOLTAGE = 12.0
RPM_TO_RAD_PER_S = 2 * math.pi / 60


@dataclass(frozen=True)
class DcMotor:
    """Datasheet numbers at 12 V, the same ones WPILib's DCMotor uses."""

    name: str
    stall_torque_nm: float
    stall_current_a: float
    free_current_a: float
    free_speed_rpm: float

    @property
    def resistance_ohm(self):
        return NOMINAL_VOLTAGE / self.stall_current_a

    @property
    def torque_constant_nm_per_a(self):
        return self.stall_torque_nm / self.stall_current_a

    @property
    def velocity_constant_rad_per_s_per_volt(self):
        free_speed_rad_per_s = self.free_speed_rpm * RPM_TO_RAD_PER_S
        return free_speed_rad_per_s / (NOMINAL_VOLTAGE - self.resistance_ohm * self.free_current_a)
