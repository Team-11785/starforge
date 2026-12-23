from dataclasses import dataclass, replace
from typing import Optional


@dataclass(frozen=True)
class DsPlan:
    """A timeline of Driver Station steps, and the name of the OpMode to pick before the first one."""

    name: str
    steps: tuple
    op_mode: Optional[str] = None

    @property
    def total_seconds(self) -> float:
        return sum(step.seconds for step in self.steps)

    def with_op_mode(self, op_mode: Optional[str]) -> "DsPlan":
        return replace(self, op_mode=op_mode)
