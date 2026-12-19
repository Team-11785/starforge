import numpy as np

from starforge_tools.analysis.cad.cad_constant import CadConstant
from starforge_tools.analysis.cad.elevator_numbers import ElevatorNumbers
from starforge_tools.analysis.cad.joint_kind import JointKind
from starforge_tools.analysis.cad.mechanism import Mechanism
from starforge_tools.analysis.cad.mechanism_draft import MechanismDraft
from starforge_tools.analysis.cad.mechanism_kind import MechanismKind
from starforge_tools.analysis.cad.mechanism_numbers import gear_constants, wiring_todos
from starforge_tools.analysis.cad.mount_kind import MountKind
from starforge_tools.analysis.cad.naming import ratio_variable
from starforge_tools.analysis.cad.rotary_numbers import RotaryNumbers

UP = np.array([0.0, 0.0, 1.0])
VERTICAL_AXIS_DOT = 0.9
MOUNT_ON = {MechanismKind.ELEVATOR: MountKind.CARRIAGE, MechanismKind.PIVOT: MountKind.ARM,
            MechanismKind.TURRET: MountKind.TURRET}
NUMBERS = {MechanismKind.ELEVATOR: ElevatorNumbers(), MechanismKind.PIVOT: RotaryNumbers(),
           MechanismKind.TURRET: RotaryNumbers()}


def rotary_kind(joint):
    return MechanismKind.TURRET if abs(float(np.dot(joint.axis, UP))) > VERTICAL_AXIS_DOT else MechanismKind.PIVOT


class MechanismExtractor:
    """Groups joints into mechanisms: chained sliders are one elevator, each revolute a pivot or a
    turret (vertical axis). A mechanism riding another gets that one as its mount."""

    def __init__(self, tree, link_masses, variables):
        self.tree = tree
        self.link_masses = link_masses
        self.variables = variables
        self.drafts = []

    def _owner_of(self, link):
        return next((draft for draft in self.drafts if any(joint.child is link for joint in draft.joints)), None)

    def _extends_elevator(self, joint, owner):
        return (joint.kind is JointKind.SLIDER and owner is not None and owner.kind is MechanismKind.ELEVATOR
                and owner.end_link is joint.parent)

    def _new_draft(self, joint, owner):
        kind = MechanismKind.ELEVATOR if joint.kind is JointKind.SLIDER else rotary_kind(joint)
        mount = MOUNT_ON[owner.kind] if owner else MountKind.FIXED
        return MechanismDraft(joint.name, kind, mount, owner.name if owner else "")

    def _place(self, joint):
        owner = self._owner_of(joint.parent)
        if self._extends_elevator(joint, owner):
            owner.joints.append(joint)
            return
        draft = self._new_draft(joint, owner)
        draft.joints.append(joint)
        self.drafts.append(draft)

    def _mount_constants(self, draft):
        constants = [CadConstant("MOUNT", draft.mount.value, "what it rides on (Starforge MountMotion)")]
        if draft.mount_parent:
            constants.append(CadConstant("MOUNT_PARENT", draft.mount_parent, "the mechanism it rides on"))
        return constants

    def _finish(self, draft):
        numbers = NUMBERS[draft.kind]
        variable = ratio_variable(draft.name)
        constants = ([CadConstant("MATE_NAME", draft.name, "the Onshape mate this mechanism comes from")]
                     + numbers.constants(tuple(draft.joints), self.tree, self.link_masses)
                     + self._mount_constants(draft)
                     + gear_constants(self.variables.get(variable), variable)
                     + numbers.todos() + wiring_todos())
        return Mechanism(draft.name, draft.kind, tuple(draft.joints), draft.mount, draft.mount_parent, tuple(constants))

    def mechanisms(self):
        for joint in self.tree.joints:
            self._place(joint)
        return tuple(self._finish(draft) for draft in self.drafts)
