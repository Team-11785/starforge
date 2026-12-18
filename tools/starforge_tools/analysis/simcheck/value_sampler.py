from abc import ABC, abstractmethod

from starforge_tools.analysis.simcheck.log_window import LogWindow


class ValueSampler(ABC):
    """Strategy: which single value of a key's series a value criterion grades."""

    description = ""

    @abstractmethod
    def sample(self, log: dict, series: list, window: LogWindow) -> float:
        """The value to grade; series is [(timestamp_us, number)] of the graded key."""
