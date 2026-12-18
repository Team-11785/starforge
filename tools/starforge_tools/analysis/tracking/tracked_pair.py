from dataclasses import dataclass

PAIR_FORMAT = "NAME=SETPOINT_KEY,MEASUREMENT_KEY"


@dataclass(frozen=True)
class TrackedPair:
    """A mechanism to grade: which logged setpoint it follows and what was measured."""

    name: str
    setpoint_key: str
    measurement_key: str

    @classmethod
    def parse(cls, text):
        name, separator, keys = text.partition("=")
        setpoint_key, comma, measurement_key = keys.partition(",")
        if not (separator and comma and name and setpoint_key and measurement_key):
            raise ValueError(f"expected {PAIR_FORMAT}, got '{text}'")
        return cls(name, setpoint_key, measurement_key)
