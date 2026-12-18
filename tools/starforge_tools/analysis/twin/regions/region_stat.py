from dataclasses import asdict, dataclass

FRAME_MOTION = "motion"
FRAME_GRAVITY = "gravity"


@dataclass(frozen=True)
class RegionStat:
    """How the model's drift inside one region differs from its drift everywhere else.

    Drift is the growth rate of the velocity error (units/s²). In the motion frame positive means
    the sim speeds up more than the robot in its direction of travel (runs fast); in the gravity
    frame positive means the sim is pushed against gravity (up) more than the robot, or toward +
    for a mechanism without gravity. contrast is the region's mean drift minus the rest's; score
    is |contrast| relative to the typical measured acceleration. explained is the share of the
    drift's variance the region's binning explains (η²), which ranks binnings: the split that
    best explains the mismatch comes first.
    """

    binning: str
    label: str
    sample_count: int
    velocity_error_rms: float
    drift_along_motion: float
    drift_against_gravity: float
    frame: str
    contrast: float
    contrast_t: float
    score: float
    explained: float
    significant: bool
    hint: str = ""

    @property
    def region(self):
        return f"{self.binning}: {self.label}"

    def to_dict(self):
        return {"region": self.region, **asdict(self)}
