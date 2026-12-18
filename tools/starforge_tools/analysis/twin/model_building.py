from starforge_tools.analysis.gravity.gravity_catalog import gravity_model_named
from starforge_tools.analysis.motors.motor_catalog import MOTORS
from starforge_tools.analysis.motors.motor_drive import MotorDrive
from starforge_tools.analysis.motors.plant_estimation import ka_from_inertia, theoretical_kv
from starforge_tools.analysis.twin.clamps.battery_clamp import BatteryClamp
from starforge_tools.analysis.twin.clamps.stator_current_clamp import StatorCurrentClamp
from starforge_tools.analysis.twin.gain_units import log_unit_scale
from starforge_tools.analysis.twin.mechanism_model import MechanismModel


def motor_drive_of(params):
    if params.motor is None or params.gear_ratio is None:
        return None
    if params.motor not in MOTORS:
        raise ValueError(f"unknown motor '{params.motor}'; use one of {', '.join(sorted(MOTORS))}")
    return MotorDrive(MOTORS[params.motor], params.gear_ratio, params.motor_count, params.radius_m)


def velocity_gain(params, drive, scale):
    if params.kv is not None:
        return params.kv * scale
    if drive is None:
        raise ValueError("kV missing: give kV, or motor and gear_ratio")
    return theoretical_kv(drive)


def acceleration_gain(params, drive, scale):
    """A kA of 0 (common in TunerConstants) means "not tuned", so inertia is used when given."""
    if params.ka:
        return params.ka * scale
    if drive is not None and params.inertia is not None:
        return ka_from_inertia(params.inertia, drive)
    return params.ka or 0.0


def clamps_of(params, drive, interval_battery_volts):
    clamps = []
    if params.stator_limit_amps is not None:
        if drive is None:
            raise ValueError("stator_limit_amps needs motor and gear_ratio")
        clamps.append(StatorCurrentClamp.for_drive(drive, params.stator_limit_amps))
    if interval_battery_volts is not None:
        clamps.append(BatteryClamp(interval_battery_volts))
    return tuple(clamps)


def build_model(params, interval_battery_volts=None):
    """Turns config/fit parameters into a model in log units, current clamp before battery clamp
    as in the Java `SimMotorDriver`."""
    drive = motor_drive_of(params)
    scale = log_unit_scale(params.units, params.gear_ratio)
    return MechanismModel(
        ks=params.ks,
        kv=velocity_gain(params, drive, scale),
        ka=acceleration_gain(params, drive, scale),
        kg=params.kg,
        gravity=gravity_model_named(params.gravity),
        clamps=clamps_of(params, drive, interval_battery_volts),
    )
