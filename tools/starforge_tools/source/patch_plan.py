from dataclasses import dataclass


@dataclass(frozen=True)
class PatchPlan:
    """What saveback would do: patched file texts by path, plus what it refused to touch."""

    changes: list
    unmatched: list
    ambiguous: list
    patched_texts: dict

    @property
    def is_complete(self):
        return not self.unmatched and not self.ambiguous

    def to_dict(self):
        return {
            "changes": [change.to_dict() for change in self.changes],
            "unmatched": self.unmatched,
            "ambiguous": [match.to_dict() for match in self.ambiguous],
        }
