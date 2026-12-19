SOURCE_KEYS = ("url", "document_name", "element_name", "microversion")


def source_summary(source):
    return {key: getattr(source, key) for key in SOURCE_KEYS}


def mechanism_summary(mechanism):
    return {"kind": mechanism.kind.value,
            "constants": {constant.name: constant.value for constant in mechanism.constants}}


def cad_summary(analysis):
    """The analysis as plain JSON data (`cad.json`), the input of `starforge cad --diff`."""
    return {"source": source_summary(analysis.source),
            "mechanisms": {mechanism.name: mechanism_summary(mechanism) for mechanism in analysis.mechanisms},
            "components": [component.label for component in analysis.components],
            "warnings": list(analysis.warnings)}
