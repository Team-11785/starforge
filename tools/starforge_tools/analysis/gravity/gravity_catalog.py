from starforge_tools.analysis.gravity.arm_gravity import ArmGravity
from starforge_tools.analysis.gravity.elevator_gravity import ElevatorGravity
from starforge_tools.analysis.gravity.no_gravity import NoGravity

GRAVITY_MODELS = {model.name: model for model in (NoGravity, ElevatorGravity, ArmGravity)}


def gravity_model_named(name):
    return GRAVITY_MODELS[name]()
