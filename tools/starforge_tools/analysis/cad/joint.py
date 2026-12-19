from dataclasses import dataclass

import numpy as np

from starforge_tools.analysis.cad.joint_kind import JointKind
from starforge_tools.analysis.cad.rigid_link import RigidLink
from starforge_tools.io.cad.mate_limits import MateLimits


@dataclass(frozen=True, eq=False)
class Joint:
    """A moving mate: the child link turns about (revolute) or slides along (slider) `axis`
    through `origin`, both in the assembly frame at the CAD's current pose."""

    name: str
    kind: JointKind
    parent: RigidLink
    child: RigidLink
    origin: np.ndarray
    axis: np.ndarray
    limits: MateLimits
