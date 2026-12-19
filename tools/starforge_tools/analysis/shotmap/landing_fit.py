import math

from starforge_tools.analysis.shotmap.flight_time import mean
from starforge_tools.analysis.shotmap.row_fit import RowFit

MIN_SPEED_SPREAD = 1e-9


def least_squares_line(xs, ys):
    x_mean = mean(xs)
    y_mean = mean(ys)
    spread = sum((x - x_mean) ** 2 for x in xs)
    slope = sum((x - x_mean) * (y - y_mean) for x, y in zip(xs, ys)) / spread
    return y_mean - slope * x_mean, slope


def scaled_speed(shot, distance):
    """At a fixed angle range grows about with speed squared, so this speed lands at distance."""
    return shot.speed * math.sqrt(distance / shot.landing)


class LandingFit(RowFit):
    """From measured landings: fit landing = a + b * speed over the bin and solve for the speed that
    lands at the bin's distance; with a single speed (or a non-increasing fit), scale each shot's
    speed by sqrt(distance / landing) instead."""

    method = "landing"

    def usable(self, shots):
        return any(shot.landing is not None for shot in shots)

    def speed_and_angle(self, distance, shots):
        measured = [shot for shot in shots if shot.landing is not None]
        if not measured:
            return None
        return self.speed_for(distance, measured), mean([shot.angle for shot in measured])

    def speed_for(self, distance, shots):
        speeds = [shot.speed for shot in shots]
        if max(speeds) - min(speeds) > MIN_SPEED_SPREAD:
            intercept, slope = least_squares_line(speeds, [shot.landing for shot in shots])
            if slope > 0:
                return (distance - intercept) / slope
        return mean([scaled_speed(shot, distance) for shot in shots])
