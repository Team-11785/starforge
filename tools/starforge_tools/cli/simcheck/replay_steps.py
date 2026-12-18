from pathlib import Path

from starforge_tools.analysis.replay.replay_comparison import compare_replay
from starforge_tools.cli.simcheck.sim_session import SimSession
from starforge_tools.io.wpilog_reader import read_wpilog

REPLAY_DIRECTORY = "replay"


def print_lines(lines: list) -> None:
    for line in lines:
        print(line, flush=True)


def compare_replay_log(replay_log: Path) -> bool:
    report = compare_replay(read_wpilog(str(replay_log)))
    print_lines(report.lines())
    return report.passed


def replay_and_compare(session: SimSession, log: Path, work_dir: Path) -> bool:
    print(f"== Replaying {log}", flush=True)
    replay_log = session.replay(log, work_dir / REPLAY_DIRECTORY)
    print("== Comparing", flush=True)
    return compare_replay_log(replay_log)
