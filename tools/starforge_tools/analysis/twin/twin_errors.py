from dataclasses import dataclass

import numpy as np


@dataclass(frozen=True)
class TwinErrors:
    """Predicted minus measured at every predicted sample (window starts excluded: there the
    model is reset to the measurement). drift_rate is how fast the velocity error grew over the
    interval ending at the sample, in units/s²: the local model mismatch. velocity_error may hold
    NaN where errors from two rollouts are aligned and one has no prediction."""

    sample_indices: np.ndarray
    window_ids: np.ndarray
    position_error: np.ndarray | None
    velocity_error: np.ndarray
    drift_rate: np.ndarray

    @property
    def count(self):
        return self.sample_indices.size
