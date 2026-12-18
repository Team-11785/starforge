SIGNIFICANT_DIGITS = 4
MISSING = "-"
PERCENT = 100


def number_text(value, significant_digits=SIGNIFICANT_DIGITS):
    return MISSING if value is None else f"{value:.{significant_digits}g}"


def percent_text(fraction):
    return MISSING if fraction is None else f"{fraction * PERCENT:.1f}%"


def seconds_text(value):
    return MISSING if value is None else f"{value:.3f}"
