from dataclasses import dataclass

from starforge_tools.analysis.cad.mechanism_kind import MechanismKind
from starforge_tools.analysis.cad.mount_kind import MountKind


@dataclass(frozen=True, eq=False)
class Mechanism:
    """A Starforge mechanism found in the CAD: one joint, or a chain of sliders for an elevator."""

    name: str
    kind: MechanismKind
    joints: tuple
    mount: MountKind
    mount_parent: str
    constants: tuple = ()

    @property
    def last_joint(self):
        return self.joints[-1]
