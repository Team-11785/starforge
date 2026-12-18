import math

FULL_TURN_RAD = 2 * math.pi


def radian_scale(gear_ratio):
    return 1.0


def rotation_scale(gear_ratio):
    return 1.0 / FULL_TURN_RAD


def motor_rotation_scale(gear_ratio):
    if gear_ratio is None:
        raise ValueError("units 'motor_rotation' needs gear_ratio")
    return gear_ratio / FULL_TURN_RAD


GAIN_UNIT_SCALES = {
    "radian": radian_scale,
    "meter": radian_scale,
    "rotation": rotation_scale,
    "motor_rotation": motor_rotation_scale,
}


def log_unit_scale(units, gear_ratio):
    """Multiplies kV and kA given per `units` into per log unit (radian or meter): V/(rot/s) is
    V/(2π rad/s), and a rotor turns gear_ratio times per mechanism turn."""
    if units not in GAIN_UNIT_SCALES:
        raise ValueError(f"unknown units '{units}'; use one of {', '.join(sorted(GAIN_UNIT_SCALES))}")
    return GAIN_UNIT_SCALES[units](gear_ratio)
