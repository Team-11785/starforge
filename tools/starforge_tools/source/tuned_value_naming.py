import re
from dataclasses import replace

CAMEL_BOUNDARY = re.compile(r"(?<=[a-z0-9])(?=[A-Z])|(?<=[A-Z])(?=[A-Z][a-z])")


def constant_name_of(text):
    """`RateDegreesPerSec` → `RATE_DEGREES_PER_SEC`; spaces and dashes become underscores."""
    words = re.split(r"[\s\-]+", text.strip())
    return "_".join(CAMEL_BOUNDARY.sub("_", word).upper() for word in words if word)


def prefixed(name, name_prefix):
    return name_prefix + name.upper() if name_prefix else name


def renamed(tuned_value, renames, name_prefix):
    target = renames.get(tuned_value.name) or renames.get(tuned_value.origin)
    return replace(tuned_value, name=target or prefixed(tuned_value.name, name_prefix))


def apply_naming(tuned_values, renames, name_prefix=""):
    """Renames by current name or by origin key. Names not renamed get the prefix and are
    upper-cased with it, so fit gain `kS` with prefix `DRIVE_` targets `DRIVE_KS`."""
    return [renamed(tuned_value, renames, name_prefix) for tuned_value in tuned_values]
