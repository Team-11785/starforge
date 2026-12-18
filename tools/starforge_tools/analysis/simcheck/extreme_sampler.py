from typing import Callable

from starforge_tools.analysis.simcheck.log_values import values_in
from starforge_tools.analysis.simcheck.log_window import LogWindow
from starforge_tools.analysis.simcheck.value_sampler import ValueSampler


class ExtremeSampler(ValueSampler):
    """The lowest (min) or highest (max) value inside the window."""

    def __init__(self, pick: Callable, description: str):
        self.pick = pick
        self.description = description

    @classmethod
    def lowest(cls) -> "ExtremeSampler":
        return cls(min, "lowest")

    @classmethod
    def highest(cls) -> "ExtremeSampler":
        return cls(max, "highest")

    def sample(self, log: dict, series: list, window: LogWindow) -> float:
        return self.pick(values_in(series, window.start_us, window.end_us))
