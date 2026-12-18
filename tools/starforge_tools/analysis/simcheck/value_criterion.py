import math
from dataclasses import dataclass

from starforge_tools.analysis.simcheck.criterion import Criterion
from starforge_tools.analysis.simcheck.criterion_result import CriterionResult
from starforge_tools.analysis.simcheck.log_values import number_series
from starforge_tools.analysis.simcheck.value_bounds import ValueBounds
from starforge_tools.analysis.simcheck.value_sampler import ValueSampler
from starforge_tools.analysis.simcheck.window_choice import window_named

DEGREES = "deg"
NO_CONVERSION = ""


@dataclass
class ValueCriterion(Criterion):
    """One number from the log (picked by the sampler inside the window) within bounds. With
    unit "deg" the logged radians are shown and graded in degrees."""

    name: str
    key: str
    sampler: ValueSampler
    bounds: ValueBounds
    window: str
    index: int = 0
    unit: str = NO_CONVERSION

    def grade(self, log: dict) -> CriterionResult:
        window = window_named(log, self.window)
        value = self.displayed(self.sampler.sample(log, number_series(log, self.key, self.index), window))
        suffix = f" {self.unit}" if self.unit else ""
        detail = f"{self.sampler.description} {value:.4g}{suffix} vs {self.bounds.describe(suffix)}"
        return CriterionResult(self.name, self.bounds.contains(value), detail)

    def displayed(self, value: float) -> float:
        return math.degrees(value) if self.unit == DEGREES else value
