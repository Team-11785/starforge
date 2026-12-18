package org.team11785.starforge.mechanism.elevator;

import org.team11785.starforge.mechanism.config.LiveGains;
import org.team11785.starforge.mechanism.model.PositionFeedforward;

/**
 * Elevator feedforward that switches kS, kG and kA with the stage the carriage is in, like a Talon
 * FX switching gain slots; kV comes from the live gains.
 */
public class StagedElevatorFeedforward implements PositionFeedforward {
  private final ElevatorStages stages;
  private final LiveGains gains;

  public StagedElevatorFeedforward(ElevatorStages stages, LiveGains gains) {
    this.stages = stages;
    this.gains = gains;
  }

  @Override
  public double output(double measuredPosition, double velocity, double acceleration) {
    ElevatorStage stage = stages.stage(stages.stageAt(measuredPosition));
    return stage.kS() * Math.signum(velocity)
        + stage.kG()
        + gains.current().kV() * velocity
        + stage.kA() * acceleration;
  }
}
