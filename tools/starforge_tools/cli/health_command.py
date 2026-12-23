from starforge_tools.cli.command import Command
from starforge_tools.cli.health_report import DEFAULT_SWITCH_MARGIN, check_log, parse_travel


class HealthCommand(Command):
    name = "health"
    help = "check logs for loop overruns, brownouts, CAN load, hot motors, sensor dropouts and dead limit switches"

    def configure(self, parser):
        parser.add_argument("logs", nargs="+", metavar="LOG", help=".wpilog or .wpilogxz file")
        parser.add_argument("--travel", action="append", default=[], type=parse_travel, metavar="NAME=MIN:MAX",
                            help="a mechanism's ends of travel when it does not log TravelMinimum/TravelMaximum")
        parser.add_argument("--switch-margin", type=float, default=DEFAULT_SWITCH_MARGIN,
                            help="how close to an end counts as reaching it (mechanism units)")

    def run(self, args):
        travel = dict(args.travel)
        problems = [problem for path in args.logs for problem in check_log(path, travel, args.switch_margin)]
        print("FAIL: thresholds breached" if problems else "PASS: all within thresholds")
        return 1 if problems else 0
