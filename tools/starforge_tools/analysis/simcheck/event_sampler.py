from starforge_tools.analysis.simcheck.event_triggers import trigger_named
from starforge_tools.analysis.simcheck.log_values import number_series, value_at
from starforge_tools.analysis.simcheck.log_window import LogWindow
from starforge_tools.analysis.simcheck.value_sampler import ValueSampler


class EventSampler(ValueSampler):
    """The value when another key first turned true (first_true) or first changed (first_change)
    inside the window, for example the elevator height when the roller started ejecting."""

    def __init__(self, event_key: str, trigger: str, index: int = 0):
        self.event_key = event_key
        self.trigger = trigger_named(trigger)
        self.trigger_name = trigger
        self.index = index
        self.description = f"when {event_key} {trigger.replace('_', ' ')}"

    def sample(self, log: dict, series: list, window: LogWindow) -> float:
        event_series = number_series(log, self.event_key, self.index)
        event_time = self.trigger(event_series, window.start_us, window.end_us)
        if event_time is None:
            raise ValueError(f"{self.event_key} had no {self.trigger_name.replace('_', ' ')} in the window")
        return value_at(series, event_time)
