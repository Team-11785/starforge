from starforge_tools.io.twin.mechanism_spec import MechanismSpec

MODULE_PREFIX = "Drive/Module"
STEER_NAME = "steer"
DRIVE_NAME = "drive"


def steer_spec(module):
    prefix = f"{MODULE_PREFIX}{module}"
    return MechanismSpec(f"{STEER_NAME}{module}", f"{prefix}/TurnAppliedVolts", f"{prefix}/TurnPosition",
                         f"{prefix}/TurnVelocityRadPerSec", wrapped=True)


def drive_spec(module):
    prefix = f"{MODULE_PREFIX}{module}"
    return MechanismSpec(f"{DRIVE_NAME}{module}", f"{prefix}/DriveAppliedVolts", f"{prefix}/DrivePositionRad",
                         f"{prefix}/DriveVelocityRadPerSec")


def swerve_specs(modules):
    """AdvantageKit swerve template keys: steer N in radians (wrapped), drive N in wheel radians."""
    return [spec for module in modules for spec in (steer_spec(module), drive_spec(module))]
