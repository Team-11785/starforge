from starforge_tools.analysis.statistics import median_of
from starforge_tools.analysis.trend.drift import Drift

MIN_EARLIER_MATCHES = 2


def usual_value(earlier, key):
    """The median over the earlier matches, or None with too few to call anything usual."""
    values = [match.values[key] for match in earlier if key in match.values]
    return median_of(values) if len(values) >= MIN_EARLIER_MATCHES else None


def find_drifts(matches):
    *earlier, latest = matches
    drifts = []
    for key, value in latest.values.items():
        kind, part = key
        usual = usual_value(earlier, key)
        if usual is not None and kind.is_drift(usual, value):
            drifts.append(Drift(kind, part, usual, value))
    return drifts
