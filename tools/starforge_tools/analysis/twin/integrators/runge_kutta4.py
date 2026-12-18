from starforge_tools.analysis.twin.integrators.integrator import Integrator, offset_state

HALF = 0.5
SIXTH = 1.0 / 6.0


class RungeKutta4(Integrator):
    """Classic fourth-order Runge-Kutta, the fixed-step cousin of the Java sim's `rkdp`."""

    name = "rk4"

    def step(self, derivative, state, step_s):
        k1 = derivative(state)
        k2 = derivative(offset_state(state, k1, HALF * step_s))
        k3 = derivative(offset_state(state, k2, HALF * step_s))
        k4 = derivative(offset_state(state, k3, step_s))
        return tuple(
            value + SIXTH * step_s * (a + 2 * b + 2 * c + d)
            for value, a, b, c, d in zip(state, k1, k2, k3, k4)
        )
