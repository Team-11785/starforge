from dataclasses import dataclass


@dataclass(frozen=True)
class MatchHealth:
    """One log's numbers: {(MetricKind, what it was measured on): value}."""

    label: str
    values: dict

    def worst(self, kind):
        """The worst (part, value) of a kind, or None when the log has none."""
        measured = [(part, value) for (its_kind, part), value in self.values.items() if its_kind == kind]
        if not measured:
            return None
        pick = max if kind.higher_is_worse else min
        return pick(measured, key=lambda part_and_value: part_and_value[1])
