from dataclasses import dataclass

import numpy as np


@dataclass(frozen=True)
class TwinTrace:
    """A mechanism's log on one uniform grid. Interval arrays (one shorter than the grid) hold
    what happened between sample k and k+1: the voltage that drove it and whether it counts."""

    times_s: np.ndarray
    period_s: float
    positions: np.ndarray | None
    velocities: np.ndarray
    interval_volts: np.ndarray
    interval_counted: np.ndarray
    interval_battery_volts: np.ndarray | None

    @property
    def interval_count(self):
        return self.interval_volts.size
