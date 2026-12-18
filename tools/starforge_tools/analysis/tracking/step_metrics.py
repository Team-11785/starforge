from dataclasses import asdict, dataclass


@dataclass(frozen=True)
class StepMetrics:
    """Response to one step. Times are seconds from the step; None means it never happened
    before the next step. overshoot_fraction is relative to the step size."""

    start_s: float
    size: float
    rise_time_s: float | None
    settle_time_s: float | None
    overshoot_fraction: float
    steady_state_error: float

    def to_dict(self):
        return asdict(self)
