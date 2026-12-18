from starforge_tools.analysis.statistics import median_of
from starforge_tools.analysis.tracking.regression import Regression
from starforge_tools.analysis.tracking.step_summary import (
    OVERSHOOT,
    RISE_TIME,
    SETTLE_TIME,
    STEADY_STATE_ERROR_FRACTION,
    UNSETTLED_FRACTION,
)

DEFAULT_ALLOWED_WORSENING_FRACTION = 0.25
LOOP_PERIOD_S = 0.02
ABSOLUTE_FLOORS = {
    RISE_TIME: LOOP_PERIOD_S,
    SETTLE_TIME: LOOP_PERIOD_S,
    OVERSHOOT: 0.02,
    STEADY_STATE_ERROR_FRACTION: 0.01,
    UNSETTLED_FRACTION: 0.1,
}
REGRESSION_METRICS = tuple(ABSOLUTE_FLOORS)
"""Unit-free metrics only, each with the smallest change worth flagging; absolute
steady-state error is in the mechanism's own units so it is reported but not judged."""


def baseline_from_reports(reports):
    """Median over logs of each log's median, per mechanism and metric."""
    baseline = {}
    for report in reports:
        mechanism_baseline = baseline.setdefault(report.mechanism, {})
        for metric in REGRESSION_METRICS:
            mechanism_baseline.setdefault(metric, []).append(report.median(metric))
    return {
        mechanism: {metric: median_of(values) for metric, values in metrics.items()}
        for mechanism, metrics in baseline.items()
    }


def is_worse(current, baseline, metric, allowed_fraction):
    if current is None or baseline is None:
        return False
    margin = max(abs(baseline) * allowed_fraction, ABSOLUTE_FLOORS[metric])
    return current > baseline + margin


def regressions_of(report, baseline, allowed_fraction):
    mechanism_baseline = baseline.get(report.mechanism, {})
    return [
        Regression(report.mechanism, metric, report.log_path, mechanism_baseline[metric], report.median(metric))
        for metric in REGRESSION_METRICS
        if is_worse(report.median(metric), mechanism_baseline.get(metric), metric, allowed_fraction)
    ]


def find_regressions(reports, baseline, allowed_fraction=DEFAULT_ALLOWED_WORSENING_FRACTION):
    return [regression for report in reports for regression in regressions_of(report, baseline, allowed_fraction)]
