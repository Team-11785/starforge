from pathlib import Path

from starforge_tools.cli.command import Command
from starforge_tools.cli.simcheck.repo_arguments import add_repo_arguments, config_of, prepared_paths
from starforge_tools.cli.simcheck.sim_session import SimSession
from starforge_tools.io.robotsim.work_directory import new_work_directory


class SimRunCommand(Command):
    name = "sim-run"
    help = "build the robot, run its sim headless through one DS plan, and print the log path"

    def configure(self, parser):
        parser.add_argument("plan", help="a plan name from the sim config")
        parser.add_argument("--work-dir", help="where the sim runs and writes logs/ (default: a new temp folder)")
        add_repo_arguments(parser)

    def run(self, args):
        config = config_of(args)
        plan = config.plan(args.plan)
        session = SimSession(prepared_paths(args, config), config.settings)
        work_dir = Path(args.work_dir) if args.work_dir else new_work_directory()
        print(session.record(plan, work_dir))
        return 0
