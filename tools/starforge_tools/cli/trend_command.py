from concurrent.futures import ProcessPoolExecutor

from starforge_tools.analysis.trend.drift_detection import MIN_EARLIER_MATCHES, find_drifts
from starforge_tools.analysis.trend.metric_kind import (
    DISCONNECTED,
    HOTTEST,
    LOWEST_BATTERY,
    MEAN_CURRENT,
    SLOW_LOOPS,
)
from starforge_tools.cli.command import Command
from starforge_tools.cli.match_health_reader import WHOLE_ROBOT, read_match_health
from starforge_tools.cli.number_text import MISSING
from starforge_tools.cli.plain_table_renderer import PlainTableRenderer

DRIFT_EXIT = 1
MAX_READERS = 4
COLUMNS = (LOWEST_BATTERY, SLOW_LOOPS, HOTTEST, DISCONNECTED, MEAN_CURRENT)
MATCH_HEADERS = ("match", *(kind.name for kind in COLUMNS))
DRIFT_HEADERS = ("getting worse", "part", "usual", "newest")


def worst_text(match, kind):
    worst = match.worst(kind)
    if worst is None:
        return MISSING
    part, value = worst
    is_worth_naming = part != WHOLE_ROBOT and value > 0
    return f"{kind.format(value)} {part}" if is_worth_naming else kind.format(value)


def match_row(match):
    return (match.label, *(worst_text(match, kind) for kind in COLUMNS))


def drift_row(drift):
    return drift.kind.name, drift.part, drift.kind.format(drift.usual), drift.kind.format(drift.latest)


def drift_text(matches, drifts):
    if len(matches) <= MIN_EARLIER_MATCHES:
        return f"Pass at least {MIN_EARLIER_MATCHES + 1} logs to see what is getting worse."
    if not drifts:
        return f"Nothing in {matches[-1].label} is worse than usual."
    return PlainTableRenderer().render(DRIFT_HEADERS, [drift_row(drift) for drift in drifts])


def read_matches(paths):
    """Unpacking a log is slow, so several are read at once."""
    with ProcessPoolExecutor(max_workers=min(MAX_READERS, len(paths))) as readers:
        return list(readers.map(read_match_health, paths))


class TrendCommand(Command):
    name = "trend"
    help = "one line per match, and what the newest match does worse than the ones before it"

    def configure(self, parser):
        parser.add_argument("logs", nargs="+", metavar="LOG", help=".wpilog or .wpilogxz files, oldest first")

    def run(self, args):
        matches = read_matches(args.logs)
        drifts = find_drifts(matches)
        print(PlainTableRenderer().render(MATCH_HEADERS, [match_row(match) for match in matches]))
        print("\n" + drift_text(matches, drifts))
        return DRIFT_EXIT if drifts else 0
