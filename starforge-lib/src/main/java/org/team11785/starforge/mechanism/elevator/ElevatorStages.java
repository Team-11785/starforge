package org.team11785.starforge.mechanism.elevator;

import java.util.Arrays;
import org.team11785.starforge.mechanism.config.LiveGains;
import org.team11785.starforge.mechanism.config.MechanismGains;
import org.team11785.starforge.mechanism.model.ConstantGravity;
import org.team11785.starforge.mechanism.model.MechanismFeedforward;
import org.team11785.starforge.mechanism.model.PositionFeedforward;

/**
 * The stages of an elevator's travel, lowest first. A Talon FX has three gain slots, so an elevator
 * has at most three stages; each one gets its own slot. With one stage the elevator uses its plain
 * gains, which can then be tuned live.
 */
public class ElevatorStages {
  public static final int MAX_STAGES = 3;

  private static final int FIRST_STAGE = 0;

  private final ElevatorStage[] stages;

  private ElevatorStages(ElevatorStage[] stages) {
    this.stages = stages;
  }

  /** Stages in rising order of {@code startsAtMeters}; the first one covers the bottom. */
  public static ElevatorStages of(ElevatorStage... stages) {
    if (stages.length == 0 || stages.length > MAX_STAGES) {
      throw new IllegalArgumentException("An elevator needs 1 to " + MAX_STAGES + " stages");
    }
    return new ElevatorStages(Arrays.copyOf(stages, stages.length));
  }

  /** One stage carrying the whole moving mass, with the plain gains. */
  public static ElevatorStages single(
      double bottomMeters, double movingMassKg, MechanismGains gains) {
    return of(new ElevatorStage(bottomMeters, movingMassKg, gains.kS(), gains.kG(), gains.kA()));
  }

  public int count() {
    return stages.length;
  }

  public boolean isStaged() {
    return stages.length > 1;
  }

  public ElevatorStage stage(int index) {
    return stages[index];
  }

  /** The highest stage that has begun at this height. */
  public int stageAt(double heightMeters) {
    int found = FIRST_STAGE;
    for (int index = 1; index < stages.length; index++) {
      if (heightMeters >= stages[index].startsAtMeters()) {
        found = index;
      }
    }
    return found;
  }

  /** The gains of one stage's slot: kP, kD and kV from the base gains, the rest from the stage. */
  public MechanismGains gainsFor(int index, MechanismGains base) {
    if (!isStaged()) {
      return base;
    }
    ElevatorStage stage = stages[index];
    return new MechanismGains(base.kP(), base.kD(), stage.kS(), stage.kG(), base.kV(), stage.kA());
  }

  /** Every slot's gains, slot 0 first. */
  public MechanismGains[] slotGains(MechanismGains base) {
    MechanismGains[] slots = new MechanismGains[stages.length];
    for (int index = 0; index < stages.length; index++) {
      slots[index] = gainsFor(index, base);
    }
    return slots;
  }

  /** The feedforward the closed loop uses: per stage, or the live plain gains for one stage. */
  public PositionFeedforward feedforward(LiveGains gains) {
    if (!isStaged()) {
      return new MechanismFeedforward(gains, new ConstantGravity());
    }
    return new StagedElevatorFeedforward(this, gains);
  }
}
