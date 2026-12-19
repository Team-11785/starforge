import math

RELATIVE_TOLERANCE = 1e-9


def same_value(old, new):
    if isinstance(old, float) and isinstance(new, float):
        return (math.isnan(old) and math.isnan(new)) or math.isclose(old, new, rel_tol=RELATIVE_TOLERANCE)
    return old == new


def constant_changes(name, old, new):
    changes = []
    for key in sorted(set(old) | set(new)):
        if key not in old:
            changes.append(f"{name}.{key}: added {new[key]!r}")
        elif key not in new:
            changes.append(f"{name}.{key}: removed (was {old[key]!r})")
        elif not same_value(old[key], new[key]):
            changes.append(f"{name}.{key}: {old[key]!r} -> {new[key]!r}")
    return changes


def summary_changes(old, new):
    """Readable changes between two `cad.json` summaries, mechanism by mechanism."""
    changes = []
    old_mechanisms, new_mechanisms = old["mechanisms"], new["mechanisms"]
    for name in sorted(set(old_mechanisms) | set(new_mechanisms)):
        if name not in old_mechanisms:
            changes.append(f"{name}: new {new_mechanisms[name]['kind']}")
        elif name not in new_mechanisms:
            changes.append(f"{name}: removed")
        else:
            changes.extend(constant_changes(name, old_mechanisms[name]["constants"], new_mechanisms[name]["constants"]))
    if old.get("components") != new.get("components"):
        changes.append(f"component order: {old.get('components')} -> {new.get('components')}")
    return changes
