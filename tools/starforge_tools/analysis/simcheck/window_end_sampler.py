from starforge_tools.analysis.simcheck.log_values import value_at
from starforge_tools.analysis.simcheck.log_window import LogWindow
from starforge_tools.analysis.simcheck.value_sampler import ValueSampler


class WindowEndSampler(ValueSampler):
    description = "at the end"

    def sample(self, log: dict, series: list, window: LogWindow) -> float:
        return value_at(series, window.end_us)
