from dataclasses import dataclass


@dataclass(frozen=True)
class CadSource:
    """Where the CAD numbers came from, for the generated files' headers."""

    url: str
    document_name: str
    element_name: str
    microversion: str
