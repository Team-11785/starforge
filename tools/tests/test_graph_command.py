import os
import tempfile
import unittest

from starforge_tools.analysis.superstructure.edge_timeline import edge_visits, summarize_edges, visited_states
from starforge_tools.io.wpilog_writer import WpilogWriter
from tests.test_cli import run_cli

PREFIX = "RealOutputs/Superstructure"
CURRENT_TIMES_S = [0.0, 1.5, 2.0, 4.0]
CURRENT_STATES = ["Stow", "L4", "L4", "Stow"]
EDGE_TIMES_S = [0.0, 0.5, 1.5, 3.0, 3.25, 4.0, 5.0]
EDGES = ["", "Stow->L4", "", "L4->Stow", "L4->Stow", "", "Stow->Intake"]
GRAPH_TEXT = "flowchart LR\n  Stow --> L4\n"


def current_samples():
    return list(zip(CURRENT_TIMES_S, CURRENT_STATES))


def edge_samples():
    return list(zip(EDGE_TIMES_S, EDGES))


class EdgeTimelineTest(unittest.TestCase):
    def test_visited_path_drops_repeats(self):
        self.assertEqual([(0.0, "Stow"), (1.5, "L4"), (4.0, "Stow")], visited_states(current_samples()))

    def test_edge_visits_time_each_run_and_say_how_it_ended(self):
        visits = edge_visits(edge_samples(), current_samples(), 6.0)
        self.assertEqual(["Stow->L4", "L4->Stow", "Stow->Intake"], [visit.name for visit in visits])
        self.assertEqual([1.0, 1.0, 1.0], [visit.seconds for visit in visits])
        self.assertEqual(["done", "done", "open"], [visit.outcome for visit in visits])

    def test_run_that_ends_away_from_its_destination_is_stopped(self):
        visits = edge_visits([(0.0, "Stow->L4"), (1.0, "")], [(0.0, "Stow")], 2.0)
        self.assertEqual("stopped", visits[0].outcome)

    def test_summary_totals_per_edge(self):
        visits = edge_visits(edge_samples() + [(6.0, ""), (7.0, "Stow->L4"), (9.0, "")], current_samples(), 9.0)
        summary = {item.name: item for item in summarize_edges(visits)}
        self.assertEqual(2, summary["Stow->L4"].count)
        self.assertAlmostEqual(3.0, summary["Stow->L4"].total_s)
        self.assertAlmostEqual(2.0, summary["Stow->L4"].max_s)


class GraphCommandTest(unittest.TestCase):
    def setUp(self):
        directory = tempfile.TemporaryDirectory()
        self.addCleanup(directory.cleanup)
        self.log_path = os.path.join(directory.name, "superstructure.wpilog")
        writer = WpilogWriter()
        writer.append_strings(f"{PREFIX}/Current", CURRENT_TIMES_S, CURRENT_STATES)
        writer.append_strings(f"{PREFIX}/Edge", EDGE_TIMES_S, EDGES)
        writer.append_strings(f"{PREFIX}/Graph", [0.0], [GRAPH_TEXT])
        writer.save(self.log_path)

    def test_prints_the_path_and_edge_times(self):
        exit_code, output = run_cli("graph", self.log_path)
        self.assertEqual(0, exit_code)
        self.assertIn("path: Stow (0.000) -> L4 (1.500) -> Stow (4.000)", output)
        self.assertRegex(output, r"0\.500\s+Stow->L4\s+1\.000\s+done")
        self.assertRegex(output, r"5\.000\s+Stow->Intake\s+0\.000\s+open")
        self.assertRegex(output, r"L4->Stow\s+1\s+1\.000\s+1\.000")

    def test_show_graph_prints_the_logged_mermaid(self):
        _, output = run_cli("graph", self.log_path, "--show-graph")
        self.assertIn("Stow --> L4", output)

    def test_missing_keys_are_a_usage_error(self):
        exit_code, _ = run_cli("graph", self.log_path, "--prefix", "RealOutputs/Nothing")
        self.assertEqual(2, exit_code)


if __name__ == "__main__":
    unittest.main()
