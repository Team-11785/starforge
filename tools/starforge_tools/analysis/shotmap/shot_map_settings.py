from dataclasses import dataclass

DEFAULT_BIN_WIDTH_M = 0.25
DEFAULT_MIN_SHOTS = 2


@dataclass(frozen=True)
class ShotMapSettings:
    """exit_speed_per_flywheel (m/s per rad/s) lets rows without measured times get a vacuum time
    of flight."""

    bin_width: float = DEFAULT_BIN_WIDTH_M
    min_shots: int = DEFAULT_MIN_SHOTS
    exit_speed_per_flywheel: float | None = None
