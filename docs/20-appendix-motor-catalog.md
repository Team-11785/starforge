# 20. Appendix D: motor catalog

## Tools (`starforge fit --motor`)

From `tools/starforge_tools/analysis/motors/motor_catalog.py`. Datasheet numbers at 12 V, the same
kind WPILib's `DCMotor` uses (`dc_motor.py`).

| `--motor` | Stall torque (N·m) | Stall current (A) | Free current (A) | Free speed (rpm) |
| --- | --- | --- | --- | --- |
| `krakenx60` | 7.09 | 366 | 2.0 | 6000 |
| `krakenx60foc` | 9.37 | 483 | 2.0 | 5800 |
| `falcon500` | 4.69 | 257 | 1.5 | 6380 |
| `falcon500foc` | 5.84 | 304 | 1.5 | 6080 |
| `neo` | 2.6 | 105 | 1.8 | 5676 |
| `neovortex` | 3.6 | 211 | 3.6 | 6784 |
| `neo550` | 0.97 | 100 | 1.4 | 11000 |

Derived values (`dc_motor.py`):

```
resistance R = 12 V / stall current
torque constant Kt = stall torque / stall current
velocity constant Kv = free speed (rad/s) / (12 V − R × free current)
```

To add a motor, add a `DcMotor(...)` line and put it in `MOTORS` in `motor_catalog.py`.

## Library (`Gearbox.motor`)

The library uses WPILib's `DCMotor` directly, for example `DCMotor.getKrakenX60Foc(1)`. Always
pass **one** motor and set `Gearbox.motorCount`; `Gearbox.combinedMotors()` builds the combined
model the sims and `FeedforwardFromModel` need (`mechanism/config/Gearbox.java`).

For REV motors use `SparkMotorType.dcMotor()` (`hardware/rev/SparkMotorType.java`): `NEO` is
`DCMotor.getNEO(1)`, `NEO_VORTEX` is `getNeoVortex(1)`, `NEO_550` is `getNeo550(1)`, the same models
as the `neo`, `neovortex` and `neo550` rows above.

!!! warning "FOC or not"
    Pick the FOC model when `PhoenixSettings.useFoc` is true. The FOC Kraken has about 30% more
    stall torque, which changes kG and kA from `FeedforwardFromModel`.
