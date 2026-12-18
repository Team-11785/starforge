from dataclasses import dataclass


@dataclass(frozen=True)
class EdgeSummary:
    """All runs along one edge: how often, and how long in total and at worst."""

    name: str
    count: int
    total_s: float
    max_s: float
