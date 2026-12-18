from dataclasses import asdict, dataclass


@dataclass(frozen=True)
class Regression:
    """A metric median that got worse than its baseline by more than the allowed margin."""

    mechanism: str
    metric: str
    log_path: str
    baseline: float
    current: float

    def to_dict(self):
        return asdict(self)
