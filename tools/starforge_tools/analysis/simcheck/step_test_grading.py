from starforge_tools.analysis.simcheck.step_test_result import StepTestResult
from starforge_tools.io.wpilog_reader import numeric_series

STEP_TEST_PREFIX = "RealOutputs/{}/StepTest/"


def last_number(log: dict, key: str) -> float:
    return numeric_series(log, key)[-1][1]


def step_test_result(log: dict, mechanism: str) -> StepTestResult:
    """A Starforge MechanismStepTest logs Pass, ReachSeconds, SettleSeconds and Overshoot."""
    prefix = STEP_TEST_PREFIX.format(mechanism)
    if not numeric_series(log, prefix + "Pass"):
        return StepTestResult(mechanism, False)
    return StepTestResult(
        mechanism,
        True,
        bool(last_number(log, prefix + "Pass")),
        last_number(log, prefix + "ReachSeconds"),
        last_number(log, prefix + "SettleSeconds"),
        last_number(log, prefix + "Overshoot"),
    )


def grade_step_tests(log: dict, mechanisms: tuple) -> list:
    return [step_test_result(log, mechanism) for mechanism in mechanisms]
