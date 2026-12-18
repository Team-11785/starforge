from starforge_tools.analysis.tracking.step_summary import summarize_steps


def steps_by_mechanism(reports):
    grouped = {}
    for report in reports:
        grouped.setdefault(report.mechanism, []).extend(report.steps)
    return grouped


def aggregate_by_mechanism(reports):
    """Summaries over every step of every log, per mechanism."""
    return {mechanism: summarize_steps(steps) for mechanism, steps in steps_by_mechanism(reports).items()}
