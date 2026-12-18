from starforge_tools.analysis.twin.regions.region_binning import RegionBinning, banded, fraction_of_largest

LOW_SPEED_FRACTION = 0.3
HIGH_SPEED_FRACTION = 0.7
SPEED_BAND_NAMES = ("low speed", "mid speed", "high speed")


class SpeedBands(RegionBinning):
    """|v| as a fraction of the fastest logged speed."""

    name = "speed"

    def labels(self, context):
        return banded(fraction_of_largest(context.velocity), LOW_SPEED_FRACTION, HIGH_SPEED_FRACTION, SPEED_BAND_NAMES)
