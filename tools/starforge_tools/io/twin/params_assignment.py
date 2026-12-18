import re
from dataclasses import dataclass, field

TRAILING_DIGITS = re.compile(r"\d+$")


@dataclass(frozen=True)
class ParamsAssignment:
    """Which params file each mechanism uses: `NAME=PATH` for one mechanism, `steer=PATH` for
    every steerN, and a bare `PATH` for any mechanism without its own."""

    by_name: dict = field(default_factory=dict)
    default_path: str | None = None

    @classmethod
    def parse(cls, texts):
        by_name, default_path = {}, None
        for text in texts:
            name, separator, path = text.partition("=")
            if separator:
                by_name[name.strip()] = path.strip()
            else:
                default_path = text.strip()
        return cls(by_name, default_path)

    def path_for(self, mechanism_name):
        family = TRAILING_DIGITS.sub("", mechanism_name)
        path = self.by_name.get(mechanism_name) or self.by_name.get(family) or self.default_path
        if path is None:
            raise ValueError(f"no --params for mechanism '{mechanism_name}'")
        return path
