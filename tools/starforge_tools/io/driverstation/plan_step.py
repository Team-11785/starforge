from dataclasses import dataclass

from starforge_tools.io.driverstation.ds_mode import DsMode
from starforge_tools.io.driverstation.joystick_state import JoystickState

IDLE_JOYSTICK = JoystickState()


@dataclass(frozen=True)
class PlanStep:
    """Hold one mode and these controller inputs for a number of seconds. Joystick 0 is the
    driver's controller, joystick 1 the operator's."""

    seconds: float
    mode: DsMode
    driver: JoystickState = IDLE_JOYSTICK
    operator: JoystickState = IDLE_JOYSTICK

    @property
    def joysticks(self) -> tuple:
        return self.driver, self.operator
