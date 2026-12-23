from starforge_tools.analysis.shotmap.shot_map_fitter import fit_shot_map
from starforge_tools.analysis.shotmap.shot_selection import split_by_robot_speed
from starforge_tools.analysis.shotmap.shot_map_settings import (
    DEFAULT_BIN_WIDTH_M,
    DEFAULT_MAX_ROBOT_SPEED_M_PER_S,
    DEFAULT_MIN_SHOTS,
    ShotMapSettings,
)
from starforge_tools.cli.command import Command
from starforge_tools.cli.json_output import write_json
from starforge_tools.cli.number_text import number_text
from starforge_tools.cli.plain_table_renderer import PlainTableRenderer
from starforge_tools.io.shot_csv_writer import write_shots_csv
from starforge_tools.io.shot_files import read_shots

HEADERS = ["distance m", "speed rad/s", "angle rad", "tof s", "shots", "hits", "from"]
JAVA_INDENT = "    "


def table_row(row):
    hits = "-" if row.hits is None else str(row.hits)
    return [
        f"{row.distance:.2f}",
        f"{row.speed:.1f}",
        f"{row.angle:.4f}",
        number_text(row.tof),
        str(row.shots),
        hits,
        row.method,
    ]


def java_row(row):
    return f"{JAVA_INDENT}new ShotSolution({row.distance:.2f}, {row.speed:.1f}, {row.angle:.4f}, {row.tof:.3f})"


def java_text(rows):
    if any(row.tof is None for row in rows):
        raise ValueError("--java needs a time of flight: add a tof column or --exit-speed-per-flywheel")
    body = ",\n".join(java_row(row) for row in rows)
    return f"new InterpolatedShotMap(\n  List.of(\n{body}))"


def skipped_lines(skipped):
    return [f"skipped {distance:.2f} m: {reason}" for distance, reason in skipped]


def moving_lines(moving, settings):
    if not moving:
        return []
    return [f"left out {len(moving)} shot(s) taken while driving over {settings.max_robot_speed:g} m/s"]


def tof_warning(rows):
    if any(row.tof is None for row in rows):
        return ["no time of flight for some rows: add a tof column or --exit-speed-per-flywheel"]
    return []


def shotmap_report(args, rows, skipped):
    return {
        "shots": args.shots,
        "rows": [row.to_dict() for row in rows],
        "skipped": [{"distance": distance, "reason": reason} for distance, reason in skipped],
    }


class ShotmapCommand(Command):
    name = "shotmap"
    help = "fit a shot map (distance -> flywheel speed, hood angle, time of flight) from logged shots"

    def configure(self, parser):
        parser.add_argument("shots", nargs="+",
                            help="robot logs with Aiming/Shot/* (ShotRecorder), or CSV files: distance,speed,angle "
                                 "and hit and/or landing (and optional tof, robot_speed)")
        parser.add_argument("--csv", metavar="PATH",
                            help="only write the shots as CSV, to fill in hits or landings by hand")
        parser.add_argument("--max-robot-speed", type=float, default=DEFAULT_MAX_ROBOT_SPEED_M_PER_S,
                            help="leave out shots taken while driving faster, in m/s (default %(default)s)")
        parser.add_argument("--bin", type=float, default=DEFAULT_BIN_WIDTH_M,
                            help="distance bin width in meters (default %(default)s)")
        parser.add_argument("--min-shots", type=int, default=DEFAULT_MIN_SHOTS,
                            help="skip bins with fewer shots (default %(default)s)")
        parser.add_argument("--exit-speed-per-flywheel", type=float,
                            help="m/s of exit speed per rad/s of flywheel, for a vacuum time of flight")
        parser.add_argument("--java", action="store_true", help="also print the map as Java for ShotSolution rows")
        parser.add_argument("--json", metavar="PATH", help="write the rows as JSON ('-' for stdout)")

    def run(self, args):
        shots = read_shots(args.shots)
        if args.csv:
            write_shots_csv(args.csv, shots)
            print(f"wrote {len(shots)} shot(s) to {args.csv}")
            return 0
        settings = ShotMapSettings(args.bin, args.min_shots, args.exit_speed_per_flywheel, args.max_robot_speed)
        still, moving = split_by_robot_speed(shots, settings.max_robot_speed)
        rows, skipped = fit_shot_map(still, settings)
        if not rows:
            raise ValueError("no distance bin produced a row")
        lines = [PlainTableRenderer().render(HEADERS, [table_row(row) for row in rows])]
        lines += skipped_lines(skipped) + moving_lines(moving, settings) + tof_warning(rows)
        if args.java:
            lines += ["", java_text(rows)]
        print("\n".join(lines))
        if args.json:
            write_json(args.json, shotmap_report(args, rows, skipped))
        return 0
