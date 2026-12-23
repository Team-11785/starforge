from dataclasses import dataclass

NO_OP_MODE_ID = "0"


@dataclass(frozen=True)
class OpMode:
    """One OpMode the robot listed. The id is a 64-bit integer kept as the text it arrived in."""

    id: str
    name: str
    robot_mode: int


def op_mode_named(op_modes: tuple, name: str) -> OpMode:
    for op_mode in op_modes:
        if op_mode.name == name:
            return op_mode
    listed = ", ".join(repr(op_mode.name) for op_mode in op_modes) or "none"
    raise ValueError(f"the robot has no OpMode {name!r}; it lists {listed}")
