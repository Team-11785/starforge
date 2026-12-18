from dataclasses import dataclass, field

from starforge_tools.analysis.tracking.differences.difference_rule import DifferenceRule
from starforge_tools.analysis.tracking.differences.linear_difference import LinearDifference

DEFAULT_RISE_LOW_FRACTION = 0.1
DEFAULT_RISE_HIGH_FRACTION = 0.9
DEFAULT_MIN_SEGMENT_S = 0.1
DEFAULT_STEADY_STATE_FRACTION = 0.2
DEFAULT_MIN_STEP_FRACTION_OF_RANGE = 0.05
DEFAULT_TOLERANCE_FRACTION_OF_STEP = 0.05


@dataclass(frozen=True)
class TrackingSettings:
    """min_step None means DEFAULT_MIN_STEP_FRACTION_OF_RANGE of the setpoint's range; tolerance
    None means DEFAULT_TOLERANCE_FRACTION_OF_STEP of each step's size."""

    min_step: float | None = None
    tolerance: float | None = None
    rise_low_fraction: float = DEFAULT_RISE_LOW_FRACTION
    rise_high_fraction: float = DEFAULT_RISE_HIGH_FRACTION
    min_segment_s: float = DEFAULT_MIN_SEGMENT_S
    steady_state_fraction: float = DEFAULT_STEADY_STATE_FRACTION
    difference: DifferenceRule = field(default_factory=LinearDifference)
    period_s: float | None = None
