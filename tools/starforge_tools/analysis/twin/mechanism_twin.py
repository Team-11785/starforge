from dataclasses import dataclass


@dataclass(frozen=True)
class MechanismTwin:
    """The twin check of one named mechanism, with the fit-based correction when it was run.
    wrapped marks a position that wraps at ±π (a swerve steer)."""

    name: str
    result: object
    correction: object | None
    trace: object
    wrapped: bool = False

    def to_dict(self, region_limit=None):
        data = {"name": self.name, **self.result.to_dict(region_limit)}
        if self.correction is not None:
            data["correction"] = self.correction.to_dict(self.result)
        return data
