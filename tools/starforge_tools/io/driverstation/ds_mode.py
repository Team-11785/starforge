from enum import Enum


class DsMode(Enum):
    """A Driver Station mode and its control byte: enabled is 0x04, test 0x01, autonomous 0x02."""

    DISABLED = 0x00
    TELEOP = 0x04
    TEST = 0x05
    AUTO = 0x06

    @property
    def control_byte(self) -> int:
        return self.value

    @classmethod
    def named(cls, name: str) -> "DsMode":
        try:
            return cls[name.strip().upper()]
        except KeyError:
            choices = ", ".join(mode.name.lower() for mode in cls)
            raise ValueError(f"unknown mode {name!r}; use one of {choices}") from None
