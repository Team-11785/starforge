from starforge_tools.cli.command import Command
from starforge_tools.cli.simcheck.repo_arguments import add_repo_arguments, config_of, prepared_paths
from starforge_tools.cli.simcheck.sim_session import SimSession
from starforge_tools.cli.simcheck.stage_runner import run_stage
from starforge_tools.io.robotsim.work_directory import new_work_directory

PASS_EXIT = 0
FAIL_EXIT = 1


def selected_stages(stages: tuple, names: list) -> list:
    if not names:
        return list(stages)
    chosen = [stage for stage in stages if stage.name in names]
    if len(chosen) != len(names):
        raise ValueError(f"unknown stage in {names}; the config has {[stage.name for stage in stages]}")
    return chosen


class SimCheckCommand(Command):
    name = "sim-check"
    help = "run every stage of the robot's sim check (step tests, autos with pass criteria, replay) and grade it"

    def configure(self, parser):
        parser.add_argument("--stage", action="append", default=[], help="run only this stage (repeatable)")
        add_repo_arguments(parser)

    def run(self, args):
        config = config_of(args)
        stages = selected_stages(config.stages, args.stage)
        if not stages:
            raise ValueError("the sim config has no [[stages]]")
        session = SimSession(prepared_paths(args, config), config.settings)
        work_dir = new_work_directory()
        results = [run_stage(stage, config, session, work_dir / f"{index}-{stage.plan}")
                   for index, stage in enumerate(stages, 1)]
        print(f"Logs kept in {work_dir}")
        print("PASS: sim check" if all(results) else f"FAIL: {results.count(False)} of {len(results)} stages failed")
        return PASS_EXIT if all(results) else FAIL_EXIT
