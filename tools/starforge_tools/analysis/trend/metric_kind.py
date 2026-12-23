from dataclasses import dataclass


@dataclass(frozen=True)
class MetricKind:
    """What a number measures and how big a change is worth a look.

    allowed_change is in the metric's own unit; allowed_fraction is a share of the usual value.
    The larger of the two is the margin."""

    name: str
    text: str
    allowed_change: float
    allowed_fraction: float = 0.0
    higher_is_worse: bool = True

    def worsening(self, usual, latest):
        return latest - usual if self.higher_is_worse else usual - latest

    def is_drift(self, usual, latest):
        return self.worsening(usual, latest) > max(self.allowed_change, self.allowed_fraction * abs(usual))

    def format(self, value):
        return self.text.format(value)


LOWEST_BATTERY = MetricKind("lowest battery", "{:.1f} V", 0.7, higher_is_worse=False)
SLOW_LOOPS = MetricKind("slow loops", "{:.1%}", 0.01)
HOTTEST = MetricKind("hottest", "{:.0f} C", 10.0)
DISCONNECTED = MetricKind("disconnected", "{:.1%}", 0.005)
MEAN_CURRENT = MetricKind("mean current", "{:.1f} A", 2.0, allowed_fraction=0.3)
