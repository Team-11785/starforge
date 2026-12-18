import math
from dataclasses import dataclass, field, replace

from starforge_tools.analysis.fit.feedforward_fitter import (
    ACCELERATION_GAIN,
    GRAVITY_GAIN,
    STATIC_GAIN,
    VELOCITY_GAIN,
)
from starforge_tools.analysis.gravity.gravity_model import GravityModel
from starforge_tools.analysis.gravity.no_gravity import NoGravity


@dataclass(frozen=True)
class MechanismModel:
    """The plant the twin rolls forward: V = kS·sign(v) + kV·v + kA·a + kG·g(θ), solved for a.

    It is the Java sim's DC motor (kV back-EMF, kA inertia, gravity as an equivalent voltage) plus
    Coulomb friction kS, which holds the mechanism still while |V − gravity| ≤ kS. Gains are in
    log units (radians or meters). clamps are applied in order to every requested voltage.
    """

    ks: float
    kv: float
    ka: float
    kg: float = 0.0
    gravity: GravityModel = field(default_factory=NoGravity)
    clamps: tuple = ()

    def __post_init__(self):
        if not self.ka > 0:
            raise ValueError(f"kA must be > 0 to roll the model forward (got {self.ka}); give it, or "
                             "inertia/mass with motor and gear_ratio, in the params file")

    def gains(self):
        return {STATIC_GAIN: self.ks, VELOCITY_GAIN: self.kv, ACCELERATION_GAIN: self.ka, GRAVITY_GAIN: self.kg}

    def with_gains(self, gains):
        return replace(
            self,
            ks=gains.get(STATIC_GAIN, self.ks),
            kv=gains.get(VELOCITY_GAIN, self.kv),
            ka=gains.get(ACCELERATION_GAIN, self.ka),
            kg=gains.get(GRAVITY_GAIN, self.kg),
        )

    def time_constant_s(self):
        return self.ka / self.kv if self.kv > 0 else math.inf

    def limited_volts(self, volts, velocity, interval_index):
        for voltage_clamp in self.clamps:
            volts = voltage_clamp.clamp(volts, self.kv * velocity, interval_index)
        return volts

    def driving_volts(self, volts, position):
        return volts - self.kg * self.gravity.load_scale(position)

    def friction_volts(self, velocity, driving_volts):
        if velocity != 0.0:
            return math.copysign(self.ks, velocity)
        return min(max(driving_volts, -self.ks), self.ks)

    def acceleration(self, volts, position, velocity):
        driving = self.driving_volts(volts, position)
        return (driving - self.friction_volts(velocity, driving) - self.kv * velocity) / self.ka

    def state_derivative(self, state, volts):
        position, velocity = state
        return velocity, self.acceleration(volts, position, velocity)

    def sticks(self, previous_velocity, next_velocity, volts, position):
        """True when friction stops a velocity that would otherwise cross zero within a step."""
        crossed_zero = previous_velocity * next_velocity < 0.0
        return crossed_zero and abs(self.driving_volts(volts, position)) <= self.ks
