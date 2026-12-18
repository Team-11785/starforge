from dataclasses import dataclass

import numpy as np


@dataclass(frozen=True)
class RegionContext:
    """What the robot was doing at each predicted sample, used to sort errors into regions.

    position is None when it was not logged or wraps (a steer angle has no "high" or "low").
    up_sign is +1 where "against gravity" is the + direction (−1 where it is −, as for an arm
    past vertical); +1 everywhere for a mechanism without gravity.
    """

    velocity: np.ndarray
    acceleration: np.ndarray
    position: np.ndarray | None
    volts: np.ndarray
    gravity_name: str
    up_sign: np.ndarray
