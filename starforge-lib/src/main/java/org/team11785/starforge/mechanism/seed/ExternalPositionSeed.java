package org.team11785.starforge.mechanism.seed;

/**
 * Seed and check. The Talon closes its loop at 1 kHz on its rotor sensor; a Systemcore-wired sensor
 * is read only once per 20 ms loop, too slow and too late for that loop. So the external sensor
 * only corrects the Talon: it seeds the position the first loop it is available, and reseeds when
 * the mechanism has been still for {@code stillLoops} loops and the two disagree by more than
 * {@code reseedThreshold}. A disagreement above {@code skipAlertThreshold} while moving raises the
 * belt-skip alarm once. A disconnected sensor never reseeds.
 */
public class ExternalPositionSeed implements PositionSeed {
  private static final double UNKNOWN_DISAGREEMENT = 0.0;

  private final ExternalPositionSource source;
  private final ExternalPositionSeedSettings settings;
  private final BeltSkipAlarm alarm;
  private final SeedRecorder recorder;
  private boolean seeded = false;
  private boolean skipDetected = false;
  private int loopsStill = 0;
  private int reseeds = 0;
  private double disagreement = UNKNOWN_DISAGREEMENT;

  public ExternalPositionSeed(
      ExternalPositionSource source,
      ExternalPositionSeedSettings settings,
      BeltSkipAlarm alarm,
      SeedRecorder recorder) {
    this.source = source;
    this.settings = settings;
    this.alarm = alarm;
    this.recorder = recorder;
  }

  @Override
  public void update(SeedTarget target) {
    boolean moving = Math.abs(target.seedVelocity()) >= settings.stillSpeed();
    loopsStill = moving ? 0 : loopsStill + 1;
    disagreement =
        source.available() ? source.position() - target.seedPosition() : UNKNOWN_DISAGREEMENT;
    if (source.available()) {
      correct(target, moving);
    }
    recorder.record(disagreement, reseeds, skipDetected);
  }

  public boolean seeded() {
    return seeded;
  }

  public int reseeds() {
    return reseeds;
  }

  public boolean skipDetected() {
    return skipDetected;
  }

  public double disagreement() {
    return disagreement;
  }

  private void correct(SeedTarget target, boolean moving) {
    if (!seeded) {
      target.reseed(source.position());
      seeded = true;
    } else if (shouldReseed()) {
      target.reseed(source.position());
      reseeds++;
    } else if (moving && Math.abs(disagreement) > settings.skipAlertThreshold()) {
      raiseSkipOnce();
    }
  }

  private boolean shouldReseed() {
    return loopsStill >= settings.stillLoops()
        && Math.abs(disagreement) > settings.reseedThreshold();
  }

  private void raiseSkipOnce() {
    if (!skipDetected) {
      skipDetected = true;
      alarm.raise(disagreement);
    }
  }
}
