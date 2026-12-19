from starforge_tools.analysis.cad.component import Component
from starforge_tools.analysis.cad.mechanism_kind import MechanismKind
from starforge_tools.analysis.cad.naming import camel_case


def mechanism_of(joint, mechanisms):
    return next(mechanism for mechanism in mechanisms if joint in mechanism.joints)


def elevator_label(mechanism, joint):
    stage = mechanism.joints.index(joint)
    if joint is mechanism.last_joint:
        return f"{mechanism.name} carriage", f"new MountComponent({camel_case(mechanism.name)})"
    return (f"{mechanism.name} stage {stage + 1}",
            f"new ElevatorStageComponent({camel_case(mechanism.name)}Poses, {stage})")


def component_of(index, joint, mechanisms):
    mechanism = mechanism_of(joint, mechanisms)
    if mechanism.kind is MechanismKind.ELEVATOR:
        label, source = elevator_label(mechanism, joint)
    else:
        label, source = mechanism.name, f"new MountComponent({camel_case(mechanism.name)})"
    return Component(index, label, joint, source)


def component_order(tree, mechanisms):
    """One component per joint, depth-first from the base: `model_<index>.glb` and the
    `ComponentPoseLayout` argument order."""
    return tuple(component_of(index, joint, mechanisms) for index, joint in enumerate(tree.joints))
