from dataclasses import dataclass

from starforge_tools.io.time_series import TimeSeries


@dataclass(frozen=True)
class FitSignals:
    """The raw logged signals the fit reads. Either velocity or position must be present; the
    angle is only read by gravity models that need it."""

    voltage: TimeSeries
    velocity: TimeSeries | None = None
    position: TimeSeries | None = None
    angle: TimeSeries | None = None

    def present(self):
        candidates = (self.voltage, self.velocity, self.position, self.angle)
        return [series for series in candidates if series is not None]
