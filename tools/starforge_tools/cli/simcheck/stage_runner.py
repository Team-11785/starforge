from pathlib import Path

from starforge_tools.analysis.simcheck.auto_window import auto_stretches, longest_auto_window
from starforge_tools.analysis.simcheck.step_test_grading import grade_step_tests
from starforge_tools.cli.simcheck.check_stage import CheckStage
from starforge_tools.cli.simcheck.replay_steps import print_lines, replay_and_compare
from starforge_tools.cli.simcheck.sim_check_config import SimCheckConfig
from starforge_tools.cli.simcheck.sim_session import SimSession
from starforge_tools.io.wpilog_reader import read_wpilog


def auto_summary(log: dict) -> list:
    if not auto_stretches(log):
        return []
    window = longest_auto_window(log)
    lines = [f"auto ran {window.seconds:.1f} s"]
    if window.restarts:
        lines.append(f"info: autonomous restarted {window.restarts} times; grading the longest run")
    return lines


def grade_log(stage: CheckStage, log: dict) -> bool:
    step_results = grade_step_tests(log, stage.step_tests)
    criterion_results = [criterion.evaluate(log) for criterion in stage.criteria]
    if stage.criteria:
        print_lines(auto_summary(log))
    print_lines([result.line for result in step_results + criterion_results])
    return all(result.passed for result in step_results + criterion_results)


def run_stage(stage: CheckStage, config: SimCheckConfig, session: SimSession, stage_dir: Path) -> bool:
    print(f"== {stage.name}", flush=True)
    log_path = session.record(config.plan(stage.plan), stage_dir)
    print(f"   recorded {log_path}", flush=True)
    passed = grade_log(stage, read_wpilog(str(log_path)))
    if stage.replay:
        passed = replay_and_compare(session, log_path, stage_dir) and passed
    return passed
