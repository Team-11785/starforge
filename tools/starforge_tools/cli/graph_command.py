from starforge_tools.analysis.superstructure.edge_timeline import edge_visits, summarize_edges, visited_states
from starforge_tools.cli.command import Command
from starforge_tools.cli.number_text import seconds_text
from starforge_tools.cli.plain_table_renderer import PlainTableRenderer
from starforge_tools.io.string_series import last_text, string_series
from starforge_tools.io.wpilog_reader import read_wpilog

DEFAULT_PREFIX = "RealOutputs/Superstructure"
PATH_ARROW = " -> "
VISIT_HEADERS = ("start s", "edge", "seconds", "outcome")
SUMMARY_HEADERS = ("edge", "runs", "total s", "max s")
NO_EDGES_MESSAGE = "no edges were followed"


def path_text(visited):
    return PATH_ARROW.join(f"{state} ({seconds_text(time_s)})" for time_s, state in visited)


def visit_row(visit):
    return seconds_text(visit.start_s), visit.name, seconds_text(visit.seconds), visit.outcome


def summary_row(summary):
    return summary.name, str(summary.count), seconds_text(summary.total_s), seconds_text(summary.max_s)


def log_end_s(*series):
    return max(samples[-1][0] for samples in series if samples)


def graph_report(current_samples, edge_samples):
    visits = edge_visits(edge_samples, current_samples, log_end_s(current_samples, edge_samples))
    lines = ["path: " + path_text(visited_states(current_samples)), ""]
    if not visits:
        return "\n".join(lines + [NO_EDGES_MESSAGE])
    renderer = PlainTableRenderer()
    lines += [renderer.render(VISIT_HEADERS, [visit_row(visit) for visit in visits]), ""]
    lines.append(renderer.render(SUMMARY_HEADERS, [summary_row(summary) for summary in summarize_edges(visits)]))
    return "\n".join(lines)


class GraphCommand(Command):
    name = "graph"
    help = "print the superstructure's visited path and the time spent on each edge"

    def configure(self, parser):
        parser.add_argument("log", help=".wpilog file")
        parser.add_argument("--prefix", default=DEFAULT_PREFIX,
                            help=f"where the Superstructure keys are logged (default {DEFAULT_PREFIX})")
        parser.add_argument("--show-graph", action="store_true",
                            help="also print the logged graph (Mermaid text)")

    def run(self, args):
        log = read_wpilog(args.log)
        current = string_series(log, f"{args.prefix}/Current")
        edges = string_series(log, f"{args.prefix}/Edge")
        print(graph_report(current, edges))
        if args.show_graph:
            print("\n" + last_text(log, f"{args.prefix}/Graph", "(no graph logged)"))
        return 0
