from dataclasses import dataclass


@dataclass(frozen=True)
class KeySummary:
    """One numeric log key: how many samples, the span they cover in seconds, and how many numbers
    each sample holds (more than 1 means an array or struct, addressed with `[index]`)."""

    name: str
    sample_count: int
    first_s: float
    last_s: float
    width: int
