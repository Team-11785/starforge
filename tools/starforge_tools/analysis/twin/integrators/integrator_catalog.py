from starforge_tools.analysis.twin.integrators.explicit_euler import ExplicitEuler
from starforge_tools.analysis.twin.integrators.runge_kutta4 import RungeKutta4

INTEGRATORS = {integrator.name: integrator for integrator in (RungeKutta4, ExplicitEuler)}


def integrator_named(name):
    return INTEGRATORS[name]()
