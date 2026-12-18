from dataclasses import asdict, dataclass


@dataclass(frozen=True)
class WindowError:
    """Error of one horizon window; position fields are None when no position was logged."""

    start_s: float
    end_s: float
    position_rms: float | None
    position_max: float | None
    velocity_rms: float
    velocity_max: float

    def to_dict(self):
        return asdict(self)
