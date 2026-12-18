from dataclasses import dataclass


@dataclass(frozen=True)
class TunedValue:
    """A value to write into source. name picks the target (`NAME` constant or
    `locator.method` builder call); origin says where the value came from."""

    name: str
    value: float
    origin: str = ""
