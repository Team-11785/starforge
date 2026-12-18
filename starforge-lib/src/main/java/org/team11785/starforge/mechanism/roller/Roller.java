package org.team11785.starforge.mechanism.roller;

import edu.wpi.first.wpilibj2.command.SubsystemBase;
import org.littletonrobotics.junction.Logger;
import org.team11785.starforge.mechanism.roller.io.RollerIO;
import org.team11785.starforge.mechanism.roller.io.RollerIOInputsAutoLogged;
import org.team11785.starforge.mechanism.steptest.StepTestable;

/** A roller that knows whether it holds a game piece. */
public class Roller extends SubsystemBase implements StepTestable {
  private final RollerIO io;
  private final PieceDetector pieceDetector;
  private final String name;
  private final RollerIOInputsAutoLogged inputs = new RollerIOInputsAutoLogged();
  private final String hasPieceKey;
  private boolean hasPiece = false;

  public Roller(RollerConfig config, RollerIO io, PieceDetector pieceDetector) {
    super(config.name());
    this.io = io;
    this.pieceDetector = pieceDetector;
    name = config.name();
    hasPieceKey = config.name() + "/HasPiece";
  }

  @Override
  public void periodic() {
    io.updateInputs(inputs);
    Logger.processInputs(name, inputs);
    hasPiece = pieceDetector.detect(inputs);
    Logger.recordOutput(hasPieceKey, hasPiece);
  }

  public void runVoltage(double volts) {
    io.runVoltage(volts);
  }

  public void runVelocity(double radiansPerSecond) {
    io.runVelocity(radiansPerSecond);
  }

  public void stop() {
    io.stop();
  }

  public boolean hasPiece() {
    return hasPiece;
  }

  public double velocityRadiansPerSecond() {
    return inputs.velocityRadiansPerSecond;
  }

  @Override
  public void holdStepValue(double radiansPerSecond) {
    runVelocity(radiansPerSecond);
  }

  @Override
  public double measuredStepValue() {
    return velocityRadiansPerSecond();
  }
}
