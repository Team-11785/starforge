from dataclasses import dataclass

import numpy as np


@dataclass(frozen=True)
class TimeSeries:
    """A logged signal: sorted timestamps in seconds and one value per timestamp."""

    times_s: np.ndarray
    values: np.ndarray

    def is_empty(self):
        return self.times_s.size == 0
