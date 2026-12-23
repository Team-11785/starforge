from dataclasses import dataclass

from starforge_tools.analysis.trend.metric_kind import MetricKind


@dataclass(frozen=True)
class Drift:
    """The newest match is worse than the usual of the matches before it."""

    kind: MetricKind
    part: str
    usual: float
    latest: float
