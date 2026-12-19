import numpy as np

from starforge_tools.analysis.cad.cad_constant import CadConstant
from starforge_tools.analysis.cad.inertia_math import moment_about_axis, perpendicular_offset
from starforge_tools.analysis.cad.mechanism_numbers import (MechanismNumbers, joint_frame_constants,
                                                            limit_constants, vector_constants)


class RotaryNumbers(MechanismNumbers):
    """A pivot or turret: everything past the joint turns about its axis."""

    def constants(self, joints, tree, link_masses):
        joint = joints[0]
        moving = link_masses.of_links(tree.subtree(joint.child))
        offset = moving.center_of_mass - joint.origin if moving.mass_kg > 0 else np.zeros(3)
        radius = float(np.linalg.norm(perpendicular_offset(joint.origin + offset, joint.origin, joint.axis)))
        return ([CadConstant("MASS_KG", moving.mass_kg, "mass turning about the axis (everything past the joint), kg")]
                + vector_constants("CENTER_OF_MASS", offset, "_METERS", "center of mass from the joint origin, m")
                + [CadConstant("CENTER_OF_MASS_RADIUS_METERS", radius, "distance from the axis to the center of mass, m"),
                   CadConstant("MOMENT_OF_INERTIA_KG_METERS_SQUARED", moment_about_axis(moving, joint.origin, joint.axis),
                               "moment of inertia about the joint axis (parallel-axis theorem), kg·m²")]
                + limit_constants("", joint.limits, "RADIANS", "rad from the CAD pose")
                + joint_frame_constants(joint))
