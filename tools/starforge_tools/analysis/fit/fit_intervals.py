from dataclasses import dataclass

import numpy as np

ONE_LOOP = 1


@dataclass(frozen=True)
class FitIntervals:
    """Stretches of a log with the mean voltage, velocity and acceleration over each.

    slowest is the lowest speed inside each stretch, reach_samples how many neighbours on each side
    the acceleration depends on, and loops_shared how many loops one stretch covers (neighbours
    overlap by all but one)."""

    starts_s: np.ndarray
    ends_s: np.ndarray
    voltage: np.ndarray
    velocity: np.ndarray
    slowest: np.ndarray
    acceleration: np.ndarray
    angle_rad: np.ndarray | None
    reach_samples: int
    loops_shared: int = ONE_LOOP

    @property
    def middles_s(self):
        return (self.starts_s + self.ends_s) / 2
