from dataclasses import dataclass, field

from starforge_tools.analysis.derivatives.derivative_estimator import DerivativeEstimator
from starforge_tools.analysis.derivatives.savitzky_golay import SavitzkyGolay
from starforge_tools.analysis.gravity.gravity_model import GravityModel
from starforge_tools.analysis.gravity.no_gravity import NoGravity

DEFAULT_MIN_VELOCITY_FRACTION = 0.02
DEFAULT_MIN_ABS_VOLTAGE = 0.01
VOLTAGE_AT_INTERVAL_START = "start"
VOLTAGE_AT_INTERVAL_END = "end"
VOLTAGE_SAMPLES = (VOLTAGE_AT_INTERVAL_START, VOLTAGE_AT_INTERVAL_END)


@dataclass(frozen=True)
class FitSettings:
    """How samples are chosen and which model is fitted.

    min_velocity None means DEFAULT_MIN_VELOCITY_FRACTION of the largest |velocity| kept by the
    windows: near zero, sign(v) is unreliable so kS would be fitted from noise.

    voltage_sample says which logged voltage drove each interval between samples: the one at its
    end (the default: AdvantageKit inputs read back the voltage the controller applied during the
    loop before) or at its start (a voltage logged when it was commanded).
    """

    gravity: GravityModel = field(default_factory=NoGravity)
    derivative: DerivativeEstimator = field(default_factory=SavitzkyGolay)
    windows: tuple = ()
    min_velocity: float | None = None
    min_abs_voltage: float = DEFAULT_MIN_ABS_VOLTAGE
    period_s: float | None = None
    voltage_sample: str = VOLTAGE_AT_INTERVAL_END
