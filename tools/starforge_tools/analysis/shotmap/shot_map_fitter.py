from starforge_tools.analysis.shotmap.flight_time import row_flight_time
from starforge_tools.analysis.shotmap.hit_window_fit import HitWindowFit
from starforge_tools.analysis.shotmap.landing_fit import LandingFit
from starforge_tools.analysis.shotmap.shot_binning import bin_shots
from starforge_tools.analysis.shotmap.shot_map_row import ShotMapRow

ROW_FITS = (LandingFit(), HitWindowFit())


def row_fit_for(shots):
    """Measured landings beat hit/miss when a log has both: they say how far off a miss was."""
    for fit in ROW_FITS:
        if fit.usable(shots):
            return fit
    raise ValueError("the shots need a 'hit' or a 'landing' column")


def fit_row(distance, shots, fit, settings):
    result = fit.speed_and_angle(distance, shots)
    if result is None:
        return None
    speed, angle = result
    tof = row_flight_time(distance, speed, angle, shots, settings)
    return ShotMapRow(distance, speed, angle, tof, len(shots), fit.hits(shots), fit.method)


def fit_shot_map(shots, settings):
    """Returns (rows, skipped) where skipped lists (distance, reason) for bins without a row."""
    fit = row_fit_for(shots)
    rows = []
    skipped = []
    for distance, binned in bin_shots(shots, settings.bin_width).items():
        if len(binned) < settings.min_shots:
            skipped.append((distance, f"{len(binned)} shot(s), need {settings.min_shots}"))
            continue
        row = fit_row(distance, binned, fit, settings)
        if row is None:
            skipped.append((distance, f"no usable {fit.method} data"))
        else:
            rows.append(row)
    return rows, skipped
