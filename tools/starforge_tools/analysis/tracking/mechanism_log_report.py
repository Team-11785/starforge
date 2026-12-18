from dataclasses import dataclass


@dataclass(frozen=True)
class MechanismLogReport:
    """Every step of one mechanism in one log, plus their summaries by metric."""

    mechanism: str
    log_path: str
    steps: list
    summaries: dict

    def median(self, metric):
        return self.summaries[metric].median

    def to_dict(self):
        return {
            "mechanism": self.mechanism,
            "log": self.log_path,
            "steps": [step.to_dict() for step in self.steps],
            "summaries": {metric: summary.to_dict() for metric, summary in self.summaries.items()},
        }
