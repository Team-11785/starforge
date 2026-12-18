from dataclasses import dataclass

import numpy as np


@dataclass(frozen=True)
class RolloutWindow:
    """One horizon of the rollout: the model starts at sample `start` from the measured state and
    predicts every sample up to and including `end`."""

    start: int
    end: int
    positions: np.ndarray
    velocities: np.ndarray

    @property
    def sample_indices(self):
        return np.arange(self.start, self.end + 1)
