from pathlib import Path

from starforge_tools.cli.command import Command
from starforge_tools.cli.simcheck.replay_steps import compare_replay_log, replay_and_compare
from starforge_tools.cli.simcheck.repo_arguments import add_repo_arguments, config_of, prepared_paths
from starforge_tools.cli.simcheck.sim_check_config import SimCheckConfig
from starforge_tools.cli.simcheck.sim_session import SimSession
from starforge_tools.io.robotsim.work_directory import new_work_directory

PASS_EXIT = 0
FAIL_EXIT = 1


def plan_name(args, config: SimCheckConfig) -> str:
    name = args.plan or config.replay_plan
    if not name:
        raise ValueError("no plan to record: pass --plan or set [replay] plan in the sim config")
    return name


def source_log(args, config: SimCheckConfig, session: SimSession, work_dir: Path) -> Path:
    if args.log:
        return Path(args.log).resolve()
    print("== Running the sim and driving it", flush=True)
    log = session.record(config.plan(plan_name(args, config)), work_dir / "sim")
    print(f"   recorded {log}", flush=True)
    return log


class ReplayCheckCommand(Command):
    name = "replay-check"
    help = "run the sim through a plan (or take a log), replay it with AdvantageKit, and check the outputs match"

    def configure(self, parser):
        source = parser.add_mutually_exclusive_group()
        source.add_argument("--plan", help="the plan to record (default: [replay] plan in the sim config)")
        source.add_argument("--log", help="replay this log instead of recording one (a real match log works too)")
        source.add_argument("--compare", metavar="REPLAY_LOG", help="only compare an already replayed *_sim.wpilog")
        add_repo_arguments(parser)

    def run(self, args):
        if args.compare:
            return PASS_EXIT if compare_replay_log(Path(args.compare)) else FAIL_EXIT
        config = config_of(args)
        session = SimSession(prepared_paths(args, config), config.settings)
        work_dir = new_work_directory()
        passed = replay_and_compare(session, source_log(args, config, session, work_dir), work_dir)
        print(f"Logs kept in {work_dir}")
        return PASS_EXIT if passed else FAIL_EXIT
