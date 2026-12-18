from dataclasses import asdict, dataclass


@dataclass(frozen=True)
class TwinMetrics:
    """How far the model's prediction is from the log over all horizon windows.

    speed_bias is the mean of |predicted v| − |measured v| while moving (positive: the sim runs
    fast) and speed_bias_fraction the same relative to the mean measured speed.
    """

    window_count: int
    sample_count: int
    position_rms: float | None
    position_max: float | None
    velocity_rms: float
    velocity_max: float
    worst_window_velocity_rms: float
    worst_window_start_s: float
    speed_bias: float
    speed_bias_fraction: float

    def to_dict(self):
        return asdict(self)
