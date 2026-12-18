import numpy as np

from starforge_tools.analysis.derivatives.derivative_estimator import DerivativeEstimator


class CentralDifference(DerivativeEstimator):
    """Plain differences: no smoothing, no lag. Noisy on real sensor data."""

    name = "central"

    def derivative(self, values, period_s):
        return np.gradient(values, period_s)

    def midpoint_derivative(self, values, period_s):
        return np.diff(values) / period_s
