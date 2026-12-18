from dataclasses import asdict, dataclass


@dataclass(frozen=True)
class PlantEstimate:
    """Physical meaning of a fit. inertia is kg·m² for rotating fits and kg (moving mass) for
    linear ones; theoretical_kv is the motor-curve kV to compare against the fitted one."""

    inertia: float
    inertia_unit: str
    theoretical_kv: float
    fitted_to_theoretical_kv: float

    def to_dict(self):
        return asdict(self)
