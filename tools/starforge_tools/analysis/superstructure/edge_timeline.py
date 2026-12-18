from starforge_tools.analysis.superstructure.edge_summary import EdgeSummary
from starforge_tools.analysis.superstructure.edge_visit import EdgeVisit

EDGE_ARROW = "->"
NO_EDGE = ""
DONE = "done"
STOPPED = "stopped"
OPEN = "open"


def visited_states(current_samples):
    """[(time_s, state)] with repeats removed: the path the superstructure took."""
    visited = []
    for time_s, state in current_samples:
        if not visited or visited[-1][1] != state:
            visited.append((time_s, state))
    return visited


def state_at(current_samples, time_s):
    """The Current value logged last at or before time_s, or None."""
    state = None
    for sample_s, sample_state in current_samples:
        if sample_s > time_s:
            break
        state = sample_state
    return state


def destination(edge_name):
    return edge_name.split(EDGE_ARROW)[-1]


def edge_runs(edge_samples):
    """[(name, start_s, stop_s or None)] for each stretch where Edge holds one non-empty name."""
    runs = []
    for time_s, name in visited_states(edge_samples):
        if runs and runs[-1][2] is None:
            runs[-1] = (runs[-1][0], runs[-1][1], time_s)
        if name != NO_EDGE:
            runs.append((name, time_s, None))
    return runs


def outcome_of(name, stop_s, current_samples):
    if stop_s is None:
        return OPEN
    return DONE if state_at(current_samples, stop_s) == destination(name) else STOPPED


def edge_visits(edge_samples, current_samples, end_s):
    """Every edge run with its time; a run still going when the log ends lasts until end_s."""
    visits = []
    for name, start_s, stop_s in edge_runs(edge_samples):
        finish_s = end_s if stop_s is None else stop_s
        visits.append(EdgeVisit(name, start_s, finish_s - start_s, outcome_of(name, stop_s, current_samples)))
    return visits


def summarize_edges(visits):
    """One EdgeSummary per edge name, in order of first use."""
    by_name = {}
    for visit in visits:
        by_name.setdefault(visit.name, []).append(visit.seconds)
    return [EdgeSummary(name, len(seconds), sum(seconds), max(seconds)) for name, seconds in by_name.items()]
