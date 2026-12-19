import numpy as np

from starforge_tools.analysis.cad.inertia_math import unit
from starforge_tools.analysis.cad.joint import Joint
from starforge_tools.analysis.cad.joint_kind import JointKind
from starforge_tools.analysis.cad.joint_tree import JointTree
from starforge_tools.analysis.cad.rigid_link_grouping import RigidLinkGrouping
from starforge_tools.io.cad.mate_type import MateType

JOINT_KINDS = {MateType.REVOLUTE: JointKind.REVOLUTE, MateType.SLIDER: JointKind.SLIDER}


class JointTreeBuilder:
    """Builds the joint tree from the mates: revolute and slider mates are joints, the rest rigid.
    The base is the link holding a fixed part. Problems go to `warnings`."""

    def __init__(self, snapshot):
        self.snapshot = snapshot
        self.occurrence_at = {occurrence.path: occurrence for occurrence in snapshot.occurrences}
        self.grouping = RigidLinkGrouping(snapshot.occurrences)
        self.warnings = []

    def _join_rigid(self, mate):
        if mate.mate_type is MateType.GROUP:
            self.grouping.join_group(mate.group_paths)
            return
        if mate.mate_type is not MateType.FASTENED:
            self.warnings.append(f"mate '{mate.name}' is {mate.raw_type}: not supported, treated as rigid")
        self.grouping.join(mate.first_path, mate.second_path)

    def _base_of(self, links):
        fixed = [link for link in links if link.is_fixed]
        if not fixed:
            self.warnings.append("no fixed part: the first instance is taken as the robot base")
        return (fixed or links)[0]

    def _world_frame(self, path, frame):
        occurrence = self.occurrence_at.get(path)
        if occurrence is None:
            self.warnings.append(f"mate connector on {'/'.join(path)} is not on a part; its frame is used as is")
            return frame
        return occurrence.transform @ frame

    def _joint(self, mate, parent, child, child_is_second):
        path, frame = (mate.second_path, mate.second_frame) if child_is_second else (mate.first_path, mate.first_frame)
        world = self._world_frame(path, frame)
        if mate.limits is None:
            self.warnings.append(f"joint '{mate.name}' has no limits: set mate limits in Onshape")
        return Joint(mate.name, JOINT_KINDS[mate.mate_type], parent, child, np.array(world[:3, 3]),
                     unit(world[:3, 2]), mate.limits)

    def _visit(self, link, links, mates, visited, joints):
        for mate in list(mates):
            if mate not in mates:
                continue
            first = self.grouping.link_of(links, mate.first_path)
            second = self.grouping.link_of(links, mate.second_path)
            if link is not first and link is not second:
                continue
            mates.remove(mate)
            other = second if first is link else first
            if other is link or other in visited:
                self.warnings.append(f"joint '{mate.name}' closes a loop or joins one link to itself: ignored")
                continue
            joints.append(self._joint(mate, link, other, other is second))
            visited.append(other)
            self._visit(other, links, mates, visited, joints)

    def build(self):
        joint_mates = []
        for mate in self.snapshot.mates:
            if mate.mate_type in JOINT_KINDS:
                joint_mates.append(mate)
            else:
                self._join_rigid(mate)
        links = self.grouping.links()
        base = self._base_of(links)
        visited, joints = [base], []
        self._visit(base, links, joint_mates, visited, joints)
        static = tuple(link for link in links if link not in visited)
        for link in static:
            self.warnings.append(f"'{link.name}' is not joined to the base by any mate: drawn as part of the base")
        return JointTree(base, links, tuple(joints), static)
