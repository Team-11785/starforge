from starforge_tools.analysis.tracking.step_summary import (
    ABS_STEADY_STATE_ERROR,
    OVERSHOOT,
    RISE_TIME,
    SETTLE_TIME,
    UNSETTLED_FRACTION,
)
from starforge_tools.cli.number_text import number_text, percent_text, seconds_text

LOG_HEADERS = ["mechanism", "log", "steps", "rise s med/p95", "settle s med/p95", "overshoot med/p95",
               "|ss err| med", "unsettled"]
AGGREGATE_HEADERS = ["mechanism", "steps", "rise s med/p95", "settle s med/p95", "overshoot med/p95",
                     "|ss err| med/p95", "unsettled"]
REGRESSION_HEADERS = ["mechanism", "metric", "log", "baseline", "now"]


def median_p95(summaries, metric, formatter=number_text):
    summary = summaries[metric]
    return f"{formatter(summary.median)} / {formatter(summary.p95)}"


def summary_cells(summaries):
    return [
        median_p95(summaries, RISE_TIME, seconds_text),
        median_p95(summaries, SETTLE_TIME, seconds_text),
        median_p95(summaries, OVERSHOOT, percent_text),
    ]


def log_row(report, log_label):
    summaries = report.summaries
    return [report.mechanism, log_label, str(len(report.steps)), *summary_cells(summaries),
            number_text(summaries[ABS_STEADY_STATE_ERROR].median),
            percent_text(summaries[UNSETTLED_FRACTION].median)]


def aggregate_row(mechanism, summaries):
    return [mechanism, str(step_count(summaries)), *summary_cells(summaries),
            median_p95(summaries, ABS_STEADY_STATE_ERROR),
            percent_text(summaries[UNSETTLED_FRACTION].median)]


def step_count(summaries):
    """Every step has a steady-state error, so its count is the step count."""
    return summaries[ABS_STEADY_STATE_ERROR].count


def regression_row(regression, log_label):
    return [regression.mechanism, regression.metric, log_label,
            number_text(regression.baseline), number_text(regression.current)]


def track_tables(renderer, reports, aggregates, regressions, log_label):
    log_rows = [log_row(report, log_label(report.log_path)) for report in reports]
    aggregate_rows = [aggregate_row(name, summaries) for name, summaries in aggregates.items()]
    sections = [
        ("Per log", renderer.render(LOG_HEADERS, log_rows)),
        ("All logs", renderer.render(AGGREGATE_HEADERS, aggregate_rows)),
    ]
    if regressions:
        rows = [regression_row(regression, log_label(regression.log_path)) for regression in regressions]
        sections.append(("Regressions", renderer.render(REGRESSION_HEADERS, rows)))
    return sections
