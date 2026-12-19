from dataclasses import dataclass


@dataclass(frozen=True, eq=False)
class RigidLink:
    """Parts that move together: top-level instances joined by fastened or group mates."""

    index: int
    occurrences: tuple

    @property
    def name(self):
        return self.occurrences[0].name if self.occurrences else f"link {self.index}"

    @property
    def is_fixed(self):
        return any(occurrence.fixed for occurrence in self.occurrences)
