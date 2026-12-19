from dataclasses import dataclass


@dataclass(frozen=True, eq=False)
class Component:
    """One AdvantageScope model component (`model_<index>.glb`) and the pose source that drives it."""

    index: int
    label: str
    joint: object
    pose_source: str
