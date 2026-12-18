import sys

from starforge_tools.analysis.fit.fit_settings import VOLTAGE_AT_INTERVAL_END, VOLTAGE_SAMPLES
from starforge_tools.analysis.time_window import TimeWindow
from starforge_tools.analysis.tracking.differences.linear_difference import LinearDifference
from starforge_tools.analysis.tracking.differences.wrapped_angle_difference import WrappedAngleDifference
from starforge_tools.analysis.twin.correction import suggest_correction
from starforge_tools.analysis.twin.integrators.integrator_catalog import INTEGRATORS, integrator_named
from starforge_tools.analysis.twin.mechanism_twin import MechanismTwin
from starforge_tools.analysis.twin.model_building import build_model
from starforge_tools.analysis.twin.trace_building import build_trace
from starforge_tools.analysis.twin.twin_check import check_twin
from starforge_tools.analysis.twin.twin_settings import DEFAULT_HORIZON_S, DEFAULT_MIN_SUBSTEPS, TwinSettings
from starforge_tools.cli.command import Command
from starforge_tools.cli.json_output import write_json
from starforge_tools.cli.markdown_table_renderer import MarkdownTableRenderer
from starforge_tools.cli.plain_table_renderer import PlainTableRenderer
from starforge_tools.cli.track_command import enabled_series_of
from starforge_tools.cli.twin_plot import write_plots
from starforge_tools.cli.twin_report_text import DEFAULT_REGION_LIMIT, twin_report
from starforge_tools.io.missing_key_error import MissingKeyError
from starforge_tools.io.twin.mechanism_spec import SPEC_FORMAT, MechanismSpec
from starforge_tools.io.twin.model_params_reader import read_model_params
from starforge_tools.io.twin.params_assignment import ParamsAssignment
from starforge_tools.io.twin.swerve_preset import swerve_specs
from starforge_tools.io.twin.twin_signal_loading import load_twin_signals
from starforge_tools.io.wpilog_reader import read_wpilog

DEFAULT_MODULES = "0,1,2,3"
MARKDOWN_HEADING = "### {}"
MARKDOWN_LINE_SEPARATOR = "\n\n"
NOTHING_CHECKED_EXIT = 1


def add_mechanism_arguments(parser):
    parser.add_argument("log", help=".wpilog file (real robot, or sim to validate the tool)")
    parser.add_argument("--mechanism", action="append", default=[], metavar=SPEC_FORMAT,
                        help="a mechanism to check (repeatable); leave the position key empty if none")
    parser.add_argument("--swerve", action="store_true",
                        help="check steerN and driveN of every module from the AdvantageKit Drive/ModuleN keys")
    parser.add_argument("--modules", default=DEFAULT_MODULES, help="swerve module indices (default 0,1,2,3)")
    parser.add_argument("--params", action="append", default=[], metavar="[NAME=]PATH",
                        help="model params (JSON/TOML, or `starforge fit --json`) for NAME, for a family "
                             "(steer= covers steer0..3), or for every mechanism without its own")
    parser.add_argument("--wrap", action="append", default=[], metavar="NAME",
                        help="position wraps at ±π (swerve steers are wrapped already)")
    parser.add_argument("--battery-key", help="clamp volts to this logged battery voltage, e.g. SystemStats/BatteryVoltage")


def add_rollout_arguments(parser):
    parser.add_argument("--horizon", type=float, default=DEFAULT_HORIZON_S,
                        help="seconds before the model is reset to the measured state (default 0.5)")
    parser.add_argument("--integrator", choices=sorted(INTEGRATORS), default="rk4")
    parser.add_argument("--substeps", type=int, default=DEFAULT_MIN_SUBSTEPS,
                        help="minimum integrator steps per log period (more when kA/kV needs them)")
    parser.add_argument("--window", action="append", default=[], metavar="START:END",
                        help="only use this time range (seconds, repeatable, either side open)")
    parser.add_argument("--period", type=float, help="resampling period in seconds (default: the log's)")
    parser.add_argument("--voltage-sample", choices=VOLTAGE_SAMPLES, default=VOLTAGE_AT_INTERVAL_END,
                        help="as in `starforge fit`: end for AdvantageKit inputs")
    parser.add_argument("--include-disabled", action="store_true", help="also check disabled stretches")


def add_output_arguments(parser):
    parser.add_argument("--no-fit", action="store_true", help="skip the fitted-gains correction")
    parser.add_argument("--regions", type=int, default=DEFAULT_REGION_LIMIT, help="worst regions shown per mechanism")
    parser.add_argument("--json", metavar="PATH", help="write the result as JSON ('-' for stdout)")
    parser.add_argument("--markdown", metavar="PATH", help="write a Markdown report")
    parser.add_argument("--plot", metavar="DIR", help="write measured-vs-predicted PNGs (needs matplotlib)")


def mechanism_specs(args):
    specs = [MechanismSpec.parse(text) for text in args.mechanism]
    if args.swerve:
        specs.extend(swerve_specs(int(module) for module in args.modules.split(",")))
    if not specs:
        raise ValueError("give --mechanism or --swerve")
    return specs


def settings_for(spec, args):
    wrapped = spec.wrapped or spec.name in args.wrap
    return TwinSettings(
        horizon_s=args.horizon,
        integrator=integrator_named(args.integrator),
        min_substeps=args.substeps,
        difference=WrappedAngleDifference() if wrapped else LinearDifference(),
        voltage_sample=args.voltage_sample,
        windows=tuple(TimeWindow.parse(text) for text in args.window),
        period_s=args.period,
        include_disabled=args.include_disabled,
    )


def twin_for(log, spec, assignment, args):
    signals = load_twin_signals(log, spec, enabled_series_of(log), args.battery_key)
    settings = settings_for(spec, args)
    trace = build_trace(signals, settings)
    model = build_model(read_model_params(assignment.path_for(spec.name)), trace.interval_battery_volts)
    result = check_twin(model, trace, settings)
    correction = None if args.no_fit else suggest_correction(model, signals, trace, settings)
    return MechanismTwin(spec.name, result, correction, trace, isinstance(settings.difference, WrappedAngleDifference))


def checked_twins(log, specs, assignment, args):
    twins = []
    for spec in specs:
        try:
            twins.append(twin_for(log, spec, assignment, args))
        except MissingKeyError as error:
            print(f"skipping {spec.name}: {error}", file=sys.stderr)
    return twins


def write_outputs(args, twins):
    if args.json:
        write_json(args.json, {"log": args.log, "mechanisms": [twin.to_dict(args.regions) for twin in twins]})
    if args.markdown:
        with open(args.markdown, "w") as markdown_file:
            markdown_file.write(twin_report(MarkdownTableRenderer(), twins, args.regions, MARKDOWN_HEADING,
                                            MARKDOWN_LINE_SEPARATOR) + "\n")
    if args.plot and write_plots(args.plot, twins) is None:
        print("no plots: matplotlib is not installed (pip install -e '.[plot]')", file=sys.stderr)


class TwinCommand(Command):
    name = "twin"
    help = "check a sim model against a log: roll it forward from the logged volts, find where it misses"

    def configure(self, parser):
        add_mechanism_arguments(parser)
        add_rollout_arguments(parser)
        add_output_arguments(parser)

    def run(self, args):
        twins = checked_twins(read_wpilog(args.log), mechanism_specs(args), ParamsAssignment.parse(args.params), args)
        if not twins:
            print("starforge twin: no mechanism could be checked", file=sys.stderr)
            return NOTHING_CHECKED_EXIT
        print(twin_report(PlainTableRenderer(), twins, args.regions))
        write_outputs(args, twins)
        return 0
