import math

import numpy as np

from starforge_tools.analysis.cad.cad_constant import CadConstant
from starforge_tools.analysis.cad.mechanism_numbers import (NOT_SET, MechanismNumbers, joint_frame_constants,
                                                            limit_constants)

UP = np.array([0.0, 0.0, 1.0])


def mast_angle(axis):
    return math.asin(max(-1.0, min(1.0, float(np.dot(axis, UP)))))


def stage_constants(number, joint, link_masses):
    prefix = f"STAGE_{number}_"
    return ([CadConstant(f"{prefix}MASS_KG", link_masses.of_links([joint.child]).mass_kg,
                         f"mass of stage {number} alone ('{joint.name}'), kg")]
            + limit_constants(prefix, joint.limits, "METERS", "m along the mast"))


def total_travel(joints):
    if any(joint.limits is None for joint in joints):
        return []
    return [CadConstant("TRAVEL_METERS", sum(joint.limits.travel for joint in joints), "travel of all stages together, m")]


class ElevatorNumbers(MechanismNumbers):
    """A chain of slider mates, lowest stage first; the last stage is the carriage."""

    def constants(self, joints, tree, link_masses):
        stages = []
        for number, joint in enumerate(joints, start=1):
            stages.extend(stage_constants(number, joint, link_masses))
        return ([CadConstant("STAGE_COUNT", len(joints), "slider mates in the chain"),
                 CadConstant("MAST_ANGLE_RADIANS", mast_angle(joints[0].axis), "mast angle from horizontal, rad"),
                 CadConstant("MOVING_MASS_KG", link_masses.of_links(tree.subtree(joints[0].child)).mass_kg,
                             "mass of every stage and everything they carry, kg"),
                 CadConstant("CARRIAGE_MOVING_MASS_KG", link_masses.of_links(tree.subtree(joints[-1].child)).mass_kg,
                             "mass of the carriage and everything on it, kg")]
                + stages + total_travel(joints) + joint_frame_constants(joints[0]))

    def todos(self):
        return [CadConstant("TODO_DRUM_RADIUS_METERS", NOT_SET, "not in the CAD: spool or sprocket radius, m")]
