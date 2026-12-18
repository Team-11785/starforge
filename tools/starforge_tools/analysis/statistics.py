import numpy as np

MEDIAN_PERCENT = 50
P95_PERCENT = 95


def finite_values(values):
    array = np.asarray([value for value in values if value is not None], dtype=float)
    return array[np.isfinite(array)]


def median_of(values):
    finite = finite_values(values)
    return float(np.percentile(finite, MEDIAN_PERCENT)) if finite.size else None


def p95_of(values):
    finite = finite_values(values)
    return float(np.percentile(finite, P95_PERCENT)) if finite.size else None
