from starforge_tools.analysis.twin.regions.region_binning import RegionBinning, banded, fraction_of_largest

LOW_VOLTAGE_FRACTION = 0.3
HIGH_VOLTAGE_FRACTION = 0.7
VOLTAGE_BAND_NAMES = ("low voltage", "mid voltage", "high voltage")


class VoltageBands(RegionBinning):
    """|applied volts| as a fraction of the largest applied."""

    name = "voltage"

    def labels(self, context):
        return banded(fraction_of_largest(context.volts), LOW_VOLTAGE_FRACTION, HIGH_VOLTAGE_FRACTION,
                      VOLTAGE_BAND_NAMES)
