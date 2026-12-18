from starforge_tools.analysis.motors.dc_motor import DcMotor

KRAKEN_X60 = DcMotor("krakenx60", 7.09, 366.0, 2.0, 6000.0)
KRAKEN_X60_FOC = DcMotor("krakenx60foc", 9.37, 483.0, 2.0, 5800.0)
FALCON_500 = DcMotor("falcon500", 4.69, 257.0, 1.5, 6380.0)
FALCON_500_FOC = DcMotor("falcon500foc", 5.84, 304.0, 1.5, 6080.0)
NEO = DcMotor("neo", 2.6, 105.0, 1.8, 5676.0)
NEO_VORTEX = DcMotor("neovortex", 3.6, 211.0, 3.6, 6784.0)
NEO_550 = DcMotor("neo550", 0.97, 100.0, 1.4, 11000.0)

MOTORS = {
    motor.name: motor
    for motor in (KRAKEN_X60, KRAKEN_X60_FOC, FALCON_500, FALCON_500_FOC, NEO, NEO_VORTEX, NEO_550)
}
