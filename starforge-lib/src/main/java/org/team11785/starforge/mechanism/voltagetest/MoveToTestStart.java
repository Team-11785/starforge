package org.team11785.starforge.mechanism.voltagetest;

import org.wpilib.command2.Command;
import org.wpilib.system.Timer;

/**
 * Gets ready for a pass: a mechanism with ends moves to the end behind it, one that spins freely
 * coasts down. Gives up waiting after a few seconds, because the gains may not be tuned yet.
 */
public class MoveToTestStart extends Command {
  private static final double LONGEST_WAIT_SECONDS = 4.0;
  private static final double SHORTEST_WAIT_SECONDS = 0.5;
  private static final double CLOSE_ENOUGH_SHARE_OF_MARGIN = 0.5;
  private static final double STOPPED_SPEED = 0.05;

  private final VoltageTestable mechanism;
  private final TestDirection direction;
  private final double endMargin;
  private final Timer timer = new Timer();

  public MoveToTestStart(VoltageTestable mechanism, TestDirection direction, double endMargin) {
    this.mechanism = mechanism;
    this.direction = direction;
    this.endMargin = endMargin;
    addRequirements(mechanism);
  }

  @Override
  public void initialize() {
    timer.restart();
    if (hasEnds()) {
      mechanism.holdStepValue(start());
    } else {
      mechanism.stop();
    }
  }

  @Override
  public boolean isFinished() {
    return timer.hasElapsed(LONGEST_WAIT_SECONDS)
        || (timer.hasElapsed(SHORTEST_WAIT_SECONDS) && isStill() && isAtStart());
  }

  private boolean isStill() {
    return Math.abs(mechanism.testVelocity()) < STOPPED_SPEED;
  }

  private boolean isAtStart() {
    return !hasEnds()
        || Math.abs(mechanism.testPosition() - start()) < endMargin * CLOSE_ENOUGH_SHARE_OF_MARGIN;
  }

  private boolean hasEnds() {
    return mechanism.testTravel().isBounded();
  }

  private double start() {
    return direction.startOf(mechanism.testTravel(), endMargin);
  }
}
