from dataclasses import dataclass


@dataclass(frozen=True, eq=False)
class CadAnalysis:
    """What `starforge cad` found: the joint tree, mechanisms in component order, warnings."""

    source: object
    tree: object
    mechanisms: tuple
    components: tuple
    warnings: tuple
