package org.team11785.starforge.mechanism.config;

/**
 * The gains a controller uses right now. Everything that runs the closed loop reads through one
 * shared instance, so live tuning replaces the gains in one place without allocating per loop.
 */
public class LiveGains {
  private MechanismGains current;

  public LiveGains(MechanismGains initial) {
    current = initial;
  }

  public MechanismGains current() {
    return current;
  }

  public void use(MechanismGains gains) {
    current = gains;
  }
}
