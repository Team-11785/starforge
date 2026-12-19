from dataclasses import dataclass, field

from starforge_tools.io.cad.cad_source import CadSource


@dataclass(frozen=True, eq=False)
class CadSnapshot:
    """Everything read from one CAD assembly: placed parts, mates, part masses and configuration
    numbers by name. `notes` holds problems found while reading."""

    source: CadSource
    occurrences: tuple
    mates: tuple
    masses: dict
    variables: dict
    notes: tuple = field(default_factory=tuple)
