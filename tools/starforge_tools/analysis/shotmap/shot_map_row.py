from dataclasses import asdict, dataclass


@dataclass(frozen=True)
class ShotMapRow:
    """One row of the fitted map; tof None when neither a measured nor a computed time exists."""

    distance: float
    speed: float
    angle: float
    tof: float | None
    shots: int
    hits: int | None
    method: str

    def to_dict(self):
        return asdict(self)
