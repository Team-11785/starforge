def bin_center(distance, width):
    return round(distance / width) * width


def bin_shots(shots, width):
    """Groups shots by the nearest multiple of width, sorted by distance."""
    bins = {}
    for shot in shots:
        bins.setdefault(bin_center(shot.distance, width), []).append(shot)
    return dict(sorted(bins.items()))
