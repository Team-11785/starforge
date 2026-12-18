from dataclasses import dataclass

import numpy as np


@dataclass(frozen=True)
class TimeWindow:
    """A closed time interval in log seconds; `parse` reads `START:END` with either side open."""

    start_s: float = -np.inf
    end_s: float = np.inf

    @classmethod
    def parse(cls, text):
        start_text, _, end_text = text.partition(":")
        start_s = float(start_text) if start_text else -np.inf
        end_s = float(end_text) if end_text else np.inf
        return cls(start_s, end_s)

    def contains(self, times_s):
        return (times_s >= self.start_s) & (times_s <= self.end_s)


def inside_any_window(times_s, windows):
    if not windows:
        return np.ones(times_s.shape, dtype=bool)
    mask = np.zeros(times_s.shape, dtype=bool)
    for window in windows:
        mask |= window.contains(times_s)
    return mask
