from dataclasses import dataclass

DEFAULT_GAIN_UNITS = "radian"


@dataclass(frozen=True)
class ModelParams:
    """A mechanism model as written in config or a `starforge fit --json` file.

    units says what kV and kA are "per": radian or meter (the log's units, no conversion),
    rotation (of the mechanism, Phoenix's mechanism units) or motor_rotation (Phoenix rotor
    units, needs gear_ratio). kV and kA may be left out when motor, gear_ratio and inertia (kg·m²,
    or moving mass in kg with radius_m) give them from physics, like `FeedforwardFromModel`.
    stator_limit_amps (per motor) adds the Java sim's stator current clamp.
    """

    ks: float = 0.0
    kv: float | None = None
    ka: float | None = None
    kg: float = 0.0
    gravity: str = "none"
    units: str = DEFAULT_GAIN_UNITS
    motor: str | None = None
    gear_ratio: float | None = None
    motor_count: int = 1
    radius_m: float | None = None
    inertia: float | None = None
    stator_limit_amps: float | None = None
