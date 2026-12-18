from dataclasses import dataclass

MICROSECONDS_PER_SECOND = 1e6


@dataclass(frozen=True)
class LogWindow:
    """A stretch of the log in microseconds; restarts counts the other auto runs that were cut."""

    start_us: int
    end_us: int
    restarts: int = 0

    @property
    def seconds(self) -> float:
        return (self.end_us - self.start_us) / MICROSECONDS_PER_SECOND

    def seconds_after_start(self, timestamp_us: int) -> float:
        return (timestamp_us - self.start_us) / MICROSECONDS_PER_SECOND
