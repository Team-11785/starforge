from dataclasses import dataclass

import numpy as np


@dataclass(frozen=True)
class FitSamples:
    """Aligned, filtered samples ready for least squares."""

    times_s: np.ndarray
    voltage: np.ndarray
    velocity: np.ndarray
    acceleration: np.ndarray
    angle_rad: np.ndarray | None
    rejections: dict
    min_velocity: float

    @property
    def count(self):
        return self.voltage.size
