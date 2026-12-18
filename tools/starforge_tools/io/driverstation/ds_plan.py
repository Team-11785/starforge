from dataclasses import dataclass, replace
from typing import Optional

from starforge_tools.io.driverstation.chooser_selection import ChooserSelection


@dataclass(frozen=True)
class DsPlan:
    """A timeline of Driver Station steps, and the chooser option to pick before the first one."""

    name: str
    steps: tuple
    chooser: Optional[ChooserSelection] = None

    @property
    def total_seconds(self) -> float:
        return sum(step.seconds for step in self.steps)

    def with_chooser(self, chooser: Optional[ChooserSelection]) -> "DsPlan":
        return replace(self, chooser=chooser)
