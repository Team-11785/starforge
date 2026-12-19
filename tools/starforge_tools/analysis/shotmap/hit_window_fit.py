from starforge_tools.analysis.shotmap.flight_time import mean
from starforge_tools.analysis.shotmap.row_fit import RowFit


class HitWindowFit(RowFit):
    """From hit/miss shots: the middle of the speeds and angles that scored, which stays inside the
    window that works when a few shots on either edge also scored."""

    method = "hits"

    def usable(self, shots):
        return any(shot.hit is not None for shot in shots)

    def speed_and_angle(self, distance, shots):
        scored = [shot for shot in shots if shot.hit]
        if not scored:
            return None
        speeds = [shot.speed for shot in scored]
        angles = [shot.angle for shot in scored]
        return (min(speeds) + max(speeds)) / 2, mean(angles)

    def hits(self, shots):
        return sum(1 for shot in shots if shot.hit)
