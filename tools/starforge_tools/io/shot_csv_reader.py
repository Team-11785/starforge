import csv

from starforge_tools.io.logged_shot import LoggedShot

REQUIRED_COLUMNS = ("distance", "speed", "angle")
SHOT_COLUMNS = REQUIRED_COLUMNS + ("hit", "landing", "tof", "robot_speed")
TRUE_WORDS = {"1", "true", "yes", "hit", "y"}
FALSE_WORDS = {"0", "false", "no", "miss", "n"}


def optional_float(row, column):
    text = (row.get(column) or "").strip()
    return float(text) if text else None


def optional_hit(row):
    text = (row.get("hit") or "").strip().lower()
    if not text:
        return None
    if text in TRUE_WORDS:
        return True
    if text in FALSE_WORDS:
        return False
    raise ValueError(f"hit must be 1/0, true/false, yes/no or hit/miss, not {text!r}")


def logged_shot_from(row):
    return LoggedShot(
        distance=float(row["distance"]),
        speed=float(row["speed"]),
        angle=float(row["angle"]),
        hit=optional_hit(row),
        landing=optional_float(row, "landing"),
        tof=optional_float(row, "tof"),
        robot_speed=optional_float(row, "robot_speed"),
    )


def read_logged_shots(path):
    """Reads a CSV with columns distance (m), speed (flywheel rad/s), angle (hood rad) and any of
    hit, landing (m), tof (s), robot_speed (m/s); one row per shot."""
    with open(path, newline="") as csv_file:
        reader = csv.DictReader(csv_file)
        missing = [column for column in REQUIRED_COLUMNS if column not in (reader.fieldnames or [])]
        if missing:
            raise ValueError(f"{path}: missing column(s) {', '.join(missing)}")
        return [logged_shot_from(row) for row in reader]
