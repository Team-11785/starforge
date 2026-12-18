from dataclasses import dataclass

from starforge_tools.analysis.twin.regions.region_analysis import worst_per_binning


@dataclass(frozen=True)
class TwinResult:
    """One model checked against one mechanism's log."""

    gains: dict
    gravity: str
    substeps: int
    metrics: object
    windows: list
    overall: object
    regions: list
    rollout: list

    def flagged_regions(self):
        """The worst significant region of each binning, best-explaining binning first."""
        return worst_per_binning(self.regions)

    def to_dict(self, region_limit=None):
        return {
            "gains": self.gains,
            "gravity": self.gravity,
            "substeps": self.substeps,
            "metrics": self.metrics.to_dict(),
            "overall": self.overall.to_dict(),
            "flagged_regions": [region.to_dict() for region in self.flagged_regions()[:region_limit]],
            "regions": [region.to_dict() for region in self.regions],
            "windows": [window.to_dict() for window in self.windows],
        }
