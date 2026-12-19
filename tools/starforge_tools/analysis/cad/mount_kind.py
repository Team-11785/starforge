from enum import Enum


class MountKind(Enum):
    """What a mechanism rides on, matching the Starforge sim's `MountMotion`."""

    FIXED = "FIXED"
    CARRIAGE = "CARRIAGE"
    ARM = "ARM"
    TURRET = "TURRET"
