from dataclasses import dataclass

from starforge_tools.io.cad.mate_limits import MateLimits


@dataclass(frozen=True, eq=False)
class CadMate:
    """A mate between two occurrences. Each frame is a 4x4 mate connector in its occurrence's frame;
    a group mate lists its members in `group_paths` instead."""

    feature_id: str
    name: str
    mate_type: object
    raw_type: str
    first_path: tuple = ()
    second_path: tuple = ()
    first_frame: object = None
    second_frame: object = None
    limits: MateLimits = None
    group_paths: tuple = ()
