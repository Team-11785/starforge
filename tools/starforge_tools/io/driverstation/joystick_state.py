from dataclasses import dataclass, field


@dataclass(frozen=True)
class JoystickState:
    """One Xbox controller for one plan step: axis index to -1..1, and the pressed button indices."""

    axes: dict = field(default_factory=dict)
    buttons: tuple = ()
