from abc import ABC, abstractmethod


class Integrator(ABC):
    """Strategy: one fixed step of a state (position, velocity) under a derivative function."""

    name = ""

    @abstractmethod
    def step(self, derivative, state, step_s):
        """The state step_s later; derivative(state) returns (d position, d velocity)."""


def offset_state(state, slope, scale):
    return (state[0] + scale * slope[0], state[1] + scale * slope[1])
