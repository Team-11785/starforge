from dataclasses import dataclass


@dataclass(frozen=True)
class PartReference:
    """One part as Onshape stores it: the same reference twice is the same geometry and mass."""

    document_id: str
    microversion: str
    element_id: str
    part_id: str
    configuration: str = ""
    version_id: str = ""
