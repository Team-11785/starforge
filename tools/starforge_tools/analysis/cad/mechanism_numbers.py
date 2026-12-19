from abc import ABC, abstractmethod

from starforge_tools.analysis.cad.cad_constant import CadConstant

AXES = ("X", "Y", "Z")
NOT_SET = float("nan")
NO_CAN_ID = -1
TODO_TEXT = "TODO"


def vector_constants(prefix, vector, unit_suffix, description):
    return [CadConstant(f"{prefix}_{axis}{unit_suffix}", float(value), f"{description}, {axis.lower()}")
            for axis, value in zip(AXES, vector)]


def joint_frame_constants(joint):
    return (vector_constants("AXIS_ORIGIN", joint.origin, "_METERS", "joint origin in the CAD frame, m")
            + vector_constants("AXIS", joint.axis, "", "unit joint axis in the CAD frame"))


def limit_constants(prefix, limits, unit_suffix, unit_text):
    if limits is None:
        return []
    return [CadConstant(f"{prefix}MINIMUM_{unit_suffix}", limits.minimum, f"mate limit minimum, {unit_text}"),
            CadConstant(f"{prefix}MAXIMUM_{unit_suffix}", limits.maximum, f"mate limit maximum, {unit_text}")]


def gear_constants(reduction, variable):
    if reduction is None:
        return [CadConstant("TODO_GEAR_REDUCTION", NOT_SET,
                            f"motor rotations per output rotation; add configuration variable {variable}")]
    return [CadConstant("GEAR_REDUCTION", reduction, f"motor rotations per output rotation, from {variable}")]


def wiring_todos():
    return [CadConstant("TODO_MOTOR", TODO_TEXT, "not in the CAD: the motor model, set in the robot's config"),
            CadConstant("TODO_LEADER_CAN_ID", NO_CAN_ID, "not in the CAD: the leader's CAN id"),
            CadConstant("TODO_FOLLOWER_CAN_ID", NO_CAN_ID, "not in the CAD: the follower's CAN id, if any")]


class MechanismNumbers(ABC):
    """Strategy: the named constants one kind of mechanism needs from the CAD."""

    @abstractmethod
    def constants(self, joints, tree, link_masses):
        """Physical constants for a mechanism made of `joints`."""

    def todos(self):
        """Constants the CAD cannot know, other than gearing and wiring."""
        return []
