import re
from dataclasses import dataclass

INDEXED_KEY_PATTERN = re.compile(r"^(?P<name>.+)\[(?P<index>\d+)\]$")


@dataclass(frozen=True)
class KeySelector:
    """A log key plus which number inside its record to use: `Drive/States[1]` is the second
    number of `Drive/States`."""

    name: str
    index: int = 0

    @classmethod
    def parse(cls, text):
        match = INDEXED_KEY_PATTERN.match(text)
        if match is None:
            return cls(text.lstrip("/"))
        return cls(match["name"].lstrip("/"), int(match["index"]))
