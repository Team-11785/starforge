from dataclasses import dataclass


@dataclass(frozen=True)
class KeyComparison:
    """One output key: how many values had a timestamp in both logs, and how many differed."""

    key: str
    compared: int
    mismatched: int
