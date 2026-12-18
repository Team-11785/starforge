from dataclasses import dataclass, field

from starforge_tools.analysis.fit.fit_settings import VOLTAGE_AT_INTERVAL_END
from starforge_tools.analysis.tracking.differences.difference_rule import DifferenceRule
from starforge_tools.analysis.tracking.differences.linear_difference import LinearDifference
from starforge_tools.analysis.twin.integrators.integrator import Integrator
from starforge_tools.analysis.twin.integrators.runge_kutta4 import RungeKutta4

DEFAULT_HORIZON_S = 0.5
DEFAULT_MIN_SUBSTEPS = 4


@dataclass(frozen=True)
class TwinSettings:
    """How the twin check rolls the model forward.

    horizon_s: the model restarts from the measured state this often, so one early mistake does
    not hide every later one. min_substeps: integrator steps per log period; more are used when
    the model's time constant kA/kV is short enough to make a coarser step unstable.
    difference: how position error is measured (plain, or wrapped angles for a steer).
    voltage_sample: which logged voltage drove each interval, as in `starforge fit`.
    """

    horizon_s: float = DEFAULT_HORIZON_S
    integrator: Integrator = field(default_factory=RungeKutta4)
    min_substeps: int = DEFAULT_MIN_SUBSTEPS
    difference: DifferenceRule = field(default_factory=LinearDifference)
    voltage_sample: str = VOLTAGE_AT_INTERVAL_END
    windows: tuple = ()
    period_s: float | None = None
    include_disabled: bool = False
