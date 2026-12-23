package org.team11785.starforge.mechanism.riocontrol;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.team11785.starforge.mechanism.ConfigVariants;
import org.team11785.starforge.mechanism.config.MechanismGains;
import org.team11785.starforge.mechanism.pivot.PivotConfig;
import org.team11785.starforge.mechanism.pivot.PivotEncoder;
import org.team11785.starforge.mechanism.pivot.io.PivotIOInputs;
import org.team11785.starforge.mechanism.pivot.io.PivotIOSim;
import org.team11785.starforge.mechanism.seed.AbsoluteEncoderPosition;
import org.team11785.starforge.mechanism.sim.SimEnvironment;
import org.team11785.starforge.mechanism.sim.SimPlantOptions;
import org.team11785.starforge.mechanism.sim.StationaryMount;
import org.team11785.starforge.sensor.NoInputsLog;
import org.team11785.starforge.sensor.encoder.AbsoluteEncoder;
import org.team11785.starforge.sensor.encoder.AbsoluteEncoderConfig;
import org.team11785.starforge.sensor.encoder.AbsoluteEncoderIOInputs;
import org.team11785.starforge.sensor.encoder.AbsoluteEncoderIOSim;
import org.team11785.starforge.sensor.encoder.SimEncoderSettings;
import org.team11785.starforge.sensor.encoder.WrapFromLowest;

/**
 * A pivot whose rotor sensor is wrong by 20° at boot, controlled from the Systemcore on its shaft
 * encoder: it still reaches the goal, because the loop never reads the rotor position.
 */
class RioControlTest {
  private static final double LOOP_PERIOD_SECONDS = 0.02;
  private static final double OFF_THE_STOP_RADIANS = Math.toRadians(20.0);
  private static final double GOAL_RADIANS = Math.toRadians(-20.0);
  private static final int LOOPS = 200;
  private static final double TOLERANCE_RADIANS = Math.toRadians(2.0);
  private static final double COUNTS_PER_REVOLUTION = 8192.0;
  private static final long SEED = 1L;

  /** Motion Magic's kP of 40 V/rad oscillates at 50 Hz; the Systemcore loop needs softer gains. */
  private static final double LOOP_RATE_KP = 8.0;

  private static final double LOOP_RATE_KD = 0.2;

  @Test
  void roboRioLoopReachesTheGoalOnTheExternalEncoder() {
    PivotConfig config =
        withLoopRateGains(ConfigVariants.pivotWithEncoder(PivotEncoder.externalAbsolute()));
    PivotIOSim motor =
        new PivotIOSim(
            config,
            SimEnvironment.nominal(),
            SimPlantOptions.IDEAL.withBootPositionOffset(OFF_THE_STOP_RADIANS),
            new StationaryMount());
    AbsoluteEncoder encoder =
        new AbsoluteEncoder(
            new AbsoluteEncoderIOSim(
                motor.truth(),
                new AbsoluteEncoderConfig(0, 0.0, 1.0, false, new WrapFromLowest(-Math.PI)),
                new SimEncoderSettings(0.0, COUNTS_PER_REVOLUTION, 0.0, SEED)),
            new AbsoluteEncoderIOInputs(),
            new NoInputsLog());
    PivotIORioControl io =
        new PivotIORioControl(
            config, motor, new AbsoluteEncoderPosition(encoder), LOOP_PERIOD_SECONDS);
    PivotIOInputs inputs = new PivotIOInputs();

    encoder.refresh();
    io.updateInputs(inputs);
    io.runToAngle(GOAL_RADIANS);
    for (int loop = 0; loop < LOOPS; loop++) {
      encoder.refresh();
      io.updateInputs(inputs);
    }

    assertEquals(GOAL_RADIANS, motor.truth().position(), TOLERANCE_RADIANS);
    assertEquals(GOAL_RADIANS, inputs.positionRadians, TOLERANCE_RADIANS);
  }

  private static PivotConfig withLoopRateGains(PivotConfig base) {
    MechanismGains gains = base.gains();
    return new PivotConfig(
        base.name(),
        base.motors(),
        base.momentOfInertiaKgMetersSquared(),
        base.massKg(),
        base.centerOfMassRadiusMeters(),
        base.travel(),
        base.startingAngleRadians(),
        base.toleranceRadians(),
        new MechanismGains(
            LOOP_RATE_KP, LOOP_RATE_KD, gains.kS(), gains.kG(), gains.kV(), gains.kA()),
        base.motion(),
        base.encoder());
  }
}
