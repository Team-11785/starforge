from dataclasses import dataclass

from starforge_tools.io.time_series import TimeSeries


@dataclass(frozen=True)
class TwinSignals:
    """The logged signals of one mechanism. position is optional unless gravity needs the angle;
    enabled and battery are optional robot-wide signals."""

    voltage: TimeSeries
    velocity: TimeSeries
    position: TimeSeries | None = None
    enabled: TimeSeries | None = None
    battery: TimeSeries | None = None

    def motion_series(self):
        candidates = (self.voltage, self.velocity, self.position)
        return [series for series in candidates if series is not None]
