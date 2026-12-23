import argparse
import sys

from starforge_tools.cli.cad_command import CadCommand
from starforge_tools.cli.ds_command import DsCommand
from starforge_tools.cli.fit_command import FitCommand
from starforge_tools.cli.graph_command import GraphCommand
from starforge_tools.cli.health_command import HealthCommand
from starforge_tools.cli.keys_command import KeysCommand
from starforge_tools.cli.operator_relay_command import OperatorRelayCommand
from starforge_tools.cli.replay_check_command import ReplayCheckCommand
from starforge_tools.cli.saveback_command import SavebackCommand
from starforge_tools.cli.shotmap_command import ShotmapCommand
from starforge_tools.cli.sim_check_command import SimCheckCommand
from starforge_tools.cli.sim_run_command import SimRunCommand
from starforge_tools.cli.track_command import TrackCommand
from starforge_tools.cli.trend_command import TrendCommand
from starforge_tools.cli.twin_command import TwinCommand

COMMANDS = (
    FitCommand(),
    TrackCommand(),
    TwinCommand(),
    SavebackCommand(),
    KeysCommand(),
    HealthCommand(),
    TrendCommand(),
    GraphCommand(),
    DsCommand(),
    SimRunCommand(),
    ReplayCheckCommand(),
    SimCheckCommand(),
    ShotmapCommand(),
    OperatorRelayCommand(),
    CadCommand(),
)
USAGE_ERROR_EXIT = 2


def build_parser(commands=COMMANDS):
    parser = argparse.ArgumentParser(prog="starforge", description="Starforge robot log tools")
    subparsers = parser.add_subparsers(dest="command", required=True)
    for command in commands:
        command.configure(subparsers.add_parser(command.name, help=command.help, description=command.help))
    return parser


def command_named(name, commands=COMMANDS):
    return next(command for command in commands if command.name == name)


def main(argv=None):
    args = build_parser().parse_args(argv)
    try:
        return command_named(args.command).run(args)
    except (KeyError, ValueError, OSError) as error:
        print(f"starforge {args.command}: {error}", file=sys.stderr)
        return USAGE_ERROR_EXIT


if __name__ == "__main__":
    sys.exit(main())
