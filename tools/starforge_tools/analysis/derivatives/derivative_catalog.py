from starforge_tools.analysis.derivatives.central_difference import CentralDifference
from starforge_tools.analysis.derivatives.savitzky_golay import SavitzkyGolay

DERIVATIVE_ESTIMATORS = {estimator.name: estimator for estimator in (SavitzkyGolay, CentralDifference)}


def derivative_estimator_named(name):
    return DERIVATIVE_ESTIMATORS[name]()
