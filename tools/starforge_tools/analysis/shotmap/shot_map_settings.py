from dataclasses import dataclass

DEFAULT_BIN_WIDTH_M = 0.25
DEFAULT_MIN_SHOTS = 2
DEFAULT_MAX_ROBOT_SPEED_M_PER_S = 0.3


@dataclass(frozen=True)
class ShotMapSettings:
    """exit_speed_per_flywheel (m/s per rad/s) lets rows without measured times get a vacuum time
    of flight. Shots taken faster than max_robot_speed are left out: their misses can come from
    the moving-shot correction instead of the map."""

    bin_width: float = DEFAULT_BIN_WIDTH_M
    min_shots: int = DEFAULT_MIN_SHOTS
    exit_speed_per_flywheel: float | None = None
    max_robot_speed: float = DEFAULT_MAX_ROBOT_SPEED_M_PER_S
