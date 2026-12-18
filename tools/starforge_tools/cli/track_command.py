import os
import sys

from starforge_tools.analysis.tracking.differences.linear_difference import LinearDifference
from starforge_tools.analysis.tracking.differences.wrapped_angle_difference import WrappedAngleDifference
from starforge_tools.analysis.tracking.mechanism_aggregation import aggregate_by_mechanism
from starforge_tools.analysis.tracking.pair_tracking import track_pair
from starforge_tools.analysis.tracking.regression_detection import (
    DEFAULT_ALLOWED_WORSENING_FRACTION,
    baseline_from_reports,
    find_regressions,
)
from starforge_tools.analysis.tracking.tracked_pair import PAIR_FORMAT, TrackedPair
from starforge_tools.analysis.tracking.tracking_settings import TrackingSettings
from starforge_tools.cli.command import Command
from starforge_tools.cli.json_output import write_json
from starforge_tools.cli.markdown_table_renderer import MarkdownTableRenderer
from starforge_tools.cli.plain_table_renderer import PlainTableRenderer
from starforge_tools.cli.track_report_text import track_tables
from starforge_tools.io.log_series import load_series
from starforge_tools.io.missing_key_error import MissingKeyError
from starforge_tools.io.tracking_baseline import load_baseline
from starforge_tools.io.wpilog_reader import read_wpilog

REGRESSION_EXIT = 1
ENABLED_KEY = "DriverStation/Enabled"
MIN_LOGS_FOR_SELF_BASELINE = 2


def settings_for(pair, args):
    difference = WrappedAngleDifference() if pair.name in args.wrap else LinearDifference()
    return TrackingSettings(min_step=args.min_step, tolerance=args.tolerance, difference=difference,
                            period_s=args.period)


def report_for(log, log_path, pair, args):
    try:
        setpoint = load_series(log, pair.setpoint_key)
        measurement = load_series(log, pair.measurement_key)
    except MissingKeyError as error:
        print(f"skipping {pair.name} in {log_path}: {error}", file=sys.stderr)
        return None
    enabled = None if args.include_disabled else enabled_series_of(log)
    return track_pair(pair.name, log_path, setpoint, measurement, settings_for(pair, args), enabled)


def enabled_series_of(log):
    """The robot's enabled state, or None when the log has none (then every sample is graded)."""
    try:
        return load_series(log, ENABLED_KEY)
    except MissingKeyError:
        return None


def reports_for(args, pairs):
    reports = []
    for log_path in args.logs:
        log = read_wpilog(log_path)
        reports.extend(report for pair in pairs if (report := report_for(log, log_path, pair, args)))
    return reports


def regressions_for(args, reports):
    """With --baseline every log is checked against it; otherwise the last log is checked
    against the median of the logs before it."""
    if args.baseline:
        return find_regressions(reports, load_baseline(args.baseline), args.allowed_worsening)
    if len(args.logs) < MIN_LOGS_FOR_SELF_BASELINE:
        return []
    latest = args.logs[-1]
    earlier = [report for report in reports if report.log_path != latest]
    latest_reports = [report for report in reports if report.log_path == latest]
    return find_regressions(latest_reports, baseline_from_reports(earlier), args.allowed_worsening)


def report_data(reports, aggregates, regressions):
    return {
        "logs": [report.to_dict() for report in reports],
        "mechanisms": {
            mechanism: {metric: summary.to_dict() for metric, summary in summaries.items()}
            for mechanism, summaries in aggregates.items()
        },
        "regressions": [regression.to_dict() for regression in regressions],
    }


def rendered_sections(renderer, title_prefix, reports, aggregates, regressions):
    sections = track_tables(renderer, reports, aggregates, regressions, os.path.basename)
    return "\n\n".join(f"{title_prefix}{title}\n\n{table}" for title, table in sections)


def write_markdown(path, reports, aggregates, regressions):
    body = rendered_sections(MarkdownTableRenderer(), "## ", reports, aggregates, regressions)
    with open(path, "w") as markdown_file:
        markdown_file.write("# Mechanism tracking report\n\n" + body + "\n")


class TrackCommand(Command):
    name = "track"
    help = "rise/settle/overshoot/steady-state error per setpoint step, across one or many logs"

    def configure(self, parser):
        parser.add_argument("logs", nargs="+", help=".wpilog files, oldest first")
        parser.add_argument("--pair", action="append", required=True, metavar=PAIR_FORMAT,
                            help="mechanism to grade (repeatable); keys may end in [index]")
        parser.add_argument("--include-disabled", action="store_true",
                            help=f"also grade samples where {ENABLED_KEY} is false")
        parser.add_argument("--wrap", action="append", default=[], metavar="NAME",
                            help="mechanism whose values are angles in radians (wrap at ±π)")
        parser.add_argument("--min-step", type=float, help="smallest setpoint jump that counts as a step")
        parser.add_argument("--tolerance", type=float, help="settle band (default 5%% of each step)")
        parser.add_argument("--period", type=float, help="resampling period in seconds")
        parser.add_argument("--baseline", help="JSON from an earlier `track --json` to compare against")
        parser.add_argument("--allowed-worsening", type=float, default=DEFAULT_ALLOWED_WORSENING_FRACTION)
        parser.add_argument("--json", metavar="PATH", help="write the full report as JSON ('-' for stdout)")
        parser.add_argument("--markdown", metavar="PATH", help="write a Markdown report")

    def run(self, args):
        reports = reports_for(args, [TrackedPair.parse(text) for text in args.pair])
        aggregates = aggregate_by_mechanism(reports)
        regressions = regressions_for(args, reports)
        print(rendered_sections(PlainTableRenderer(), "", reports, aggregates, regressions))
        if args.json:
            write_json(args.json, report_data(reports, aggregates, regressions))
        if args.markdown:
            write_markdown(args.markdown, reports, aggregates, regressions)
        return REGRESSION_EXIT if regressions else 0
