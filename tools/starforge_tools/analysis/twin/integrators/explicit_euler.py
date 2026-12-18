from starforge_tools.analysis.twin.integrators.integrator import Integrator, offset_state


class ExplicitEuler(Integrator):
    """First order; only useful to check that the answer does not depend on the integrator."""

    name = "euler"

    def step(self, derivative, state, step_s):
        return offset_state(state, derivative(state), step_s)
