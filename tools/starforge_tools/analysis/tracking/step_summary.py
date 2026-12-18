from starforge_tools.analysis.statistics import median_of, p95_of
from starforge_tools.analysis.tracking.metric_summary import MetricSummary

RISE_TIME = "rise_time_s"
SETTLE_TIME = "settle_time_s"
OVERSHOOT = "overshoot_fraction"
ABS_STEADY_STATE_ERROR = "abs_steady_state_error"
STEADY_STATE_ERROR_FRACTION = "steady_state_error_fraction"
UNSETTLED_FRACTION = "unsettled_fraction"
SUMMARY_METRICS = (
    RISE_TIME,
    SETTLE_TIME,
    OVERSHOOT,
    ABS_STEADY_STATE_ERROR,
    STEADY_STATE_ERROR_FRACTION,
    UNSETTLED_FRACTION,
)


def metric_values(steps):
    return {
        RISE_TIME: [step.rise_time_s for step in steps],
        SETTLE_TIME: [step.settle_time_s for step in steps],
        OVERSHOOT: [step.overshoot_fraction for step in steps],
        ABS_STEADY_STATE_ERROR: [abs(step.steady_state_error) for step in steps],
        STEADY_STATE_ERROR_FRACTION: [steady_state_error_fraction(step) for step in steps],
        UNSETTLED_FRACTION: [unsettled_fraction(steps)] if steps else [],
    }


def steady_state_error_fraction(step):
    return abs(step.steady_state_error / step.size) if step.size else None


def unsettled_fraction(steps):
    return sum(step.settle_time_s is None for step in steps) / len(steps)


def summarize(values):
    present = [value for value in values if value is not None]
    return MetricSummary(median_of(present), p95_of(present), len(present))


def summarize_steps(steps):
    return {metric: summarize(values) for metric, values in metric_values(steps).items()}
