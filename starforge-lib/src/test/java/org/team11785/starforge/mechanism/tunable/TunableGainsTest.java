package org.team11785.starforge.mechanism.tunable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.team11785.starforge.mechanism.MantaLikeConfigs;
import org.team11785.starforge.mechanism.config.MechanismGains;
import org.team11785.starforge.mechanism.config.MotionConstraints;
import org.team11785.starforge.mechanism.config.ProfileShape;
import org.team11785.starforge.mechanism.roller.RollerConfig;

class TunableGainsTest {
  private static final String NAME = "Tunnel";
  private static final double NEW_KP = 0.5;
  private static final double NEW_CRUISE = 1.0;
  private static final double EPSILON = 1e-12;

  private final RollerConfig config = MantaLikeConfigs.roller();
  private final SettableNumbers dashboard = new SettableNumbers();

  @Test
  void reportsAChangeOnceWithTheNewValue() {
    TunableGains gains = new TunableGains(NAME, config.gains(), dashboard);
    assertFalse(gains.changed());

    dashboard.get(NAME + "/kP").set(NEW_KP);
    assertTrue(gains.changed());
    assertEquals(NEW_KP, gains.gains().kP(), EPSILON);
    assertEquals(config.gains().kV(), gains.gains().kV(), EPSILON);
    assertFalse(gains.changed());
  }

  @Test
  void unchangedGainsKeepTheSameRecord() {
    TunableGains gains = new TunableGains(NAME, config.gains(), dashboard);
    MechanismGains before = gains.gains();
    gains.changed();

    assertSame(before, gains.gains());
  }

  @Test
  void fixedGainsNeverChange() {
    TunableGains gains = TunableGains.fixed(config.gains());
    assertFalse(gains.changed());
    assertSame(config.gains(), gains.gains());
  }

  @Test
  void motionChangeKeepsTheProfileShape() {
    MotionConstraints motion = MantaLikeConfigs.elevator(ProfileShape.EXPONENTIAL).motion();
    TunableMotion tunable = new TunableMotion(NAME, motion, dashboard);
    dashboard.get(NAME + "/CruiseVelocity").set(NEW_CRUISE);

    assertTrue(tunable.changed());
    assertEquals(NEW_CRUISE, tunable.motion().cruiseVelocity(), EPSILON);
    assertEquals(ProfileShape.EXPONENTIAL, tunable.motion().shape());
  }
}
