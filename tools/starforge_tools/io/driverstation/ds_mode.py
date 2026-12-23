from enum import Enum

ROBOT_MODE_AUTONOMOUS = 1
ROBOT_MODE_TELEOPERATED = 2
ROBOT_MODE_UTILITY = 3


class DsMode(Enum):
    """A Driver Station mode as (HAL robot mode, enabled). Utility was called test before 2027, and
    a plan may still say test."""

    DISABLED = (ROBOT_MODE_TELEOPERATED, False)
    TELEOP = (ROBOT_MODE_TELEOPERATED, True)
    AUTO = (ROBOT_MODE_AUTONOMOUS, True)
    UTILITY = (ROBOT_MODE_UTILITY, True)
    TEST = UTILITY

    @property
    def robot_mode(self) -> int:
        return self.value[0]

    @property
    def enabled(self) -> bool:
        return self.value[1]

    @classmethod
    def named(cls, name: str) -> "DsMode":
        try:
            return cls[name.strip().upper()]
        except KeyError:
            choices = ", ".join(mode.name.lower() for mode in cls)
            raise ValueError(f"unknown mode {name!r}; use one of {choices}") from None
