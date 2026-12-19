from dataclasses import dataclass

import numpy as np

from starforge_tools.io.cad.part_reference import PartReference


@dataclass(frozen=True, eq=False)
class CadOccurrence:
    """A part placed in the assembly. `transform` is the 4x4 part-to-assembly matrix."""

    path: tuple
    name: str
    part: PartReference
    transform: np.ndarray
    fixed: bool = False

    @property
    def top_instance(self):
        return self.path[0]
