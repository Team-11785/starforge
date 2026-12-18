from dataclasses import dataclass
from typing import Optional


@dataclass(frozen=True)
class ValueBounds:
    """Pass when the value is expected ± tolerance, and/or at least / at most a limit."""

    expected: Optional[float] = None
    tolerance: float = 0.0
    at_least: Optional[float] = None
    at_most: Optional[float] = None

    def __post_init__(self):
        if self.expected is None and self.at_least is None and self.at_most is None:
            raise ValueError("a value criterion needs expected, at_least or at_most")

    def contains(self, value: float) -> bool:
        near = self.expected is None or abs(value - self.expected) <= self.tolerance
        above = self.at_least is None or value >= self.at_least
        below = self.at_most is None or value <= self.at_most
        return near and above and below

    def describe(self, unit: str) -> str:
        parts = []
        if self.expected is not None:
            parts.append(f"{self.expected:g} ± {self.tolerance:g}{unit}")
        if self.at_least is not None:
            parts.append(f">= {self.at_least:g}{unit}")
        if self.at_most is not None:
            parts.append(f"<= {self.at_most:g}{unit}")
        return " and ".join(parts)
