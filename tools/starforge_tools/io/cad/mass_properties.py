from dataclasses import dataclass

import numpy as np


@dataclass(frozen=True, eq=False)
class MassProperties:
    """Mass in kg, center of mass in m, inertia tensor in kg·m² about the center of mass."""

    mass_kg: float
    center_of_mass: np.ndarray
    inertia: np.ndarray
    has_mass: bool = True

    @classmethod
    def zero(cls):
        return cls(0.0, np.zeros(3), np.zeros((3, 3)), False)
