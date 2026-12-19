import math
import re

QUANTITY = re.compile(r"^\s*(?P<number>[-+]?(\d+(\.\d*)?|\.\d+)([eE][-+]?\d+)?)\s*\*?\s*(?P<unit>[a-zA-Z]*)\s*$")
METERS_PER_UNIT = {"m": 1.0, "meter": 1.0, "cm": 0.01, "mm": 0.001, "in": 0.0254, "inch": 0.0254, "ft": 0.3048}
RADIANS_PER_UNIT = {"rad": 1.0, "radian": 1.0, "deg": math.pi / 180.0, "degree": math.pi / 180.0}
SI_PER_UNIT = {**METERS_PER_UNIT, **RADIANS_PER_UNIT, "": 1.0}


def quantity_in_si(expression):
    """`"600 mm"` → 0.6, `"-90 deg"` → -π/2. Returns None for expressions that are not a number
    and a unit (variables, arithmetic)."""
    match = QUANTITY.match(str(expression))
    if not match or match["unit"].lower() not in SI_PER_UNIT:
        return None
    return float(match["number"]) * SI_PER_UNIT[match["unit"].lower()]
