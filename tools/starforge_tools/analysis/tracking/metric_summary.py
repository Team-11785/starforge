from dataclasses import asdict, dataclass


@dataclass(frozen=True)
class MetricSummary:
    median: float | None
    p95: float | None
    count: int

    def to_dict(self):
        return asdict(self)
