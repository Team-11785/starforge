from dataclasses import dataclass

TODO_PREFIX = "TODO_"


@dataclass(frozen=True)
class CadConstant:
    """One named number (or text) for a mechanism, with what it means."""

    name: str
    value: object
    description: str

    @property
    def is_todo(self):
        return self.name.startswith(TODO_PREFIX)
