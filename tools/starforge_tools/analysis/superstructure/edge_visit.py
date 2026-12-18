from dataclasses import dataclass


@dataclass(frozen=True)
class EdgeVisit:
    """One run along a superstructure edge, from the log's Edge key."""

    name: str
    start_s: float
    seconds: float
    outcome: str
