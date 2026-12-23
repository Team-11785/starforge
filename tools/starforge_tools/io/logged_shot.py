from dataclasses import dataclass


@dataclass(frozen=True)
class LoggedShot:
    """One shot as logged: the distance it was taken from, the flywheel speed (rad/s) and hood angle
    (rad) used, and what happened. hit is True/False/None; landing is the measured horizontal
    distance where it came down through the target's height (m) or None; tof is the measured time
    of flight (s) or None; robot_speed is how fast the robot drove (m/s) or None."""

    distance: float
    speed: float
    angle: float
    hit: bool | None = None
    landing: float | None = None
    tof: float | None = None
    robot_speed: float | None = None
