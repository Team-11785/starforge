from starforge_tools.analysis.motors.plant_estimate import PlantEstimate

ROTATIONAL_INERTIA_UNIT = "kg*m^2"
LINEAR_MASS_UNIT = "kg"


def length_scale(drive):
    return drive.radius_m if drive.is_linear else 1.0


def inertia_from_ka(ka, drive):
    """V = (R / (n·G·kT))·τ for a geared DC motor and τ = J·α, so kA = R·J / (n·G·kT).

    Linear units divide α by the radius once more, so m = kA·n·G·kT / (R·r).
    """
    return ka * drive.total_torque_constant / (drive.motor.resistance_ohm * length_scale(drive))


def ka_from_inertia(inertia, drive):
    """The inverse of inertia_from_ka: the kA a known inertia (or moving mass) gives."""
    return inertia * drive.motor.resistance_ohm * length_scale(drive) / drive.total_torque_constant


def theoretical_kv(drive):
    """Back-EMF: V = ω_motor / Kv = G·ω / Kv, and ω = v / r in linear units."""
    return drive.gear_ratio / (drive.motor.velocity_constant_rad_per_s_per_volt * length_scale(drive))


def estimate_plant(ka, kv, drive):
    expected_kv = theoretical_kv(drive)
    return PlantEstimate(
        inertia=inertia_from_ka(ka, drive),
        inertia_unit=LINEAR_MASS_UNIT if drive.is_linear else ROTATIONAL_INERTIA_UNIT,
        theoretical_kv=expected_kv,
        fitted_to_theoretical_kv=kv / expected_kv,
    )
