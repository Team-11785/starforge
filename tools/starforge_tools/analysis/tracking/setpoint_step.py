from dataclasses import dataclass


@dataclass(frozen=True)
class SetpointStep:
    """One setpoint jump: grid indices [start_index, end_index) until the next jump."""

    start_index: int
    end_index: int
    target: float
