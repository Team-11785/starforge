from dataclasses import dataclass


@dataclass(frozen=True)
class ValueMatch:
    """Where a numeric literal sits in a file: [start, end) character offsets."""

    path: str
    start: int
    end: int
    line_number: int
    literal: str
