from starforge_tools.io.shot_csv_reader import read_logged_shots
from starforge_tools.io.shot_log_reader import read_shots_from_log

LOG_EXTENSIONS = (".wpilog", ".wpilogxz")


def read_shots(paths):
    """Every shot in the given CSV files and robot logs, in order."""
    return [shot for path in paths for shot in read_shot_file(path)]


def read_shot_file(path):
    return read_shots_from_log(path) if path.endswith(LOG_EXTENSIONS) else read_logged_shots(path)
