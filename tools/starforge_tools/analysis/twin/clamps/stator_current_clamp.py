from starforge_tools.analysis.twin.clamps.voltage_clamp import VoltageClamp


class StatorCurrentClamp(VoltageClamp):
    """Bounds the voltage to back-EMF ± limit·R, like the Java sim's `StatorCurrentClamp`.

    The total limit of n motors times their combined resistance R/n is one motor's limit times R.
    The back-EMF is the model's own kV·v, as in the Java sim where kV is the motor's back-EMF, so a
    fitted kV and the clamp never disagree.
    """

    def __init__(self, max_winding_volts):
        self.max_winding_volts = max_winding_volts

    @classmethod
    def for_drive(cls, drive, stator_limit_amps_per_motor):
        return cls(stator_limit_amps_per_motor * drive.motor.resistance_ohm)

    def clamp(self, volts, back_emf_volts, interval_index):
        return min(max(volts, back_emf_volts - self.max_winding_volts), back_emf_volts + self.max_winding_volts)
