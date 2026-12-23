import csv

from starforge_tools.io.shot_csv_reader import SHOT_COLUMNS

HIT_WORDS = {True: "hit", False: "miss", None: ""}


def shot_row(shot):
    row = {column: getattr(shot, column) for column in SHOT_COLUMNS}
    row["hit"] = HIT_WORDS[shot.hit]
    return {column: "" if value is None else value for column, value in row.items()}


def write_shots_csv(path, shots):
    """Writes shots with empty cells for what is not known, ready to fill in by hand."""
    with open(path, "w", newline="") as csv_file:
        writer = csv.DictWriter(csv_file, SHOT_COLUMNS)
        writer.writeheader()
        writer.writerows(shot_row(shot) for shot in shots)
