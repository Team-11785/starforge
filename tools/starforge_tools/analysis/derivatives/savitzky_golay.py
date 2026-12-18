import numpy as np

from starforge_tools.analysis.derivatives.derivative_estimator import DerivativeEstimator

DEFAULT_HALF_WINDOW = 3
DEFAULT_POLYNOMIAL_ORDER = 2
FIRST_DERIVATIVE_ROW = 1
HALF_SAMPLE = 0.5


def slope_weights(offsets, polynomial_order):
    """Weights that give the slope at offset 0 of a least-squares polynomial through the window."""
    vandermonde = np.vander(offsets, polynomial_order + 1, increasing=True)
    return np.linalg.pinv(vandermonde)[FIRST_DERIVATIVE_ROW]


def sliding_slope(values, weights, period_s):
    return np.correlate(values, weights, mode="valid") / period_s


class SavitzkyGolay(DerivativeEstimator):
    """Smoothed derivative with no phase lag: fits a polynomial over a sliding window.

    Near the ends, where the window does not fit, plain differences are used.
    """

    name = "savgol"

    def __init__(self, half_window=DEFAULT_HALF_WINDOW, polynomial_order=DEFAULT_POLYNOMIAL_ORDER):
        self.half_window = half_window
        self.reach_samples = half_window
        centred_offsets = np.arange(-half_window, half_window + 1, dtype=float)
        midpoint_offsets = np.arange(-half_window, half_window, dtype=float) + HALF_SAMPLE
        self.sample_weights = slope_weights(centred_offsets, polynomial_order)
        self.midpoint_weights = slope_weights(midpoint_offsets, polynomial_order)

    def derivative(self, values, period_s):
        result = np.gradient(values, period_s)
        if values.size > 2 * self.half_window:
            result[self.half_window : -self.half_window] = sliding_slope(values, self.sample_weights, period_s)
        return result

    def midpoint_derivative(self, values, period_s):
        result = np.diff(values) / period_s
        if values.size >= 2 * self.half_window:
            interior_end = result.size - (self.half_window - 1)
            result[self.half_window - 1 : interior_end] = sliding_slope(values, self.midpoint_weights, period_s)
        return result
