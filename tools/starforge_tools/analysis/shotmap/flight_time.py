import math


def mean(values):
    return sum(values) / len(values)


def vacuum_flight_time(distance, flywheel_speed, angle, exit_speed_per_flywheel):
    horizontal_speed = flywheel_speed * exit_speed_per_flywheel * math.cos(angle)
    return distance / horizontal_speed


def row_flight_time(distance, speed, angle, shots, settings):
    """The bin's measured mean time of flight, else a vacuum estimate, else None."""
    measured = [shot.tof for shot in shots if shot.tof is not None]
    if measured:
        return mean(measured)
    if settings.exit_speed_per_flywheel is None:
        return None
    return vacuum_flight_time(distance, speed, angle, settings.exit_speed_per_flywheel)
