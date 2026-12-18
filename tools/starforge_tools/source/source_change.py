from dataclasses import asdict, dataclass


@dataclass(frozen=True)
class SourceChange:
    name: str
    path: str
    line_number: int
    old_literal: str
    new_literal: str

    @property
    def changes_text(self):
        return self.old_literal != self.new_literal

    def to_dict(self):
        return asdict(self)
