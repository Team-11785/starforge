from dataclasses import dataclass

SPEC_FORMAT = "NAME=voltageKey,positionKey,velocityKey"
KEY_COUNT = 3


@dataclass(frozen=True)
class MechanismSpec:
    """Which log keys describe one mechanism. position_key may be empty (`V,,vel`); wrapped marks
    a position that wraps at ±π, like a swerve steer."""

    name: str
    voltage_key: str
    position_key: str | None
    velocity_key: str
    wrapped: bool = False

    @classmethod
    def parse(cls, text):
        name, separator, keys_text = text.partition("=")
        keys = keys_text.split(",")
        if not separator or len(keys) != KEY_COUNT or not keys[0] or not keys[2]:
            raise ValueError(f"mechanism '{text}' is not {SPEC_FORMAT}")
        voltage_key, position_key, velocity_key = (key.strip() for key in keys)
        return cls(name.strip(), voltage_key, position_key or None, velocity_key)
