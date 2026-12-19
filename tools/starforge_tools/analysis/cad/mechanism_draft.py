from dataclasses import dataclass, field

from starforge_tools.analysis.cad.mechanism_kind import MechanismKind
from starforge_tools.analysis.cad.mount_kind import MountKind


@dataclass(eq=False)
class MechanismDraft:
    """A mechanism while its joints are being collected."""

    name: str
    kind: MechanismKind
    mount: MountKind
    mount_parent: str
    joints: list = field(default_factory=list)

    @property
    def end_link(self):
        return self.joints[-1].child
