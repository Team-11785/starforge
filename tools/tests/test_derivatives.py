import unittest

import numpy as np

from starforge_tools.analysis.derivatives.central_difference import CentralDifference
from starforge_tools.analysis.derivatives.savitzky_golay import SavitzkyGolay

PERIOD_S = 0.02


class DerivativeTest(unittest.TestCase):
    def test_savitzky_golay_is_exact_on_a_parabola(self):
        times_s = np.arange(0, 2, PERIOD_S)
        derivative = SavitzkyGolay().derivative(3 * times_s**2 + times_s, PERIOD_S)
        np.testing.assert_allclose(derivative[3:-3], 6 * times_s[3:-3] + 1, atol=1e-9)

    def test_savitzky_golay_smooths_noise_better_than_central_difference(self):
        generator = np.random.default_rng(7)
        noisy = np.sin(np.arange(0, 4, PERIOD_S)) + generator.normal(0, 0.01, 200)
        truth = np.cos(np.arange(0, 4, PERIOD_S))
        smooth_error = np.std(SavitzkyGolay().derivative(noisy, PERIOD_S)[3:-3] - truth[3:-3])
        raw_error = np.std(CentralDifference().derivative(noisy, PERIOD_S)[3:-3] - truth[3:-3])
        self.assertLess(smooth_error, raw_error)


if __name__ == "__main__":
    unittest.main()
