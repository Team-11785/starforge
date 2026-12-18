from starforge_tools.cli.command import Command
from starforge_tools.cli.simcheck.config_loading import DEFAULT_CONFIG_PATH, load_sim_check_config
from starforge_tools.cli.simcheck.plan_parsing import parse_timeline
from starforge_tools.io.driverstation.chooser_selection import DEFAULT_CHOOSER_KEY, ChooserSelection
from starforge_tools.io.driverstation.ds_plan import DsPlan
from starforge_tools.io.driverstation.plan_player import play_plan
from starforge_tools.io.robotsim.sim_settings import SimSettings


def chosen_plan(args) -> DsPlan:
    if args.timeline:
        return parse_timeline(args.timeline)
    return load_sim_check_config(args.config).plan(args.plan)


def with_chooser_override(plan: DsPlan, args) -> DsPlan:
    if args.chooser is None:
        return plan
    return plan.with_chooser(ChooserSelection(args.chooser, args.chooser_key))


def settings_of(args) -> SimSettings:
    base = load_sim_check_config(args.config).settings if args.plan else SimSettings()
    return SimSettings(base.java_home, base.startup_timeout_s, base.replay_timeout_s,
                       args.period or base.packet_period_s, args.alliance or base.alliance_station,
                       args.host or base.host)


class DsCommand(Command):
    name = "ds"
    help = "act as the Driver Station for a running sim: play a plan of modes, joystick input and a chooser pick"

    def configure(self, parser):
        source = parser.add_mutually_exclusive_group(required=True)
        source.add_argument("--plan", help="a plan name from the sim config's [plans] table")
        source.add_argument("--timeline", metavar="MODE:S,...",
                            help="modes and seconds with no controller input, e.g. disabled:2,auto:15,disabled:1")
        parser.add_argument("--config", default=DEFAULT_CONFIG_PATH, help=f"sim config (default {DEFAULT_CONFIG_PATH})")
        parser.add_argument("--chooser", metavar="OPTION", help="pick this auto chooser option first (overrides the plan's)")
        parser.add_argument("--chooser-key", default=DEFAULT_CHOOSER_KEY,
                            help=f"the chooser's SmartDashboard key (default {DEFAULT_CHOOSER_KEY!r})")
        parser.add_argument("--host", default="", help="the sim's address (default 127.0.0.1)")
        parser.add_argument("--period", type=float, default=0.0, help="seconds between packets (default 0.01)")
        parser.add_argument("--alliance", default="", help="alliance station, e.g. blue1 (default) or red2")

    def run(self, args):
        plan = with_chooser_override(chosen_plan(args), args)
        sent = play_plan(plan, settings_of(args))
        print(f"ds: played {plan.name} ({plan.total_seconds:.1f} s), sent {sent} packets")
        return 0
