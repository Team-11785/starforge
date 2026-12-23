from dataclasses import dataclass

import numpy as np

from starforge_tools.analysis.fit.fit_intervals import ONE_LOOP


@dataclass(frozen=True)
class FitSamples:
    """Aligned, filtered samples ready for least squares. loops_shared is how many robot loops each
    one averages over; neighbours overlap by all but one."""

    times_s: np.ndarray
    voltage: np.ndarray
    velocity: np.ndarray
    acceleration: np.ndarray
    angle_rad: np.ndarray | None
    rejections: dict
    min_velocity: float
    loops_shared: int = ONE_LOOP

    @property
    def count(self):
        return self.voltage.size
