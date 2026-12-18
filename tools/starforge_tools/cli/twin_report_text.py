from starforge_tools.cli.number_text import MISSING, number_text, percent_text

SUMMARY_HEADERS = ["mechanism", "windows", "pos rms", "pos max", "vel rms", "vel max", "speed bias",
                   "vel rms (fitted)"]
REGION_HEADERS = ["region", "samples", "vel rms", "drift vs rest", "t", "hint"]
GAIN_HEADERS = ["gain", "model", "fitted", "fitted/model"]
DEFAULT_REGION_LIMIT = 3
FRAME_UNITS = {"motion": "along motion", "gravity": "up/+"}


def fitted_velocity_rms(twin):
    correction = twin.correction
    if correction is None or correction.fitted_twin is None:
        return MISSING
    return number_text(correction.fitted_twin.metrics.velocity_rms)


def summary_row(twin):
    metrics = twin.result.metrics
    return [
        twin.name,
        str(metrics.window_count),
        number_text(metrics.position_rms),
        number_text(metrics.position_max),
        number_text(metrics.velocity_rms),
        number_text(metrics.velocity_max),
        percent_text(metrics.speed_bias_fraction),
        fitted_velocity_rms(twin),
    ]


def summary_table(renderer, twins):
    return renderer.render(SUMMARY_HEADERS, [summary_row(twin) for twin in twins])


def region_row(stat):
    return [
        stat.region,
        str(stat.sample_count),
        number_text(stat.velocity_error_rms),
        f"{number_text(stat.contrast)} {FRAME_UNITS[stat.frame]}",
        f"{stat.contrast_t:.1f}",
        stat.hint,
    ]


def region_lines(renderer, result, region_limit):
    flagged = result.flagged_regions()[:region_limit]
    if not flagged:
        return ["no region stands out: the error is spread evenly"]
    return [renderer.render(REGION_HEADERS, [region_row(stat) for stat in flagged])]


def overall_line(result):
    overall = result.overall
    verdict = overall.hint or "no shared bias"
    return f"overall drift {number_text(overall.contrast)} {FRAME_UNITS[overall.frame]} (t {overall.contrast_t:.1f}): {verdict}"


def gain_row(name, delta):
    ratio = MISSING if delta["ratio"] is None else f"{delta['ratio']:.3f}"
    return [name, number_text(delta["model"]), number_text(delta["fitted"]), ratio]


def change_text(improvement):
    if improvement is None:
        return MISSING
    return f"{percent_text(improvement)} better" if improvement >= 0 else f"{percent_text(-improvement)} worse"


def improvement_line(twin):
    correction = twin.correction
    if correction.fitted_twin is None:
        return correction.note
    before = twin.result.metrics.velocity_rms
    after = correction.fitted_twin.metrics.velocity_rms
    return (f"with the fitted gains: vel rms {number_text(before)} → {number_text(after)}"
            f" ({change_text(correction.velocity_rms_improvement(twin.result))}, fit R² {correction.fit.r_squared:.4f})")


def unphysical_lines(correction):
    names = correction.unphysical_gains()
    if not names:
        return []
    return [f"warning: fitted {', '.join(names)} < 0 is not physical: the log cannot separate the gains"
            " (one speed only, no reversals?) or the plant has an effect the model lacks"]


def correction_lines(renderer, twin):
    correction = twin.correction
    if correction is None:
        return []
    if correction.fit is None:
        return [correction.note]
    rows = [gain_row(name, delta) for name, delta in correction.gain_deltas.items()]
    return [renderer.render(GAIN_HEADERS, rows), improvement_line(twin), *unphysical_lines(correction)]


def mechanism_heading(twin):
    metrics = twin.result.metrics
    return (f"{twin.name}: {twin.result.gravity} gravity, {twin.result.substeps} substeps/loop,"
            f" worst window at {metrics.worst_window_start_s:.2f}s"
            f" (vel rms {number_text(metrics.worst_window_velocity_rms)})")


def mechanism_lines(renderer, twin, region_limit):
    return [overall_line(twin.result), *region_lines(renderer, twin.result, region_limit),
            *correction_lines(renderer, twin)]


def twin_report(renderer, twins, region_limit=DEFAULT_REGION_LIMIT, heading_format="{}", line_separator="\n"):
    """The summary table, then per mechanism its overall drift, worst regions and fit deltas."""
    sections = [summary_table(renderer, twins)]
    for twin in twins:
        lines = [heading_format.format(mechanism_heading(twin)), *mechanism_lines(renderer, twin, region_limit)]
        sections.append(line_separator.join(lines))
    return "\n\n".join(sections)
