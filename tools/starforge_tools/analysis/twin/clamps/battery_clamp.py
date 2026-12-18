from starforge_tools.analysis.twin.clamps.voltage_clamp import VoltageClamp


class BatteryClamp(VoltageClamp):
    """The motor never gets more than the battery: ±(logged battery volts) for each interval."""

    def __init__(self, interval_battery_volts):
        self.interval_battery_volts = interval_battery_volts

    def clamp(self, volts, back_emf_volts, interval_index):
        limit = float(self.interval_battery_volts[interval_index])
        return min(max(volts, -limit), limit)
