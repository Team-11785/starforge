from starforge_tools.analysis.twin.hints.hint_rule import HintRule
from starforge_tools.analysis.twin.regions.motion_phase import PHASE_ACCELERATING, PHASE_BRAKING
from starforge_tools.analysis.twin.regions.region_stat import FRAME_MOTION

TOO_EAGER = "sim changes speed too easily during accel/braking → kA too low (inertia or mass underestimated)"
TOO_SLUGGISH = "sim changes speed too slowly during accel/braking → kA too high (inertia or mass overestimated)"


class AccelerationRule(HintRule):
    def matches(self, stat, gravity_name):
        return stat.binning == "phase" and stat.label in (PHASE_ACCELERATING, PHASE_BRAKING)

    def text(self, stat, gravity_name):
        speeds_up_more = stat.frame == FRAME_MOTION and stat.contrast > 0
        return TOO_EAGER if speeds_up_more == (stat.label == PHASE_ACCELERATING) else TOO_SLUGGISH
