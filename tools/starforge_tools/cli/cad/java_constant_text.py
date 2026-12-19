import json
import math

SIGNIFICANT_DIGITS = 6
ROUNDING_NOISE = 1e-12
NEGATIVE_ZERO_TEXT = "-0.0"


def java_double(value):
    if math.isnan(value):
        return "Double.NaN"
    if abs(value) < ROUNDING_NOISE:
        return "0.0"
    text = repr(float(f"{value:.{SIGNIFICANT_DIGITS}g}"))
    return "0.0" if text == NEGATIVE_ZERO_TEXT else text


def java_type_and_literal(value):
    if isinstance(value, bool):
        return "boolean", "true" if value else "false"
    if isinstance(value, int):
        return "int", str(value)
    if isinstance(value, float):
        return "double", java_double(value)
    return "String", json.dumps(str(value), ensure_ascii=False)


def java_constant_lines(constant):
    java_type, literal = java_type_and_literal(constant.value)
    return [f"  /** {constant.description[:1].upper()}{constant.description[1:]}. */",
            f"  public static final {java_type} {constant.name} = {literal};"]
