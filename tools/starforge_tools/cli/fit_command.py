from starforge_tools.analysis.derivatives.derivative_catalog import DERIVATIVE_ESTIMATORS, derivative_estimator_named
from starforge_tools.analysis.fit.feedforward_fitter import (
    ACCELERATION_GAIN,
    VELOCITY_GAIN,
    fit_feedforward,
    rejection_text,
)
from starforge_tools.analysis.fit.fit_settings import (
    DEFAULT_MIN_ABS_VOLTAGE,
    VOLTAGE_AT_INTERVAL_END,
    VOLTAGE_SAMPLES,
    FitSettings,
)
from starforge_tools.analysis.fit.fit_signals import FitSignals
from starforge_tools.analysis.fit.sample_preparation import prepare_fit_samples
from starforge_tools.analysis.gravity.gravity_catalog import GRAVITY_MODELS, gravity_model_named
from starforge_tools.analysis.motors.motor_catalog import MOTORS
from starforge_tools.analysis.motors.motor_drive import MotorDrive
from starforge_tools.analysis.motors.plant_estimation import estimate_plant
from starforge_tools.analysis.time_window import TimeWindow
from starforge_tools.cli.command import Command
from starforge_tools.cli.json_output import write_json
from starforge_tools.cli.mechanism_signals import mechanism_signals
from starforge_tools.cli.number_text import number_text
from starforge_tools.cli.plain_table_renderer import PlainTableRenderer
from starforge_tools.io.log_series import load_optional_series, load_series
from starforge_tools.io.wpilog_reader import read_wpilog

DEFAULT_MOTOR_COUNT = 1


def add_key_arguments(parser):
    parser.add_argument("log", help=".wpilog file")
    parser.add_argument("--mechanism", metavar="NAME",
                        help="a Starforge mechanism, e.g. Elevator: finds its keys and its MechanismVoltageTest")
    parser.add_argument("--voltage", help="applied volts key, e.g. Drive/Module0/DriveAppliedVolts")
    parser.add_argument("--velocity", help="velocity key; differentiated from --position when absent. With both, the fit "
                                           "needs no smoothing and kA is right even for a fast mechanism")
    parser.add_argument("--position", help="position key (and arm angle when --angle is absent)")
    parser.add_argument("--angle", help="arm angle key in radians, 0 = horizontal")


def add_model_arguments(parser):
    parser.add_argument("--gravity", choices=sorted(GRAVITY_MODELS), default="none")
    parser.add_argument("--derivative", choices=sorted(DERIVATIVE_ESTIMATORS), default="savgol")
    parser.add_argument("--window", action="append", default=[], metavar="START:END",
                        help="only use samples in this time range (seconds, repeatable, either side open)")
    parser.add_argument("--min-velocity", type=float, help="drop samples slower than this (default 2%% of max)")
    parser.add_argument("--min-voltage", type=float, default=DEFAULT_MIN_ABS_VOLTAGE,
                        help="drop samples with |volts| below this (disabled robot)")
    parser.add_argument("--period", type=float, help="resampling period in seconds (default: the log's)")
    parser.add_argument("--voltage-sample", choices=VOLTAGE_SAMPLES, default=VOLTAGE_AT_INTERVAL_END,
                        help="end (AdvantageKit inputs): logged volts were applied during the loop before; "
                             "start: logged volts were commanded and drive the loop after")


def add_plant_arguments(parser):
    parser.add_argument("--motor", choices=sorted(MOTORS), help="report inertia/mass and expected kV")
    parser.add_argument("--gear-ratio", type=float, help="motor rotations per mechanism rotation")
    parser.add_argument("--motor-count", type=int, default=DEFAULT_MOTOR_COUNT)
    parser.add_argument("--radius", type=float, help="wheel/drum radius in meters when the fit is in meters")
    parser.add_argument("--json", metavar="PATH", help="write the result as JSON ('-' for stdout)")


def fill_from_mechanism(log, args):
    """Sets the keys and windows a mechanism's name implies; keys given by hand win."""
    if args.mechanism is None:
        if args.voltage is None:
            raise ValueError("give --mechanism or --voltage")
        return
    signals = mechanism_signals(log, args.mechanism, given_windows(args))
    args.voltage = args.voltage or signals.voltage
    args.velocity = args.velocity or signals.velocity
    args.position = args.position or signals.position
    args.windows = signals.windows


def given_windows(args):
    return tuple(TimeWindow.parse(text) for text in args.window)


def fit_settings_from(args):
    return FitSettings(
        gravity=gravity_model_named(args.gravity),
        derivative=derivative_estimator_named(args.derivative),
        windows=args.windows,
        min_velocity=args.min_velocity,
        min_abs_voltage=args.min_voltage,
        period_s=args.period,
        voltage_sample=args.voltage_sample,
    )


def fit_signals_from(log, args):
    return FitSignals(
        voltage=load_series(log, args.voltage),
        velocity=load_optional_series(log, args.velocity),
        position=load_optional_series(log, args.position),
        angle=load_optional_series(log, args.angle),
    )


def plant_estimate_from(args, result):
    if args.motor is None:
        return None
    if args.gear_ratio is None:
        raise ValueError("--motor needs --gear-ratio")
    drive = MotorDrive(MOTORS[args.motor], args.gear_ratio, args.motor_count, args.radius)
    return estimate_plant(result.gains[ACCELERATION_GAIN], result.gains[VELOCITY_GAIN], drive)


def gains_table(result):
    rows = [
        [name, number_text(value), number_text(result.standard_errors[name])]
        for name, value in result.gains.items()
    ]
    return PlainTableRenderer().render(["gain", "value", "std error"], rows)


def quality_lines(result):
    return [
        f"R^2 {result.r_squared:.4f}   residual rms {number_text(result.residual_rms_volts)} V"
        f"   max |residual| {number_text(result.residual_max_abs_volts)} V",
        f"{result.sample_count} samples used; dropped: {rejection_text(result.rejections)}"
        f" (slow = |v| < {number_text(result.min_velocity)})",
        f"model: gravity={result.gravity}, derivative={result.derivative}, voltage sample={result.voltage_sample}",
    ]


def warning_lines(result):
    if result.gains[ACCELERATION_GAIN] >= 0:
        return []
    return ["warning: kA < 0 is not physical; try the other --voltage-sample, or a log with more acceleration"]


def plant_lines(plant):
    if plant is None:
        return []
    return [
        f"inertia from kA: {number_text(plant.inertia)} {plant.inertia_unit}",
        f"motor-curve kV: {number_text(plant.theoretical_kv)}"
        f"   fitted/motor-curve: {plant.fitted_to_theoretical_kv:.3f}",
    ]


def fit_report(args, result, plant):
    data = {"log": args.log, **result.to_dict()}
    if plant is not None:
        data["plant"] = plant.to_dict()
    return data


class FitCommand(Command):
    name = "fit"
    help = "fit kS/kV/kA(/kG) feedforward gains from a log by least squares"

    def configure(self, parser):
        add_key_arguments(parser)
        add_model_arguments(parser)
        add_plant_arguments(parser)

    def run(self, args):
        log = read_wpilog(args.log)
        args.windows = given_windows(args)
        fill_from_mechanism(log, args)
        settings = fit_settings_from(args)
        samples = prepare_fit_samples(fit_signals_from(log, args), settings)
        result = fit_feedforward(samples, settings)
        plant = plant_estimate_from(args, result)
        print("\n".join([gains_table(result), "", *quality_lines(result), *warning_lines(result), *plant_lines(plant)]))
        if args.json:
            write_json(args.json, fit_report(args, result, plant))
        return 0
