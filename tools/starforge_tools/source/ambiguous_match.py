from dataclasses import dataclass


@dataclass(frozen=True)
class AmbiguousMatch:
    """A name that matched more than one literal; none of them is patched."""

    name: str
    locations: list

    def to_dict(self):
        return {"name": self.name, "locations": self.locations}
