from dataclasses import dataclass


@dataclass(frozen=True)
class MateLimits:
    """Travel of a mate in SI units: meters for a slider, radians for a revolute."""

    minimum: float
    maximum: float

    @property
    def travel(self):
        return self.maximum - self.minimum
